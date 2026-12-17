package app.threedollars.manager.feature.storemanagement.components.sns

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.threedollars.common.ext.toast
import app.threedollars.common.ui.Gray0
import app.threedollars.common.ui.Gray10
import app.threedollars.common.ui.Gray100
import app.threedollars.common.ui.Gray30
import app.threedollars.common.ui.Gray60
import app.threedollars.common.ui.Gray65
import app.threedollars.common.ui.Gray80
import app.threedollars.common.ui.Gray90
import app.threedollars.common.ui.White
import app.threedollars.manager.feature.storemanagement.R

private const val INSTAGRAM_URL = "https://www.instagram.com/"

private object ProfessionalGuideTextStyles {
    val title = TextStyle(fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Gray100)
    val description = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Normal, color = Gray65, lineHeight = 21.sp)
    val stepNumber = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Bold, color = White)
    val step = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Normal, color = Gray90)
    val footnote = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Normal, color = Gray60)
    val button = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.Bold)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SnsProfessionalAccountSheet(
    onDismiss: () -> Unit,
    onRetry: () -> Unit,
) {
    val context = LocalContext.current
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = White,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp)
                    .size(width = 40.dp, height = 4.dp)
                    .background(Gray30, RoundedCornerShape(2.dp)),
            )
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 34.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(text = stringResource(R.string.sns_pro_guide_title), style = ProfessionalGuideTextStyles.title)
                Text(text = stringResource(R.string.sns_pro_guide_description), style = ProfessionalGuideTextStyles.description)
            }
            ProfessionalSwitchSteps()
            Text(text = stringResource(R.string.sns_pro_guide_footnote), style = ProfessionalGuideTextStyles.footnote)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SheetButton(
                    text = stringResource(R.string.sns_pro_guide_open_instagram),
                    containerColor = Gray100,
                    contentColor = White,
                    onClick = { openInstagram(context) },
                )
                SheetButton(
                    text = stringResource(R.string.sns_pro_guide_retry),
                    containerColor = Gray10,
                    contentColor = Gray80,
                    onClick = onRetry,
                )
            }
        }
    }
}

@Composable
private fun ProfessionalSwitchSteps() {
    val steps = listOf(
        R.string.sns_pro_guide_step_1,
        R.string.sns_pro_guide_step_2,
        R.string.sns_pro_guide_step_3,
    )
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Gray0, RoundedCornerShape(12.dp))
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        steps.forEachIndexed { index, step ->
            Row(verticalAlignment = Alignment.Top) {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .background(Gray100, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(text = (index + 1).toString(), style = ProfessionalGuideTextStyles.stepNumber)
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(text = stringResource(step), style = ProfessionalGuideTextStyles.step)
            }
        }
    }
}

@Composable
private fun SheetButton(
    text: String,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(containerColor)
            .clickable(onClick = onClick)
            .padding(vertical = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = text, style = ProfessionalGuideTextStyles.button.copy(color = contentColor))
    }
}

private fun openInstagram(context: Context) {
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(INSTAGRAM_URL)))
    } catch (_: ActivityNotFoundException) {
        context.toast(R.string.sns_notice_browser_unavailable)
    }
}
