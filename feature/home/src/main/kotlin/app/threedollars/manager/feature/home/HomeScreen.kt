package app.threedollars.manager.feature.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.threedollars.common.ext.toStringDefault
import app.threedollars.manager.feature.home.components.AroundStoreBubble
import app.threedollars.manager.feature.home.components.HomeBottomOff
import app.threedollars.manager.feature.home.components.HomeBottomOn
import app.threedollars.manager.feature.home.components.HomeSpacing
import app.threedollars.manager.feature.home.components.HomeTextStyles
import app.threedollars.manager.feature.home.components.MapView
import app.threedollars.manager.feature.home.components.StorePreferenceButton
import app.threedollars.manager.feature.home.model.BossStoreRetrieveAroundVo
import com.naver.maps.geometry.LatLng
import com.naver.maps.map.compose.CameraPositionState
import kotlin.math.roundToInt

@Composable
internal fun HomeScreen(
    uiState: HomeState,
    cameraPositionState: CameraPositionState,
    onStoreStateUpdate: (StoreStateType, LatLng) -> Unit,
    onCurrentLocationClick: () -> Unit,
    onPreferenceClick: () -> Unit,
    onSettingGuideClick: () -> Unit,
    onShowOtherStoresClick: () -> Unit,
    onAroundStoreClick: (String) -> Unit,
    onMapClick: () -> Unit,
) {
    val density = LocalDensity.current
    var bottomCardHeight by remember { mutableStateOf(0.dp) }

    Box(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = (bottomCardHeight - HomeSpacing.mapOverlapUnderCard).coerceAtLeast(0.dp))
        ) {
            MapView(
                modifier = Modifier,
                cameraPositionState = cameraPositionState,
                openLocation = uiState.storeMarkerLocation,
                currentLocation = uiState.currentLocation,
                showOtherStores = uiState.showOtherStores,
                bossStoreArounds = uiState.bossStoreRetrieveArounds,
                selectedAroundStoreId = uiState.selectedAroundStoreId,
                openStatus = uiState.bossStoreRetrieveMe.openStatus.status,
                onAroundStoreClick = onAroundStoreClick,
                onMapClick = onMapClick,
            )
            uiState.selectedAroundStore?.let { store ->
                SelectedAroundStoreBubble(cameraPositionState = cameraPositionState, store = store)
            }
            AddressBar(
                address = if (uiState.isAddressUnknown) stringResource(id = R.string.home_address_unknown) else uiState.address,
                onPreferenceClick = onPreferenceClick,
            )
            MapControls(
                modifier = Modifier.align(Alignment.BottomStart),
                showOtherStores = uiState.showOtherStores,
                onShowOtherStoresClick = onShowOtherStoresClick,
                onCurrentLocationClick = onCurrentLocationClick,
            )
        }
        val bottomCardModifier = Modifier
            .align(Alignment.BottomStart)
            .onSizeChanged { bottomCardHeight = with(density) { it.height.toDp() } }
        if (uiState.isOpen) {
            HomeBottomOn(
                bottomCardModifier,
                uiState.bossStoreRetrieveMe.openStatus.openStartDateTime.toStringDefault()
            ) {
                onStoreStateUpdate(StoreStateType.CLOSE, cameraPositionState.position.target)
            }
        } else {
            HomeBottomOff(
                modifier = bottomCardModifier,
                showSettingGuide = uiState.autoOpenClose.showSettingGuide,
                onStartClick = {
                    if (uiState.location.latitude != 0.0) {
                        onStoreStateUpdate(StoreStateType.OPEN, cameraPositionState.position.target)
                    }
                },
                onSettingGuideClick = onSettingGuideClick,
            )
        }
    }
}

@Composable
private fun AddressBar(address: String, onPreferenceClick: () -> Unit) {
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = HomeSpacing.screenHorizontal, end = HomeSpacing.screenHorizontal, top = HomeSpacing.addressTop),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = address,
            style = HomeTextStyles.address.copy(textAlign = TextAlign.Center),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .weight(1f)
                .height(HomeSpacing.addressHeight)
                .shadow(elevation = 4.dp, shape = shape)
                .background(Color.White, shape = shape)
                .padding(horizontal = HomeSpacing.addressInnerHorizontal)
                .wrapContentHeight(Alignment.CenterVertically),
        )
        Spacer(modifier = Modifier.width(8.dp))
        StorePreferenceButton(onClick = onPreferenceClick)
    }
}

@Composable
private fun MapControls(
    modifier: Modifier,
    showOtherStores: Boolean,
    onShowOtherStoresClick: () -> Unit,
    onCurrentLocationClick: () -> Unit,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                start = HomeSpacing.screenHorizontal,
                end = HomeSpacing.currentLocationEnd,
                bottom = HomeSpacing.mapControlsAboveCard + HomeSpacing.mapOverlapUnderCard,
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier
                .height(HomeSpacing.showOtherStoresHeight)
                .clip(RoundedCornerShape(8.dp))
                .background(Color.White)
                .clickable(onClick = onShowOtherStoresClick)
                .padding(start = 12.dp, end = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(id = if (showOtherStores) R.drawable.ic_check else R.drawable.ic_uncheck),
                contentDescription = null,
                modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(id = R.string.home_show_other_stores),
                style = HomeTextStyles.showOtherStores,
            )
        }
        Image(
            painter = painterResource(id = R.drawable.ic_location),
            contentDescription = "내 위치 아이콘",
            modifier = Modifier
                .clip(RoundedCornerShape(32.dp))
                .clickable(onClick = onCurrentLocationClick),
        )
    }
}

@Composable
private fun SelectedAroundStoreBubble(
    cameraPositionState: CameraPositionState,
    store: BossStoreRetrieveAroundVo,
) {
    val cameraPosition = cameraPositionState.position
    val projection = cameraPositionState.projection ?: return
    val density = LocalDensity.current
    val markerClearancePx = with(density) { (SELECTED_MARKER_HEIGHT + BUBBLE_GAP).roundToPx() }
    val edgePaddingPx = with(density) { BUBBLE_EDGE_PADDING.roundToPx() }
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val anchor = remember(cameraPosition, store.location, constraints.maxWidth, constraints.maxHeight) {
            projection.toScreenLocation(LatLng(store.location.latitude, store.location.longitude))
        }
        Layout(
            modifier = Modifier.fillMaxSize(),
            content = {
                AroundStoreBubble(
                    store = store,
                    modifier = Modifier.pointerInput(store.bossStoreId) { detectTapGestures { } },
                )
            },
        ) { measurables, layoutConstraints ->
            val placeable = measurables.first().measure(layoutConstraints.copy(minWidth = 0, minHeight = 0))
            layout(layoutConstraints.maxWidth, layoutConstraints.maxHeight) {
                val maxX = (layoutConstraints.maxWidth - placeable.width - edgePaddingPx).coerceAtLeast(edgePaddingPx)
                val x = (anchor.x.roundToInt() - placeable.width / 2).coerceIn(edgePaddingPx, maxX)
                val y = anchor.y.roundToInt() - markerClearancePx - placeable.height
                placeable.place(x, y)
            }
        }
    }
}

private val SELECTED_MARKER_HEIGHT: Dp = 33.dp
private val BUBBLE_GAP: Dp = 6.dp
private val BUBBLE_EDGE_PADDING: Dp = 8.dp
