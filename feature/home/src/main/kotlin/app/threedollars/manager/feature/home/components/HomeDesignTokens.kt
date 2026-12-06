package app.threedollars.manager.feature.home.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.threedollars.common.ui.Gray100
import app.threedollars.common.ui.Gray40
import app.threedollars.common.ui.Gray50
import app.threedollars.common.ui.Green
import app.threedollars.common.ui.White

internal object HomeTextStyles {
    val address = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Color.Black)
    val showOtherStores = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Medium, color = Gray100, letterSpacing = (-0.4).sp)
    val offTitle = TextStyle(fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = Gray100)
    val offDescription = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Normal, color = Gray100)
    val onTitle = TextStyle(fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = White)
    val onTimer = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Bold, color = White)
    val toggleButton = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Bold)
    val settingGuideQuestion = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Normal, color = Gray50)
    val settingGuideAction = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Green)
    val bubbleName = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Gray100)
    val bubbleStatus = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Medium)
    val bubbleMeta = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Normal, color = Gray50)
    val bubbleAddress = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Normal, color = Gray40)
    val ratingBadge = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Medium)
}

internal object HomeSpacing {
    val screenHorizontal = 24.dp
    val addressTop = 44.dp
    val addressHeight = 56.dp
    val addressInnerHorizontal = 24.dp
    val cardCorner = 20.dp
    val cardTop = 24.dp
    val cardBottom = 32.dp
    val cardTextStart = 2.dp
    val offTitleToDescription = 8.dp
    val onTitleToDescription = 2.dp
    val descriptionToButton = 28.dp
    val toggleButtonHeight = 48.dp
    val buttonToSettingGuide = 16.dp
    val mapOverlapUnderCard = 20.dp
    val mapControlsAboveCard = 32.dp
    val currentLocationEnd = 20.dp
    val showOtherStoresHeight = 40.dp
}
