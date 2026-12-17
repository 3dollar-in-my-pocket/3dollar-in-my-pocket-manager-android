package app.threedollars.manager.feature.storemanagement.components.sns

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.threedollars.common.ext.toast
import app.threedollars.common.ui.Gray0
import app.threedollars.common.ui.Gray10
import app.threedollars.common.ui.Gray100
import app.threedollars.common.ui.Gray20
import app.threedollars.common.ui.Gray30
import app.threedollars.common.ui.Gray50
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
    val accountTypeLabel = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Gray100)
    val accountTypeValue = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Normal, color = Gray65)
    val unsupportedLabel = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Gray50)
    val unsupportedValue = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Normal, color = Gray50)
    val hint = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Normal, color = Gray60, lineHeight = 17.sp)
    val dontShowAgain = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Normal, color = Gray80)
    val button = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.Bold)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SnsProfessionalAccountSheet(
    step: SnsProGuideStep,
    isDontShowAgainChecked: Boolean,
    onDontShowAgainChange: (Boolean) -> Unit,
    onConfirmProfessional: () -> Unit,
    onShowSwitchGuide: () -> Unit,
    onRetry: () -> Unit,
    onDismiss: () -> Unit,
) {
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
            when (step) {
                SnsProGuideStep.PRECHECK -> PrecheckContent(
                    isDontShowAgainChecked = isDontShowAgainChecked,
                    onDontShowAgainChange = onDontShowAgainChange,
                    onConfirmProfessional = onConfirmProfessional,
                    onShowSwitchGuide = onShowSwitchGuide,
                )

                SnsProGuideStep.GUIDE -> SwitchGuideContent(
                    title = stringResource(R.string.sns_pro_guide_title),
                    description = stringResource(R.string.sns_pro_guide_description),
                    onRetry = onRetry,
                )

                SnsProGuideStep.FAILED -> SwitchGuideContent(
                    title = stringResource(R.string.sns_pro_failed_title),
                    description = stringResource(R.string.sns_pro_failed_description),
                    onRetry = onRetry,
                )
            }
        }
    }
}

@Composable
private fun SheetTitle(title: String, description: String) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(text = title, style = ProfessionalGuideTextStyles.title)
        Text(text = description, style = ProfessionalGuideTextStyles.description)
    }
}

@Composable
private fun ColumnScope.PrecheckContent(
    isDontShowAgainChecked: Boolean,
    onDontShowAgainChange: (Boolean) -> Unit,
    onConfirmProfessional: () -> Unit,
    onShowSwitchGuide: () -> Unit,
) {
    SheetTitle(
        title = stringResource(R.string.sns_pro_precheck_title),
        description = stringResource(R.string.sns_pro_precheck_description),
    )
    AccountTypeCheck()
    DontShowAgainCheck(
        modifier = Modifier.align(Alignment.CenterHorizontally),
        checked = isDontShowAgainChecked,
        onCheckedChange = onDontShowAgainChange,
    )
    SheetButtons(
        primaryText = stringResource(R.string.sns_pro_precheck_confirm),
        onPrimaryClick = onConfirmProfessional,
        secondaryText = stringResource(R.string.sns_pro_precheck_show_guide),
        onSecondaryClick = onShowSwitchGuide,
    )
}

@Composable
private fun ColumnScope.SwitchGuideContent(
    title: String,
    description: String,
    onRetry: () -> Unit,
) {
    val context = LocalContext.current
    SheetTitle(title = title, description = description)
    ProfessionalSwitchSteps()
    Text(text = stringResource(R.string.sns_pro_guide_footnote), style = ProfessionalGuideTextStyles.footnote)
    SheetButtons(
        primaryText = stringResource(R.string.sns_pro_guide_open_instagram),
        onPrimaryClick = { openInstagram(context) },
        secondaryText = stringResource(R.string.sns_pro_guide_retry),
        onSecondaryClick = onRetry,
    )
}

@Composable
private fun AccountTypeCheck() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Gray0, RoundedCornerShape(12.dp))
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        AccountTypeLine(
            iconRes = R.drawable.ic_sns_check_circle,
            label = stringResource(R.string.sns_pro_precheck_ok),
            accounts = stringResource(R.string.sns_pro_precheck_ok_accounts),
            labelStyle = ProfessionalGuideTextStyles.accountTypeLabel,
            accountsStyle = ProfessionalGuideTextStyles.accountTypeValue,
        )
        AccountTypeLine(
            iconRes = R.drawable.ic_sns_x_circle,
            label = stringResource(R.string.sns_pro_precheck_no),
            accounts = stringResource(R.string.sns_pro_precheck_no_accounts),
            labelStyle = ProfessionalGuideTextStyles.unsupportedLabel,
            accountsStyle = ProfessionalGuideTextStyles.unsupportedValue,
        )
        HorizontalDivider(color = Gray20)
        Text(text = stringResource(R.string.sns_pro_precheck_hint), style = ProfessionalGuideTextStyles.hint)
    }
}

@Composable
private fun AccountTypeLine(
    @DrawableRes iconRes: Int,
    label: String,
    accounts: String,
    labelStyle: TextStyle,
    accountsStyle: TextStyle,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Image(modifier = Modifier.size(18.dp), painter = painterResource(iconRes), contentDescription = null)
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = label, style = labelStyle)
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = accounts, style = accountsStyle)
    }
}

@Composable
private fun DontShowAgainCheck(
    modifier: Modifier,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(4.dp))
            .toggleable(value = checked, role = Role.Checkbox, onValueChange = onCheckedChange)
            .padding(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            modifier = Modifier.size(20.dp),
            painter = painterResource(if (checked) R.drawable.ic_sns_checkbox_on else R.drawable.ic_sns_checkbox_off),
            contentDescription = null,
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(text = stringResource(R.string.sns_pro_precheck_dont_show_again), style = ProfessionalGuideTextStyles.dontShowAgain)
    }
}

@Composable
private fun SheetButtons(
    primaryText: String,
    onPrimaryClick: () -> Unit,
    secondaryText: String,
    onSecondaryClick: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SheetButton(
            text = primaryText,
            containerColor = Gray100,
            contentColor = White,
            onClick = onPrimaryClick,
        )
        SheetButton(
            text = secondaryText,
            containerColor = Gray10,
            contentColor = Gray80,
            onClick = onSecondaryClick,
        )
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
