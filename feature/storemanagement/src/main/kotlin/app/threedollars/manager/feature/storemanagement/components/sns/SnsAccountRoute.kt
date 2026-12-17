package app.threedollars.manager.feature.storemanagement.components.sns

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.threedollars.common.BaseDialog
import app.threedollars.common.ext.toast
import app.threedollars.manager.feature.storemanagement.R

@Composable
internal fun SnsAccountRoute(
    storeId: String,
    addressInput: @Composable () -> Unit,
    viewModel: SnsLinkViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val state by viewModel.stateFlow.collectAsStateWithLifecycle()

    LaunchedEffect(storeId) { viewModel.onEntered(storeId) }

    DisposableEffect(viewModel) {
        viewModel.onScreenAttached()
        onDispose { viewModel.onScreenDetached() }
    }

    LifecycleResumeEffect(viewModel) {
        viewModel.onScreenResumed()
        onPauseOrDispose { }
    }

    LaunchedEffect(viewModel) {
        viewModel.effectFlow.collect { effect ->
            when (effect) {
                is SnsLinkEffect.OpenAuthorization -> {
                    if (!openSnsAuthorization(context, effect.authorizeUrl)) {
                        viewModel.onAuthorizationOpenFailed()
                        context.toast(R.string.sns_notice_browser_unavailable)
                    }
                }

                is SnsLinkEffect.ShowNotice -> {
                    val platformLabel = context.getString(effect.platform.labelRes)
                    context.toast(effect.notice.message(context, platformLabel))
                }

                is SnsLinkEffect.ShowServerMessage -> {
                    context.toast(effect.message?.takeIf { it.isNotBlank() } ?: context.getString(R.string.sns_notice_failed))
                }
            }
        }
    }

    SnsAccountSection(
        state = state,
        onConnect = viewModel::requestConnect,
        onShowProfessionalGuide = viewModel::showProfessionalSwitchGuide,
        onDisconnect = viewModel::requestDisconnect,
        addressInput = addressInput,
    )

    state.disconnectTarget?.let { target ->
        val platformLabel = stringResource(target.platform.labelRes)
        BaseDialog(
            title = stringResource(R.string.sns_disconnect_dialog_title, platformLabel),
            message = stringResource(R.string.sns_disconnect_dialog_message, platformLabel),
            confirmText = stringResource(R.string.sns_disconnect),
            dismissText = stringResource(R.string.sns_cancel),
            onConfirm = viewModel::confirmDisconnect,
            onDismiss = viewModel::cancelDisconnect,
        )
    }

    state.proGuideStep?.let { step ->
        SnsProfessionalAccountSheet(
            step = step,
            isDontShowAgainChecked = state.isPrecheckDontShowAgainChecked,
            onDontShowAgainChange = viewModel::setPrecheckDontShowAgain,
            onConfirmProfessional = viewModel::confirmProfessionalAccount,
            onShowSwitchGuide = viewModel::showProfessionalSwitchGuide,
            onRetry = viewModel::retryAfterProfessionalSwitch,
            onDismiss = viewModel::dismissProfessionalAccountGuide,
        )
    }
}

private fun SnsLinkNotice.message(context: Context, platformLabel: String): String = when (this) {
    SnsLinkNotice.CONNECTED -> context.getString(R.string.sns_notice_connected, platformLabel)
    SnsLinkNotice.DISCONNECTED -> context.getString(R.string.sns_notice_disconnected, platformLabel)
    SnsLinkNotice.CANCELED -> context.getString(R.string.sns_notice_canceled)
    SnsLinkNotice.EXPIRED_REQUEST -> context.getString(R.string.sns_notice_expired_request)
    SnsLinkNotice.FAILED -> context.getString(R.string.sns_notice_failed)
}
