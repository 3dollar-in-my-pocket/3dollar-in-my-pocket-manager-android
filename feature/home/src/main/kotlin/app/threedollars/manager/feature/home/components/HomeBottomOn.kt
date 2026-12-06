package app.threedollars.manager.feature.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.threedollars.manager.feature.home.R
import app.threedollars.manager.feature.home.getTodayOpenTime
import kotlinx.coroutines.delay

@Composable
fun HomeBottomOn(modifier: Modifier, openDate: String, click: () -> Unit) {
    var openTime by remember { mutableStateOf("") }
    LaunchedEffect(openDate) {
        while (true) {
            openTime = openDate.getTodayOpenTime()
            delay(1000L)
        }
    }
    Column(
        modifier
            .background(colorResource(id = R.color.green500), shape = RoundedCornerShape(topEnd = HomeSpacing.cardCorner, topStart = HomeSpacing.cardCorner))
            .fillMaxWidth()
            .padding(
                start = HomeSpacing.screenHorizontal,
                end = HomeSpacing.screenHorizontal,
                top = HomeSpacing.cardTop,
                bottom = HomeSpacing.cardBottom,
            )
    ) {
        Row(modifier = Modifier.padding(start = HomeSpacing.cardTextStart), verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(id = R.string.home_on_title),
                style = HomeTextStyles.onTitle,
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = openTime,
                style = HomeTextStyles.onTimer,
                modifier = Modifier
                    .background(colorResource(id = R.color.green300), shape = RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp),
            )
        }
        Spacer(modifier = Modifier.height(HomeSpacing.onTitleToDescription))
        Text(
            text = stringResource(id = R.string.home_on_description),
            style = HomeTextStyles.onTitle,
            modifier = Modifier.padding(start = HomeSpacing.cardTextStart)
        )
        Spacer(modifier = Modifier.height(HomeSpacing.descriptionToButton))
        Text(
            text = stringResource(id = R.string.home_on_close),
            style = HomeTextStyles.toggleButton.copy(textAlign = TextAlign.Center, color = colorResource(id = R.color.green500)),
            modifier = Modifier
                .fillMaxWidth()
                .height(HomeSpacing.toggleButtonHeight)
                .clip(RoundedCornerShape(8.dp))
                .background(Color.White)
                .clickable { click() }
                .wrapContentHeight(Alignment.CenterVertically),
        )
    }
}
