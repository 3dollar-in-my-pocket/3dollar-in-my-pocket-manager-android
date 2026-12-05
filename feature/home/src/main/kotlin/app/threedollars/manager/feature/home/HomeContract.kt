package app.threedollars.manager.feature.home

import app.threedollars.common.Resource
import app.threedollars.domain.dto.AddressDto
import app.threedollars.domain.dto.StorePreferenceDto
import app.threedollars.manager.feature.home.model.BossStoreRetrieveAroundVo
import app.threedollars.manager.feature.home.model.BossStoreRetrieveVo
import com.naver.maps.geometry.LatLng
import com.naver.maps.map.NaverMap.DEFAULT_CAMERA_POSITION

internal data class HomeState(
    val openLocation: LatLng = DEFAULT_CAMERA_POSITION.target,
    val location: LatLng = DEFAULT_CAMERA_POSITION.target,
    val currentLocation: LatLng = DEFAULT_CAMERA_POSITION.target,
    val address: HomeAddress = HomeAddress.None,
    val bossStoreRetrieveMe: BossStoreRetrieveVo = BossStoreRetrieveVo(),
    val bossStoreRetrieveArounds: List<BossStoreRetrieveAroundVo> = listOf(),
    val autoOpenClose: AutoOpenCloseState = AutoOpenCloseState(),
)

internal sealed interface HomeAddress {
    data object None : HomeAddress
    data object LocationPermissionRequired : HomeAddress
    data object Unknown : HomeAddress
    data class Found(val fullAddress: String) : HomeAddress

    fun whenLocationUnavailable(): HomeAddress = if (this == None) Unknown else this

    companion object {
        fun from(result: Resource<AddressDto>): HomeAddress {
            val fullAddress = result.data?.fullAddress?.trim().orEmpty()
            return if (result is Resource.Success && fullAddress.isNotEmpty()) Found(fullAddress) else Unknown
        }
    }
}

internal data class AutoOpenCloseState(
    val autoOpenCloseControl: Boolean = false,
    val showAlert: Boolean = false,
) {
    val shutterAction: ShutterAction
        get() = if (autoOpenCloseControl) ShutterAction.SHOW_AUTO_OPEN_CLOSE_ALERT else ShutterAction.CLOSE_STORE

    fun withPreference(preference: StorePreferenceDto) = copy(autoOpenCloseControl = preference.autoOpenCloseControl)

    fun onShutterClick() = when (shutterAction) {
        ShutterAction.SHOW_AUTO_OPEN_CLOSE_ALERT -> copy(showAlert = true)
        ShutterAction.CLOSE_STORE -> this
    }

    fun dismissAlert() = copy(showAlert = false)
}

internal enum class ShutterAction {
    CLOSE_STORE,
    SHOW_AUTO_OPEN_CLOSE_ALERT,
}

internal enum class StoreStateType {
    OPEN,
    CLOSE
}
