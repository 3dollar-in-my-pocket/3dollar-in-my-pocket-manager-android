package app.threedollars.manager.feature.storemanagement.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.threedollars.common.ui.Gray40
import app.threedollars.common.ui.Gray50
import app.threedollars.common.ui.Gray70
import app.threedollars.common.ui.Gray95
import app.threedollars.common.ui.Green
import app.threedollars.common.ui.White

internal object StoreInfoTextStyles {
    val sectionTitle = TextStyle(fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = Gray95)
    val sectionAction = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Green)
    val body = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Normal, color = Gray95)
    val placeholder = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Normal, color = Gray40)
    val menuName = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Gray95)
    val menuPrice = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Medium, color = Gray95)
    val weekDay = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Medium)
    val openingHours = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Bold)
    val appearanceLocation = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Normal, color = Gray70)
    val contactLabel = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Black)
    val contactValue = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Normal, color = Gray50)
    val primaryButton = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Bold, color = White)
    val secondaryButton = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Green)
}

internal object StoreInfoSpacing {
    val screenHorizontal = 24.dp
    val sectionTop = 37.dp
    val sectionTitleBottom = 12.dp
    val cardCorner = 12.dp
    val cardPadding = 16.dp
    val cardGap = 12.dp
    val menuTextGap = 4.dp
    val overviewTop = 44.dp
    val overviewButtonHeight = 48.dp
    val overviewButtonGap = 8.dp
    val categoryToContact = 16.dp
}
