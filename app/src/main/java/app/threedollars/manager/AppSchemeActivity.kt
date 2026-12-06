package app.threedollars.manager

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.viewModels
import androidx.lifecycle.lifecycleScope
import app.threedollars.manager.deeplink.toManagerDeepLink
import app.threedollars.manager.sign.LoginNavItem
import app.threedollars.manager.sign.viewmodel.LoginViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class AppSchemeActivity : ComponentActivity() {
    private val loginViewModel: LoginViewModel by viewModels()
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
        intent?.data?.toManagerDeepLink()?.let { deepLink ->
            startActivity(
                MainActivity.newIntent(this, deepLink).addFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP,
                ),
            )
        }
        finish()
    }
}
