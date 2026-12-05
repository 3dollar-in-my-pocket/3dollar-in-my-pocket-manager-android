package app.threedollars.manager.feature.storemanagement

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import androidx.paging.map
import app.threedollars.common.ext.toStringDefault
import app.threedollars.domain.dto.ContentsDto
import app.threedollars.domain.dto.MenusDto
import app.threedollars.domain.usecase.BossStoreRetrieveUseCase
import app.threedollars.domain.usecase.BossStoreUseCase
import app.threedollars.domain.usecase.CouponGuideUseCase
import app.threedollars.domain.usecase.EnumMapperUseCase
import app.threedollars.domain.usecase.FeedbackUseCase
import app.threedollars.domain.usecase.GetStoreReviewListUseCase
import app.threedollars.domain.usecase.GetStoreReviewPagingUseCase
import app.threedollars.domain.usecase.ImageUploadUseCase
import app.threedollars.domain.usecase.MessageGuideUseCase
import app.threedollars.domain.usecase.PlatformStoreCategoryUseCase
import app.threedollars.domain.usecase.PutStickersReplaceUseCase
import app.threedollars.manager.feature.storemanagement.components.ScheduleDay
import app.threedollars.manager.feature.storemanagement.components.profile.ProfileSaveRequest
import app.threedollars.manager.feature.storemanagement.model.AppearanceDaysVo
import app.threedollars.manager.feature.storemanagement.model.BossStorePatchModel
import app.threedollars.manager.feature.storemanagement.model.OpeningHoursVo
import app.threedollars.manager.feature.storemanagement.model.ReviewVo
import app.threedollars.manager.feature.storemanagement.model.dtoToVo
import app.threedollars.manager.feature.storemanagement.model.toDto
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import okhttp3.RequestBody
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
internal class StoreManagementViewModel @Inject constructor(
    private val bossStoreRetrieveUseCase: BossStoreRetrieveUseCase,
    private val bossStoreUseCase: BossStoreUseCase,
    private val imageUploadUseCase: ImageUploadUseCase,
    private val platformStoreCategoryUseCase: PlatformStoreCategoryUseCase,
    private val enumMapperUseCase: EnumMapperUseCase,
    private val feedbackUseCase: FeedbackUseCase,
    private val getStoreReviewListUseCase: GetStoreReviewListUseCase,
    private val getStoreReviewPagingUseCase: GetStoreReviewPagingUseCase,
    private val putStickersReplaceUseCase: PutStickersReplaceUseCase,
    private val couponGuideUseCase: CouponGuideUseCase,
    private val messageGuideUseCase: MessageGuideUseCase,
) : ViewModel() {

    private val _stateFlow: MutableStateFlow<StoreManagementState> =
        MutableStateFlow(StoreManagementState())

    val stateFlow: StateFlow<StoreManagementState> = _stateFlow.asStateFlow()

    private val _toastFlow = MutableSharedFlow<Int>()
    val toastFlow: SharedFlow<Int> = _toastFlow.asSharedFlow()

    private val _feedbackSpecific = MutableStateFlow<Flow<PagingData<ContentsDto>>>(emptyFlow())

    val feedbackSpecific = _feedbackSpecific.flatMapLatest { it }
        .stateIn(viewModelScope, SharingStarted.Lazily, PagingData.empty())

    private val _storeReviewPaging = MutableStateFlow<Flow<PagingData<ReviewVo>>>(emptyFlow())

    val storeReviewPaging = _storeReviewPaging.flatMapLatest { it }
        .stateIn(viewModelScope, SharingStarted.Lazily, PagingData.empty())

    fun getFeedbackSpecific() {
        _feedbackSpecific.value = feedbackUseCase.getFeedbackSpecific(
            targetId = _stateFlow.value.bossStoreRetrieve.bossStoreId
        ).cachedIn(viewModelScope)
    }

    private fun getReviewPaging() {
        _storeReviewPaging.value = getStoreReviewPagingUseCase(
            storeId = _stateFlow.value.bossStoreRetrieve.bossStoreId,
            sort = _stateFlow.value.reviewFilterType.name,
        ).map {
            it.map { dto -> dto.dtoToVo() }
        }.cachedIn(viewModelScope)
    }

    fun loadCouponGuide() {
        viewModelScope.launch {
            val badgeShown = couponGuideUseCase.isNewBadgeShown().first()
            val tooltipShown = couponGuideUseCase.isTooltipShown().first()
            _stateFlow.update { it.copy(showCouponNewBadge = !badgeShown, showCouponTooltip = !tooltipShown) }
            if (!badgeShown) couponGuideUseCase.markNewBadgeShown()
        }
    }

    fun onCouponTabClicked() {
        _stateFlow.update { it.copy(showCouponTooltip = false) }
        viewModelScope.launch { couponGuideUseCase.markTooltipShown() }
        updateScreenType(ScreenType.COUPON)
    }

    fun loadMessageGuide() {
        viewModelScope.launch {
            val tooltipShown = messageGuideUseCase.isSubTabTooltipShown().first()
            _stateFlow.update { it.copy(showMessageTooltip = !tooltipShown) }
        }
    }

    fun onMessageTabClicked() {
        _stateFlow.update { it.copy(showMessageTooltip = false) }
        viewModelScope.launch { messageGuideUseCase.markSubTabTooltipShown() }
        updateScreenType(ScreenType.MESSAGE)
    }

    fun updateScreenType(screenType: ScreenType) {
        _stateFlow.update {
            it.copy(
                screenType = screenType
            )
        }
    }

    fun updateDialogType(dialogType: DialogType) {
        _stateFlow.update {
            it.copy(
                dialogType = dialogType
            )
        }
    }

    fun updateSelectedReviewId(reviewId: String) {
        _stateFlow.update {
            it.copy(
                selectedReviewId = reviewId
            )
        }
    }

    fun updateReviewFilterType(reviewFilterType: ReviewFilterType) {
        _stateFlow.update {
            it.copy(
                reviewFilterType = reviewFilterType
            )
        }
        getReviewPaging()
    }

    fun getBossStoreRetrieveMe() {
        viewModelScope.launch {
            bossStoreRetrieveUseCase.getBossStoreRetrieveMe().collect {
                if (it.code.toString() == "200") {
                    it.data?.let { data ->
                        val scheduleDays = defaultScheduleDays.toMutableList()
                        data.appearanceDays.forEach { appearance ->
                            val index = scheduleDays.indexOfFirst { scheduleDay ->
                                scheduleDay.dayOfTheWeek == appearance.dayOfTheWeek
                            }
                            scheduleDays[index] = scheduleDays[index].copy(
                                startTime = appearance.openingHours?.startTime.toStringDefault(),
                                endTime = appearance.openingHours?.endTime.toStringDefault(),
                                locationDescription = appearance.locationDescription.toStringDefault(),
                                isSelected = true,
                            )
                        }

                        val appearanceDays = _stateFlow.value.appearanceDays
                        scheduleDays.forEach { scheduleDay ->
                            if (scheduleDay.startTime.isNotEmpty() && scheduleDay.endTime.isNotEmpty()) {
                                appearanceDays[scheduleDay.dayOfTheWeek] = AppearanceDaysVo(
                                    dayOfTheWeek = scheduleDay.dayOfTheWeek,
                                    openingHours = OpeningHoursVo(
                                        startTime = scheduleDay.startTime,
                                        endTime = scheduleDay.endTime
                                    ),
                                    locationDescription = scheduleDay.locationDescription,
                                )
                            }
                        }

                        _stateFlow.update { state ->
                            state.copy(
                                bossStoreRetrieve = data.dtoToVo(),
                                selectedStoreCategories = data.categories.map { dto -> dto.categoryId.toStringDefault() },
                                scheduleDays = scheduleDays,
                                appearanceDays = appearanceDays
                            )
                        }
                    }
                }
            }
        }
    }

    fun patchBossStore(
        bossStorePatchModel: BossStorePatchModel,
    ) {
        viewModelScope.launch {
            if (bossStorePatchModel.imageRequestBody == null) {
                bossStoreUseCase.patchBossStore(
                    bossStoreId = bossStorePatchModel.bossStoreId,
                    appearanceDays = bossStorePatchModel.appearanceDays,
                    categoriesIds = bossStorePatchModel.categoriesIds,
                    imageUrl = bossStorePatchModel.imageUrl,
                    introduction = bossStorePatchModel.introduction,
                    menus = bossStorePatchModel.menus?.map { it.toDto() },
                    name = bossStorePatchModel.name,
                    snsUrl = bossStorePatchModel.snsUrl,
                    accountNumber = bossStorePatchModel.accountNumber,
                    accountHolder = bossStorePatchModel.accountHolder,
                    accountBank = bossStorePatchModel.accountBank,
                    contactNumber = bossStorePatchModel.contactNumber
                ).collect {
                    if (it.code == "200") {
                        _stateFlow.update { state ->
                            state.copy(
                                screenType = ScreenType.STORE_INFO
                            )
                        }
                    }
                    if (!it.errorMessage.isNullOrEmpty()) {
                        _stateFlow.update { state ->
                            state.copy(
                                dialogType = DialogType.ERROR_DIALOG,
                                errorMessage = it.errorMessage.toString()
                            )
                        }
                    }
                }
            } else {
                imageUploadUseCase.postImageUpload(
                    fileType = "BOSS_STORE_CERTIFICATION_IMAGE",
                    requestBody = bossStorePatchModel.imageRequestBody
                ).collect { it ->
                    if (it.code == "200") {
                        bossStoreUseCase.patchBossStore(
                            bossStoreId = bossStorePatchModel.bossStoreId,
                            appearanceDays = bossStorePatchModel.appearanceDays,
                            categoriesIds = bossStorePatchModel.categoriesIds,
                            imageUrl = it.data?.imageUrl.toStringDefault(),
                            introduction = bossStorePatchModel.introduction,
                            menus = bossStorePatchModel.menus?.map { it.toDto() },
                            name = bossStorePatchModel.name,
                            snsUrl = bossStorePatchModel.snsUrl,
                            accountNumber = bossStorePatchModel.accountNumber,
                            accountHolder = bossStorePatchModel.accountHolder,
                            accountBank = bossStorePatchModel.accountBank,
                            contactNumber = bossStorePatchModel.contactNumber
                        ).collect {
                            if (it.code == "200") {
                                _stateFlow.update { state ->
                                    state.copy(
                                        screenType = ScreenType.STORE_INFO
                                    )
                                }
                            }
                        }
                    }
                    if (!it.errorMessage.isNullOrEmpty()) {
                        _stateFlow.update { state ->
                            state.copy(
                                dialogType = DialogType.ERROR_DIALOG,
                                errorMessage = it.errorMessage.toString(),
                            )
                        }
                    }
                }
            }
        }
    }

    fun deleteAccountNumbers() {
        viewModelScope.launch {
            bossStoreUseCase.deleteAccountNumbers(
                bossStoreId = _stateFlow.value.bossStoreRetrieve.bossStoreId
            ).collect {
                if (it.code == "200") {
                    _toastFlow.emit(R.string.account_delete_toast)
                    _stateFlow.update { state ->
                        state.copy(
                            screenType = ScreenType.STORE_INFO
                        )
                    }
                }
                if (!it.errorMessage.isNullOrEmpty()) {
                    _stateFlow.update { state ->
                        state.copy(
                            dialogType = DialogType.ERROR_DIALOG,
                            errorMessage = it.errorMessage.toString()
                        )
                    }
                }
            }
        }
    }

    fun getBankEnum() {
        viewModelScope.launch {
            enumMapperUseCase.getBossEnums().collect { enums ->
                enums.data?.let { data ->
                    _stateFlow.update {
                        it.copy(
                            bankTypes = data.dtoToVo()
                        )
                    }
                }
            }
        }
    }

    fun getCategory() {
        viewModelScope.launch {
            val selectedStoreCategories = _stateFlow.value.selectedStoreCategories

            platformStoreCategoryUseCase.getStoreCategories("BOSS_STORE").collect {
                if (it.code.toString() == "200") {
                    it.data?.let { categoriesDtoList ->
                        val categoriesVo = categoriesDtoList.map { storeCategoriesDto ->
                            storeCategoriesDto.dtoToVo().copy(
                                isSelected = selectedStoreCategories.indexOf(storeCategoriesDto.categoryId) > -1
                            )
                        }
                        _stateFlow.update { state ->
                            state.copy(
                                storeCategories = categoriesVo
                            )
                        }
                    }
                }
                if (!it.errorMessage.isNullOrEmpty()) {
                    _stateFlow.update { state ->
                        state.copy(
                            dialogType = DialogType.ERROR_DIALOG,
                            errorMessage = it.errorMessage.toString(),
                        )
                    }
                }
            }
        }
    }

    fun categorySelection(index: Int) {
        val selectedStoreCategories = _stateFlow.value.selectedStoreCategories
        val storeCategories =
            _stateFlow.value.storeCategories.mapIndexed { mapIndex, storeCategory ->
                when {
                    mapIndex != index -> storeCategory
                    storeCategory.isSelected -> storeCategory.copy(isSelected = false)
                    selectedStoreCategories.size < MAX_SELECTED_CATEGORY_COUNT -> storeCategory.copy(isSelected = true)
                    else -> storeCategory
                }
            }

        _stateFlow.update { state ->
            state.copy(
                storeCategories = storeCategories,
                selectedStoreCategories = storeCategories.filter {
                    it.isSelected
                }.map {
                    it.categoryId.toStringDefault()
                }
            )
        }
    }

    fun patchMenu(
        bossStorePatchModel: BossStorePatchModel,
    ) {
        val imageRequestBodyList =
            bossStorePatchModel.menus?.filter { it.imageRequestBody != null }?.map {
                it.imageRequestBody as RequestBody
            }
        _stateFlow.update {
            it.copy(
                dialogType = DialogType.LOADING_DIALOG,
                errorMessage = null
            )
        }
        viewModelScope.launch {
            if (bossStorePatchModel.menus.isNullOrEmpty()) {
                bossStoreUseCase.patchBossStore(
                    bossStoreId = bossStorePatchModel.bossStoreId,
                    menus = listOf()
                ).collect {
                    _stateFlow.update {
                        it.copy(
                            screenType = ScreenType.STORE_INFO,
                            dialogType = DialogType.NONE
                        )
                    }
                }
            } else {
                if (imageRequestBodyList.isNullOrEmpty()) {
                    val menus = bossStorePatchModel.menus.filter {
                        !it.name.isNullOrEmpty() &&
                                it.price != null &&
                                it.price!! > 0
                    }.map {
                        MenusDto(
                            name = it.name,
                            price = it.price,
                        )
                    }
                    bossStoreUseCase.patchBossStore(
                        bossStoreId = bossStorePatchModel.bossStoreId,
                        menus = menus
                    ).collect {
                        _stateFlow.update {
                            it.copy(
                                screenType = ScreenType.STORE_INFO,
                                dialogType = DialogType.NONE
                            )
                        }
                    }
                } else {
                    imageUploadUseCase.postImageUploadBulk(
                        fileType = "BOSS_STORE_MENU_IMAGE",
                        requestBodyList = imageRequestBodyList
                    ).collect { resource ->
                        if (resource.code == "200") {
                            resource.data?.let { dtoList ->
                                var index = 0
                                bossStorePatchModel.menus.map { model ->
                                    if (model.imageRequestBody != null && index < dtoList.size) {
                                        model.copy(
                                            imageUrl = dtoList[index++].imageUrl
                                        )
                                    } else {
                                        model
                                    }
                                }.run {
                                    val menus = this.map { menuModel ->
                                        MenusDto(
                                            imageUrl = menuModel.imageUrl,
                                            name = menuModel.name,
                                            price = menuModel.price,
                                        )
                                    }
                                    bossStoreUseCase.patchBossStore(
                                        bossStoreId = bossStorePatchModel.bossStoreId,
                                        menus = menus
                                    ).collect {
                                        _stateFlow.update { state ->
                                            if (it.data == "OK") {
                                                state.copy(
                                                    screenType = ScreenType.STORE_INFO,
                                                    dialogType = DialogType.NONE
                                                )
                                            } else {
                                                state.copy(
                                                    errorMessage = it.errorMessage,
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    fun updateDaysStartTime(day: String, time: String) {
        _stateFlow.update { state ->
            val updatedAppearanceDays = HashMap(state.appearanceDays)
            val appearanceDaysVo = updatedAppearanceDays[day]

            if (appearanceDaysVo != null) {
                val openingHours = appearanceDaysVo.openingHours.copy(startTime = time)
                updatedAppearanceDays[day] = appearanceDaysVo.copy(openingHours = openingHours)
            }

            state.copy(appearanceDays = updatedAppearanceDays)
        }
    }

    fun updateDaysEndTime(day: String, time: String) {
        _stateFlow.update { state ->
            val updatedAppearanceDays = HashMap(state.appearanceDays)
            val appearanceDaysVo = updatedAppearanceDays[day]

            if (appearanceDaysVo != null) {
                val openingHours = appearanceDaysVo.openingHours.copy(endTime = time)
                updatedAppearanceDays[day] = appearanceDaysVo.copy(openingHours = openingHours)
            }

            state.copy(appearanceDays = updatedAppearanceDays)
        }
    }

    fun updateDaysLocationDescription(day: String, locationDescription: String) {
        _stateFlow.update { state ->
            val updatedAppearanceDays = HashMap(state.appearanceDays)
            val appearanceDaysVo = updatedAppearanceDays[day]

            if (appearanceDaysVo != null) {
                updatedAppearanceDays[day] =
                    appearanceDaysVo.copy(locationDescription = locationDescription)
            }

            state.copy(
                appearanceDays = updatedAppearanceDays
            )
        }
    }

    fun updateScheduleDay(scheduleDay: ScheduleDay) {
        val scheduleDays = _stateFlow.value.scheduleDays.toMutableList()
        val appearanceDays = _stateFlow.value.appearanceDays
        val index = scheduleDays.indexOfFirst { it.dayOfTheWeek == scheduleDay.dayOfTheWeek }
        scheduleDays[index] = scheduleDay
        scheduleDays.forEach {
            if (it.isSelected) {
                appearanceDays[it.dayOfTheWeek] = AppearanceDaysVo(
                    it.dayOfTheWeek,
                    OpeningHoursVo(it.startTime, it.endTime),
                    it.locationDescription,
                )
            } else {
                appearanceDays.remove(it.dayOfTheWeek)
            }
        }
        _stateFlow.update { state ->
            state.copy(
                scheduleDays = scheduleDays,
                appearanceDays = appearanceDays
            )
        }
    }

    fun getFeedbackFull() {
        viewModelScope.launch {
            feedbackUseCase.getFeedbackFull(
                targetType = "BOSS_STORE",
                targetId = _stateFlow.value.bossStoreRetrieve.bossStoreId
            ).collect { feedbackFullDto ->
                val feedbackFulls = feedbackFullDto.data?.map { dto -> dto.dtoToVo() }
                if (feedbackFulls != null) {
                    _stateFlow.update { state ->
                        state.copy(
                            feedbackFulls = feedbackFulls
                        )
                    }
                }
            }
        }
    }

    fun getFeedbackType() {
        viewModelScope.launch {
            feedbackUseCase.getFeedbackTypes(
                targetType = "BOSS_STORE"
            ).collect {
                val feedbackTypes = it.data?.map { dto -> dto.dtoToVo() }

                if (feedbackTypes != null) {
                    _stateFlow.update { state ->
                        state.copy(
                            feedbackTypes = feedbackTypes
                        )
                    }
                }
            }
        }
    }

    fun getStoreReviews() {
        viewModelScope.launch {
            getStoreReviewListUseCase(
                storeId = _stateFlow.value.bossStoreRetrieve.bossStoreId,
                sort = "LATEST",
            ).collect { dto ->
                dto.data?.let { storeReviewDto ->
                    _stateFlow.update { state ->
                        state.copy(
                            reviews = storeReviewDto.contents.map { it.dtoToVo() }.take(3)
                        )
                    }
                }
            }
        }
    }

    fun saveProfile(request: ProfileSaveRequest) {
        if (_stateFlow.value.dialogType == DialogType.LOADING_DIALOG) return
        _stateFlow.update { it.copy(dialogType = DialogType.LOADING_DIALOG, errorMessage = null) }
        viewModelScope.launch {
            val imageUrls = if (request.patch.isPhotoChanged) {
                uploadRepresentativeImages(request) ?: return@launch
            } else {
                null
            }
            bossStoreUseCase.patchBossStore(
                bossStoreId = request.bossStoreId,
                categoriesIds = request.patch.categoriesIds,
                name = request.patch.name,
                snsUrl = request.patch.snsUrl,
                contactNumber = request.patch.contactNumber,
                representativeImageUrls = imageUrls,
            ).collect {
                if (it.code == "200") {
                    _toastFlow.emit(R.string.store_info_updated_toast)
                    _stateFlow.update { state ->
                        state.copy(
                            screenType = ScreenType.STORE_INFO,
                            dialogType = DialogType.NONE
                        )
                    }
                } else {
                    showProfileSaveError(it.errorMessage)
                }
            }
        }
    }

    private suspend fun uploadRepresentativeImages(request: ProfileSaveRequest): List<String>? {
        if (request.newPhotoBodies.isEmpty()) {
            return request.photos.resolveImageUrls(listOf())
        }
        val result = imageUploadUseCase.postImageUploadBulk(
            fileType = "BOSS_STORE_IMAGE",
            requestBodyList = request.newPhotoBodies
        ).first()
        val uploadedUrls = result.data?.mapNotNull { it.imageUrl }
        val imageUrls = if (result.code == "200" && uploadedUrls != null) {
            request.photos.resolveImageUrls(uploadedUrls)
        } else {
            null
        }
        if (imageUrls == null) showProfileSaveError(result.errorMessage)
        return imageUrls
    }

    private fun showProfileSaveError(errorMessage: String?) {
        _stateFlow.update { state ->
            state.copy(
                dialogType = DialogType.ERROR_DIALOG,
                errorMessage = errorMessage
            )
        }
    }

    fun putStickersReplace(reviewId: String, stickers: String) {
        viewModelScope.launch {

            val code = putStickersReplaceUseCase(
                storeId = _stateFlow.value.bossStoreRetrieve.bossStoreId,
                reviewId = reviewId,
                stickers = stickers
            ).code

            if (code == "200") {
                getStoreReviews()
            }
        }
    }
}

private const val MAX_SELECTED_CATEGORY_COUNT = 3
