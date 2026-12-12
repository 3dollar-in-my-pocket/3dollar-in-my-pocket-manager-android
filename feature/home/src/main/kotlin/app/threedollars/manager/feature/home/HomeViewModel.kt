package app.threedollars.manager.feature.home

import android.util.Log
import androidx.lifecycle.viewModelScope
import app.threedollars.common.BaseViewModel
import app.threedollars.common.Resource
import app.threedollars.common.ext.toStringDefault
import app.threedollars.domain.usecase.BossStoreOpenUseCase
import app.threedollars.domain.usecase.BossStoreRetrieveUseCase
import app.threedollars.domain.usecase.GetAddressByLocationUseCase
import app.threedollars.domain.usecase.GetStorePreferenceUseCase
import app.threedollars.manager.feature.home.model.BossStoreRetrieveVo
import app.threedollars.manager.feature.home.model.dtoToVo
import com.naver.maps.geometry.LatLng
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
internal class HomeViewModel @Inject constructor(
    private val bossStoreRetrieveUseCase: BossStoreRetrieveUseCase,
    private val bossStoreOpenUseCase: BossStoreOpenUseCase,
    private val getStorePreferenceUseCase: GetStorePreferenceUseCase,
    private val getAddressByLocationUseCase: GetAddressByLocationUseCase,
) : BaseViewModel() {

    private var addressLookupJob: Job? = null
    private var lastAddressLookup: GeoPoint? = null
    private var pendingAddressLookup: GeoPoint? = null

    private val _stateFlow: MutableStateFlow<HomeState> = MutableStateFlow(HomeState())

    val stateFlow: StateFlow<HomeState> = _stateFlow.asStateFlow()

    init {
        getBossStoreRetrieveMe()
    }

    private fun getBossStoreRetrieveMe() {
        viewModelScope.launch(exceptionHandler) {
            bossStoreRetrieveUseCase.getBossStoreRetrieveMe().collect {
                if (it.code.toString() == "200") {
                    it.data?.let { data ->
                        val store = data.dtoToVo()
                        _stateFlow.update { state ->
                            state.copy(
                                bossStoreRetrieveMe = store,
                                openLocation = store.openLocationOrNull() ?: state.openLocation,
                            )
                        }
                        refreshPreference()
                    }
                }
            }
        }
    }

    fun refreshPreference() {
        val storeId = _stateFlow.value.bossStoreRetrieveMe.bossStoreId
        if (storeId.isEmpty()) return
        viewModelScope.launch(exceptionHandler) {
            val result = getStorePreferenceUseCase(storeId = storeId)
            val preference = result.data
            if (result is Resource.Success && preference != null) {
                _stateFlow.update { state ->
                    state.copy(autoOpenClose = state.autoOpenClose.withPreference(preference))
                }
            }
        }
    }

    fun onStartClick(openStore: () -> Unit) {
        onManualChangeClick(proceed = openStore)
    }

    fun onShutterClick() {
        onManualChangeClick(proceed = ::storeClosed)
    }

    private fun onManualChangeClick(proceed: () -> Unit) {
        when (_stateFlow.value.autoOpenClose.manualChangeAction) {
            ManualChangeAction.SHOW_AUTO_OPEN_CLOSE_ALERT -> _stateFlow.update { state ->
                state.copy(autoOpenClose = state.autoOpenClose.onManualChangeClick())
            }

            ManualChangeAction.PROCEED -> proceed()
        }
    }

    fun dismissAutoOpenCloseAlert() {
        _stateFlow.update { state ->
            state.copy(autoOpenClose = state.autoOpenClose.dismissAlert())
        }
    }

    fun getBossStoreAround(latLng: LatLng) {
        _stateFlow.update { state ->
            state.copy(location = latLng, currentLocation = latLng, hasCurrentLocation = true)
        }
        viewModelScope.launch(exceptionHandler) {
            bossStoreRetrieveUseCase.getBossStoreRetrieveAround(
                mapLatitude = latLng.latitude,
                mapLongitude = latLng.longitude,
                deviceLatitude = latLng.latitude,
                deviceLongitude = latLng.longitude,
            ).collect {
                if (it.code.toString() == "200") {
                    it.data?.let { data ->
                        _stateFlow.update { state ->
                            state.copy(
                                bossStoreRetrieveArounds = data.map { bossStoreRetrieveAroundDto -> bossStoreRetrieveAroundDto.dtoToVo() }
                            )
                        }
                    }
                }
            }
        }
    }

    fun storeOpen(
        location: LatLng,
    ) {
        viewModelScope.launch(exceptionHandler) {
            val bossStoreId = _stateFlow.value.bossStoreRetrieveMe.bossStoreId.toStringDefault()
            bossStoreOpenUseCase.postBossStoreOpen(
                bossStoreId = bossStoreId,
                mapLatitude = location.latitude,
                mapLongitude = location.longitude
            ).collect {
                _stateFlow.update { state ->
                    state.copy(
                        openLocation = location,
                        bossStoreRetrieveMe = state.bossStoreRetrieveMe.copy(
                            openStatus = state.bossStoreRetrieveMe.openStatus.copy(
                                status = StoreStateType.OPEN,
                                openStartDateTime = getCurrentTime()
                            )
                        )
                    )
                }
            }
        }
    }

    private fun storeClosed() {
        viewModelScope.launch(exceptionHandler) {
            val bossStoreId = _stateFlow.value.bossStoreRetrieveMe.bossStoreId.toStringDefault()

            bossStoreOpenUseCase.deleteBossStoreOpen(
                bossStoreId = bossStoreId
            ).collect {
                _stateFlow.update { state ->
                    state.copy(
                        location = state.currentLocation,
                        openLocation = null,
                        bossStoreRetrieveMe = state.bossStoreRetrieveMe.copy(
                            openStatus = state.bossStoreRetrieveMe.openStatus.copy(
                                status = StoreStateType.CLOSE
                            )
                        )
                    )
                }
            }
        }
    }

    fun onCameraTargetChanged(cameraTarget: LatLng) {
        val state = _stateFlow.value
        if (!state.hasCurrentLocation) return
        val lookup = AddressLookupPolicy.plan(
            isOpen = state.isOpen,
            storeLocation = state.storeMarkerLocation.toGeoPoint(),
            cameraTarget = cameraTarget.toGeoPoint(),
            lastLookup = lastAddressLookup,
        )
        if (isAlreadyLookingUp(lookup)) return
        addressLookupJob?.cancel()
        pendingAddressLookup = lookup?.target
        addressLookupJob = lookup?.let(::launchAddressLookup)
    }

    private fun isAlreadyLookingUp(lookup: AddressLookup?): Boolean =
        lookup != null && lookup.target == pendingAddressLookup && addressLookupJob?.isActive == true

    private fun launchAddressLookup(lookup: AddressLookup): Job = viewModelScope.launch(exceptionHandler) {
        delay(lookup.delayMillis)
        val result = getAddressByLocationUseCase(latitude = lookup.target.latitude, longitude = lookup.target.longitude)
        val fullAddress = result.data?.fullAddress
        lastAddressLookup = lookup.target
        if (result is Resource.Success && !fullAddress.isNullOrBlank()) {
            updateAddress(fullAddress)
        } else {
            _stateFlow.update { it.copy(isAddressUnknown = true) }
        }
    }

    fun toggleOtherStores() {
        _stateFlow.update { it.toggleOtherStores() }
    }

    fun selectAroundStore(bossStoreId: String) {
        _stateFlow.update { it.selectAroundStore(bossStoreId) }
    }

    fun clearAroundStoreSelection() {
        _stateFlow.update { it.clearAroundStoreSelection() }
    }

    fun updateAddress(address: String) {
        _stateFlow.update { state ->
            state.copy(
                address = address,
                isAddressUnknown = false,
            )
        }
    }

    private fun getCurrentTime(): String {
        val formatter = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
        formatter.format(Date())
        return formatter.format(Date())
    }

    private fun BossStoreRetrieveVo.openLocationOrNull(): LatLng? {
        val storeLocation = location ?: return null
        if (openStatus.status != StoreStateType.OPEN) return null
        return LatLng(storeLocation.latitude, storeLocation.longitude)
    }
}
