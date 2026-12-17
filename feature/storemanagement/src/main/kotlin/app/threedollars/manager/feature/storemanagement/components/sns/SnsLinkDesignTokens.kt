package app.threedollars.manager.feature.storemanagement.components.sns

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.threedollars.common.ui.AlertPink100
import app.threedollars.common.ui.AlertPink300
import app.threedollars.common.ui.AlertPink400
import app.threedollars.common.ui.AlertPink500
import app.threedollars.common.ui.Black
import app.threedollars.common.ui.Gray100
import app.threedollars.common.ui.Gray20
import app.threedollars.common.ui.Gray30
import app.threedollars.common.ui.Gray60
import app.threedollars.common.ui.Gray65
import app.threedollars.common.ui.Gray80
import app.threedollars.common.ui.Green
import app.threedollars.common.ui.InstagramMagenta
import app.threedollars.common.ui.InstagramOrange
import app.threedollars.common.ui.InstagramPurple
import app.threedollars.common.ui.InstagramYellow
import app.threedollars.common.ui.White

internal object SnsLinkColors {
    val title = Gray100
    val subtitle = Gray60
    val rowBorder = Gray20
    val expiredBorder = AlertPink300
    val expiredText = AlertPink500
    val expiredBackground = AlertPink100
    val reconnectButton = AlertPink400
    val connectButton = Gray100
    val outlineButtonBorder = Gray30
    val outlineButtonText = Gray65
    val connectedDot = Green
    val toggleText = Gray80
    val badgeBackground = AlertPink100
    val badgeText = AlertPink500
    val onFilledButton = White
    val threadsIconBackground = Black
    val instagramGradient = listOf(
        InstagramYellow,
        InstagramOrange,
        InstagramMagenta,
        InstagramPurple,
    )
}

internal object SnsLinkTextStyles {
    val sectionTitle = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Bold, color = SnsLinkColors.title)
    val sectionDescription = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Normal, color = SnsLinkColors.subtitle)
    val rowTitle = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.Bold, color = SnsLinkColors.title)
    val rowSubtitle = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Normal, color = SnsLinkColors.subtitle)
    val rowExpired = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Medium, color = SnsLinkColors.expiredText)
    val expiredGuide = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Normal, color = SnsLinkColors.expiredText)
    val banner = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Medium, color = SnsLinkColors.expiredText)
    val filledButton = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Bold, color = SnsLinkColors.onFilledButton)
    val outlineButton = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Medium, color = SnsLinkColors.outlineButtonText)
    val toggle = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Medium, color = SnsLinkColors.toggleText)
    val badge = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SnsLinkColors.badgeText)
    val addressGuide = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Normal, color = SnsLinkColors.subtitle)
}

internal object SnsLinkSpacing {
    val screenHorizontal = 24.dp
    val sectionTop = 32.dp
    val rowGap = 12.dp
    val rowCorner = 12.dp
    val rowHorizontalPadding = 16.dp
    val rowVerticalPadding = 14.dp
    val iconSize = 40.dp
    val iconGlyphSize = 22.dp
    val buttonCorner = 8.dp
    val bannerCorner = 12.dp
    val connectedDotSize = 6.dp
    val badgeCorner = 4.dp
    val infoIconSize = 14.dp
}
