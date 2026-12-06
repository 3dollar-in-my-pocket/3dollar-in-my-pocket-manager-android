package app.threedollars.domain.repository

import androidx.paging.PagingData
import app.threedollars.common.Resource
import app.threedollars.domain.dto.AppearanceDaysRequestDto
import app.threedollars.domain.dto.BossEnumsDto
import app.threedollars.domain.dto.BossStoreRetrieveAroundDto
import app.threedollars.domain.dto.BossStoreRetrieveDto
import app.threedollars.domain.dto.ContentsDto
import app.threedollars.domain.dto.FaqCategoriesDto
import app.threedollars.domain.dto.FaqDto
import app.threedollars.domain.dto.FeedbackFullDto
import app.threedollars.domain.dto.FeedbackTypesDto
import app.threedollars.domain.dto.ImageUploadDto
import app.threedollars.domain.dto.MenusDto
import app.threedollars.domain.dto.StoreCategoriesDto
import app.threedollars.domain.dto.StoreRecommendationDto
import kotlinx.coroutines.flow.Flow
import okhttp3.RequestBody

interface StoreRepository {

    fun putBossStore(
        bossStoreId: String,
        appearanceDays: List<AppearanceDaysRequestDto> = listOf(),
        categoriesIds: List<String> = listOf(),
        imageUrl: String? = null,
        introduction: String? = null,
        menus: List<MenusDto> = listOf(),
        name: String? = null,
        snsUrl: String? = null
    ): Flow<Resource<String>>

    fun patchBossStore(
        bossStoreId: String,
        appearanceDays: List<AppearanceDaysRequestDto>? = null,
        categoriesIds: List<String>? = null,
        imageUrl: String? = null,
        introduction: String? = null,
        menus: List<MenusDto>? = null,
        name: String? = null,
        snsUrl: String? = null,
        accountNumber: String? = null,
        accountHolder: String? = null,
        accountBank: String? = null,
        contactNumber: String? = null,
        representativeImageUrls: List<String>? = null,
    ): Flow<Resource<String>>

    fun deleteBossStoreAccountNumbers(bossStoreId: String): Flow<Resource<String>>

    fun deleteBossStoreOpen(bossStoreId: String): Flow<Resource<String>>

    fun postBossStoreOpen(bossStoreId: String, mapLatitude: Double, mapLongitude: Double): Flow<Resource<String>>

    fun getBossStoreRetrieveSpecific(bossStoreId: String, latitude: Double, longitude: Double): Flow<Resource<BossStoreRetrieveDto>>

    fun getBossStoreRetrieveMe(): Flow<Resource<BossStoreRetrieveDto>>

    fun getBossStoreRetrieveAround(
        mapLatitude: Double,
        mapLongitude: Double,
        deviceLatitude: Double?,
        deviceLongitude: Double?,
    ): Flow<Resource<List<BossStoreRetrieveAroundDto>>>

    fun getStoreRecommendation(storeId: String, date: String): Flow<Resource<StoreRecommendationDto>>

    fun getBossEnums(): Flow<Resource<BossEnumsDto>>

    fun getFaqCategories(): Flow<Resource<List<FaqCategoriesDto>>>

    fun getFaqs(category: String = ""): Flow<Resource<List<FaqDto>>>

    fun getFeedbackFull(targetType: String, targetId: String): Flow<Resource<List<FeedbackFullDto>>>

    fun getFeedbackSpecific(targetId: String): Flow<PagingData<ContentsDto>>

    fun getFeedbackTypes(targetType: String): Flow<Resource<List<FeedbackTypesDto>>>

    fun postImageUpload(fileType: String, requestBody: RequestBody): Flow<Resource<ImageUploadDto>>

    fun postImageUploadBulk(fileType: String, requestBodyList: List<RequestBody>): Flow<Resource<List<ImageUploadDto>>>

    fun getStoreCategories(storeType: String): Flow<Resource<List<StoreCategoriesDto>>>
}
