package app.threedollars.manager.feature.home

import app.threedollars.domain.dto.StorePreferenceDto
import app.threedollars.manager.feature.home.model.BossStoreRetrieveAroundVo
import app.threedollars.manager.feature.home.model.BossStoreRetrieveVo
import com.naver.maps.geometry.LatLng
import com.naver.maps.map.NaverMap.DEFAULT_CAMERA_POSITION

internal data class HomeState(
    val openLocation: LatLng? = null,
    val location: LatLng = DEFAULT_CAMERA_POSITION.target,
    val currentLocation: LatLng = DEFAULT_CAMERA_POSITION.target,
    val address: String = "",
    val isAddressUnknown: Boolean = false,
    val bossStoreRetrieveMe: BossStoreRetrieveVo = BossStoreRetrieveVo(),
    val bossStoreRetrieveArounds: List<BossStoreRetrieveAroundVo> = listOf(),
    val autoOpenClose: AutoOpenCloseState = AutoOpenCloseState(),
    val hasCurrentLocation: Boolean = false,
    val showOtherStores: Boolean = false,
    val selectedAroundStoreId: String? = null,
) {
    val isOpen: Boolean
        get() = bossStoreRetrieveMe.openStatus.status == StoreStateType.OPEN

    val storeMarkerLocation: LatLng
        get() = openLocation ?: currentLocation

    val selectedAroundStore: BossStoreRetrieveAroundVo?
        get() = if (showOtherStores) bossStoreRetrieveArounds.firstOrNull { it.bossStoreId == selectedAroundStoreId } else null

    fun toggleOtherStores() = copy(showOtherStores = !showOtherStores, selectedAroundStoreId = null)

    fun selectAroundStore(bossStoreId: String) = copy(selectedAroundStoreId = bossStoreId)

    fun clearAroundStoreSelection() = copy(selectedAroundStoreId = null)
}

internal data class AutoOpenCloseState(
    val autoOpenCloseControl: Boolean = false,
    val showAlert: Boolean = false,
    val isPreferenceLoaded: Boolean = false,
) {
    val showSettingGuide: Boolean
        get() = isPreferenceLoaded && !autoOpenCloseControl

    val manualChangeAction: ManualChangeAction
        get() = if (autoOpenCloseControl) ManualChangeAction.SHOW_AUTO_OPEN_CLOSE_ALERT else ManualChangeAction.PROCEED

    fun withPreference(preference: StorePreferenceDto) =
        copy(autoOpenCloseControl = preference.autoOpenCloseControl, isPreferenceLoaded = true)

    fun onManualChangeClick() = when (manualChangeAction) {
        ManualChangeAction.SHOW_AUTO_OPEN_CLOSE_ALERT -> copy(showAlert = true)
        ManualChangeAction.PROCEED -> this
    }

    fun dismissAlert() = copy(showAlert = false)
}

internal enum class ManualChangeAction {
    PROCEED,
    SHOW_AUTO_OPEN_CLOSE_ALERT,
}

internal enum class StoreStateType {
    OPEN,
    CLOSE
}
