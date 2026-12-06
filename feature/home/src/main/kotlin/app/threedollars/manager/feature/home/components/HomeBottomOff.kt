package app.threedollars.manager.feature.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.threedollars.common.ui.Green
import app.threedollars.manager.feature.home.R

@Composable
internal fun HomeBottomOff(
    modifier: Modifier,
    showSettingGuide: Boolean,
    onStartClick: () -> Unit,
    onSettingGuideClick: () -> Unit,
) {
    Column(
        modifier
            .background(Color.White, shape = RoundedCornerShape(topEnd = HomeSpacing.cardCorner, topStart = HomeSpacing.cardCorner))
            .fillMaxWidth()
            .padding(
                start = HomeSpacing.screenHorizontal,
                end = HomeSpacing.screenHorizontal,
                top = HomeSpacing.cardTop,
                bottom = HomeSpacing.cardBottom,
            )
    ) {
        Text(
            text = stringResource(id = R.string.home_off_title),
            style = HomeTextStyles.offTitle,
            modifier = Modifier.padding(start = HomeSpacing.cardTextStart)
        )
        Spacer(modifier = Modifier.height(HomeSpacing.offTitleToDescription))
        Text(
            text = stringResource(id = R.string.home_off_description),
            style = HomeTextStyles.offDescription,
            modifier = Modifier.padding(start = HomeSpacing.cardTextStart)
        )
        Spacer(modifier = Modifier.height(HomeSpacing.descriptionToButton))
        Text(
            text = stringResource(id = R.string.home_off_start),
            style = HomeTextStyles.toggleButton.copy(textAlign = TextAlign.Center, color = Color.White),
            modifier = Modifier
                .fillMaxWidth()
                .height(HomeSpacing.toggleButtonHeight)
                .clip(RoundedCornerShape(8.dp))
                .background(colorResource(id = R.color.green500))
                .clickable(onClick = onStartClick)
                .wrapContentHeight(Alignment.CenterVertically),
        )
        if (showSettingGuide) {
            Spacer(modifier = Modifier.height(HomeSpacing.buttonToSettingGuide))
            AutoOpenCloseSettingGuide(onClick = onSettingGuideClick)
        }
    }
}

@Composable
private fun AutoOpenCloseSettingGuide(onClick: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(id = R.string.home_auto_setting_guide_question),
            style = HomeTextStyles.settingGuideQuestion,
        )
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(4.dp))
                .clickable(onClick = onClick)
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = stringResource(id = R.string.home_auto_setting_guide_action),
                style = HomeTextStyles.settingGuideAction,
            )
            Icon(
                painter = painterResource(id = R.drawable.ic_home_chevron_right),
                contentDescription = null,
                tint = Green,
                modifier = Modifier.size(12.dp),
            )
        }
    }
}
