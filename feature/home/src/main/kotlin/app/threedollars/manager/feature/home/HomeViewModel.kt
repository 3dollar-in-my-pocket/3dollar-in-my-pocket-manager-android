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
import app.threedollars.manager.feature.home.model.dtoToVo
import com.naver.maps.geometry.LatLng
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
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

    private val _stateFlow: MutableStateFlow<HomeState> = MutableStateFlow(HomeState())

    val stateFlow: StateFlow<HomeState> = _stateFlow.asStateFlow()

    private var addressJob: Job? = null

    init {
        getBossStoreRetrieveMe()
    }

    private fun getBossStoreRetrieveMe() {
        viewModelScope.launch(exceptionHandler) {
            bossStoreRetrieveUseCase.getBossStoreRetrieveMe().collect {
                if (it.code.toString() == "200") {
                    it.data?.let { data ->
                        _stateFlow.update { state ->
                            state.copy(
                                bossStoreRetrieveMe = data.dtoToVo()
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

    fun onShutterClick() {
        when (_stateFlow.value.autoOpenClose.shutterAction) {
            ShutterAction.SHOW_AUTO_OPEN_CLOSE_ALERT -> _stateFlow.update { state ->
                state.copy(autoOpenClose = state.autoOpenClose.onShutterClick())
            }

            ShutterAction.CLOSE_STORE -> storeClosed()
        }
    }

    fun dismissAutoOpenCloseAlert() {
        _stateFlow.update { state ->
            state.copy(autoOpenClose = state.autoOpenClose.dismissAlert())
        }
    }

    fun onCurrentLocationFound(latLng: LatLng) {
        loadAddress(latLng)
        loadBossStoreAround(latLng)
    }

    fun onLocationPermissionDenied() {
        addressJob?.cancel()
        _stateFlow.update { state -> state.copy(address = HomeAddress.LocationPermissionRequired) }
    }

    fun onLocationUnavailable() {
        _stateFlow.update { state -> state.copy(address = state.address.whenLocationUnavailable()) }
    }

    private fun loadAddress(latLng: LatLng) {
        addressJob?.cancel()
        addressJob = viewModelScope.launch(exceptionHandler) {
            val result = getAddressByLocationUseCase(latitude = latLng.latitude, longitude = latLng.longitude)
            _stateFlow.update { state -> state.copy(address = HomeAddress.from(result)) }
        }
    }

    private fun loadBossStoreAround(latLng: LatLng) {
        viewModelScope.launch(exceptionHandler) {
            bossStoreRetrieveUseCase.getBossStoreRetrieveAround(
                mapLatitude = latLng.latitude,
                mapLongitude = latLng.longitude
            ).collect {
                if (it.code.toString() == "200") {
                    it.data?.let { data ->
                        _stateFlow.update { state ->
                            state.copy(
                                location = latLng,
                                openLocation = latLng,
                                currentLocation = latLng,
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

    private fun getCurrentTime(): String {
        val formatter = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
        formatter.format(Date())
        return formatter.format(Date())
    }
}
