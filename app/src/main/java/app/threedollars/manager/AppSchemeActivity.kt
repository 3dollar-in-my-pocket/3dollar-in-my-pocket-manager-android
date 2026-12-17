package app.threedollars.manager

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.viewModels
import androidx.lifecycle.lifecycleScope
import app.threedollars.common.StoreManagementTab
import app.threedollars.domain.sns.SnsLinkCallbackChannel
import app.threedollars.manager.deeplink.ManagerDeepLink
import app.threedollars.manager.deeplink.isSnsLinkReturn
import app.threedollars.manager.deeplink.toManagerDeepLink
import app.threedollars.manager.deeplink.toSnsLinkCallback
import app.threedollars.manager.sign.LoginNavItem
import app.threedollars.manager.sign.viewmodel.LoginViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class AppSchemeActivity : ComponentActivity() {
    private val loginViewModel: LoginViewModel by viewModels()

    @Inject
    lateinit var snsLinkCallbackChannel: SnsLinkCallbackChannel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        loginViewModel.checkMyInfo()
        lifecycleScope.launch {
            loginViewModel.loginNavItem.collect {
                when (it) {
                    LoginNavItem.Home -> handleAppSchemeIntent(intent)
                    else -> startActivity(Intent(this@AppSchemeActivity, LoginActivity::class.java))
                }
            }
        }
    }

    private fun handleAppSchemeIntent(intent: Intent?) {
        val uri = intent?.data
        val mainIntent = when {
            uri == null -> null
            uri.isSnsLinkReturn(isDevBuild = BuildConfig.DEBUG) -> snsLinkReturnIntent(uri, intent)
            else -> uri.toManagerDeepLink()?.let { deepLink -> MainActivity.newIntent(this, deepLink) }
        }
        mainIntent?.let {
            startActivity(
                it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP),
            )
        }
        finish()
    }

    private fun snsLinkReturnIntent(uri: Uri, intent: Intent): Intent {
        val isReplayedFromRecents = intent.flags and Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY != 0
        if (!isReplayedFromRecents) {
            uri.toSnsLinkCallback()?.let { snsLinkCallbackChannel.publish(it) }
        }
        val deepLink = if (snsLinkCallbackChannel.hasAttachedScreen) null else ManagerDeepLink.StoreManagement(StoreManagementTab.PROFILE_EDIT)
        return MainActivity.newIntent(this, deepLink)
    }
}
