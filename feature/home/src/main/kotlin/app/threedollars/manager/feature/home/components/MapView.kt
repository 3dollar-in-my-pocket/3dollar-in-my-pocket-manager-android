package app.threedollars.manager.feature.home.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import app.threedollars.common.ui.Pink_OP20
import app.threedollars.manager.feature.home.R
import app.threedollars.manager.feature.home.StoreStateType
import app.threedollars.manager.feature.home.model.BossStoreRetrieveAroundVo
import com.naver.maps.geometry.LatLng
import com.naver.maps.map.compose.CameraPositionState
import com.naver.maps.map.compose.CircleOverlay
import com.naver.maps.map.compose.ExperimentalNaverMapApi
import com.naver.maps.map.compose.LocationTrackingMode
import com.naver.maps.map.compose.MapProperties
import com.naver.maps.map.compose.MapUiSettings
import com.naver.maps.map.compose.Marker
import com.naver.maps.map.compose.MarkerState
import com.naver.maps.map.compose.NaverMap
import com.naver.maps.map.overlay.OverlayImage

private const val SELECTED_AROUND_MARKER_Z_INDEX = 1

@OptIn(ExperimentalNaverMapApi::class)
@Composable
internal fun MapView(
    modifier: Modifier,
    cameraPositionState: CameraPositionState,
    openLocation: LatLng,
    currentLocation: LatLng,
    showOtherStores: Boolean,
    bossStoreArounds: List<BossStoreRetrieveAroundVo>,
    selectedAroundStoreId: String?,
    openStatus: StoreStateType,
    onAroundStoreClick: (String) -> Unit,
    onMapClick: () -> Unit,
) {
    NaverMap(
        modifier = modifier,
        cameraPositionState = cameraPositionState,
        properties = MapProperties(locationTrackingMode = LocationTrackingMode.None),
        uiSettings = MapUiSettings(isZoomControlEnabled = false, isLocationButtonEnabled = false),
        onMapClick = { _, _ -> onMapClick() },
    ) {
        val myMarkerLocation = if (openStatus == StoreStateType.OPEN) openLocation else cameraPositionState.position.target
        Marker(
            state = MarkerState(myMarkerLocation),
            icon = OverlayImage.fromResource(R.drawable.ic_marker)
        )
        CircleOverlay(center = currentLocation, color = Pink_OP20, radius = 110.0)
        if (showOtherStores) {
            bossStoreArounds.forEach { store ->
                val isSelected = store.bossStoreId == selectedAroundStoreId
                Marker(
                    state = MarkerState(LatLng(store.location.latitude, store.location.longitude)),
                    icon = OverlayImage.fromResource(
                        if (isSelected) R.drawable.ic_marker_around_selected else R.drawable.ic_marker_disable
                    ),
                    zIndex = if (isSelected) SELECTED_AROUND_MARKER_Z_INDEX else 0,
                    onClick = {
                        onAroundStoreClick(store.bossStoreId)
                        true
                    },
                )
            }
        }
    }
}
