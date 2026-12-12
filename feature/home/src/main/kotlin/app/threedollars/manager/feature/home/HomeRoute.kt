package app.threedollars.manager.feature.home

import android.Manifest
import android.content.Context
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.threedollars.common.analytics.AnalyticsLogger
import app.threedollars.common.ui.DoubleBackExitHandler
import app.threedollars.manager.feature.home.components.AutoOpenCloseAlertDialog
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.rememberMultiplePermissionsState
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.naver.maps.geometry.LatLng
import com.naver.maps.map.CameraPosition
import com.naver.maps.map.NaverMap.DEFAULT_CAMERA_POSITION
import com.naver.maps.map.compose.rememberCameraPositionState

internal const val HOME_MAP_ZOOM = 17.0

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun HomeRoute(
    onPreferenceNavigate: (storeId: String) -> Unit,
) {
    val viewModel: HomeViewModel = hiltViewModel()

    val uiState by viewModel.stateFlow.collectAsStateWithLifecycle()

    val context = LocalContext.current

    val locationPermissionsState = rememberMultiplePermissionsState(
        listOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )
    )
    val fusedLocationClient: FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(context)

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition(DEFAULT_CAMERA_POSITION.target, HOME_MAP_ZOOM)
    }

    LaunchedEffect(locationPermissionsState.allPermissionsGranted) {
        if (locationPermissionsState.allPermissionsGranted) {
            currentLocationState(
                context = context,
                fusedLocationClient = fusedLocationClient,
                onCurrentLocation = viewModel::getBossStoreAround
            )
        } else {
            locationPermissionsState.launchMultiplePermissionRequest()
            viewModel.updateAddress("위치권한을 허락해주세요.")
        }
    }

    LaunchedEffect(uiState.currentLocation) {
        cameraPositionState.position =
            CameraPosition(uiState.currentLocation, cameraPositionState.position.zoom)
    }

    LaunchedEffect(cameraPositionState, uiState.isOpen, uiState.hasCurrentLocation, uiState.openLocation) {
        snapshotFlow { cameraPositionState.position.target }
            .collect(viewModel::onCameraTargetChanged)
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.refreshPreference()
    }

    DoubleBackExitHandler()

    val navigatePreference = {
        onPreferenceNavigate(uiState.bossStoreRetrieveMe.bossStoreId)
    }

    if (uiState.autoOpenClose.showAlert) {
        AutoOpenCloseAlertDialog(
            onPreferenceClick = {
                viewModel.dismissAutoOpenCloseAlert()
                navigatePreference()
            },
            onDismiss = viewModel::dismissAutoOpenCloseAlert
        )
    }

    HomeScreen(
        uiState = uiState,
        cameraPositionState = cameraPositionState,
        onStoreStateUpdate = { storeStateType, _ ->
            when (storeStateType) {
                StoreStateType.OPEN -> viewModel.onStartClick {
                    openStoreIfInRange(context, viewModel, uiState.currentLocation, cameraPositionState.position.target)
                }
                StoreStateType.CLOSE -> viewModel.onShutterClick()
            }
        },
        onCurrentLocationClick = {
            currentLocationState(
                context = context,
                fusedLocationClient = fusedLocationClient,
                onCurrentLocation = { newLocation ->
                    cameraPositionState.position =
                        CameraPosition(newLocation, cameraPositionState.position.zoom)
                    viewModel.getBossStoreAround(newLocation)
                }
            )
        },
        onPreferenceClick = navigatePreference,
        onSettingGuideClick = {
            AnalyticsLogger.logEvent(
                context,
                HomeLog.EVENT_CLICK_AUTO_OPEN_CLOSE_SETTING_GUIDE,
                mapOf(HomeLog.PARAM_SCREEN to HomeLog.SCREEN_HOME),
            )
            navigatePreference()
        },
        onShowOtherStoresClick = viewModel::toggleOtherStores,
        onAroundStoreClick = viewModel::selectAroundStore,
        onMapClick = viewModel::clearAroundStoreSelection,
    )
}

private fun openStoreIfInRange(context: Context, viewModel: HomeViewModel, currentLocation: LatLng, target: LatLng) {
    if (currentLocation.distanceTo(target) <= 100) {
        viewModel.storeOpen(location = target)
    } else {
        Toast.makeText(context, "빨간 원(현재 위치의 반경 100m이내) 안에서 장사를 시작해주세요.", Toast.LENGTH_LONG).show()
    }
}
