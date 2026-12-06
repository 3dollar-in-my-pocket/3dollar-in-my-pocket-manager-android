package app.threedollars.manager

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import app.threedollars.common.MaintenanceStateManager
import app.threedollars.common.ext.toast
import app.threedollars.common.ui.MaintenanceDialog
import app.threedollars.manager.sign.KakaoLoginResult
import app.threedollars.manager.sign.LoginNavItem
import app.threedollars.manager.util.findActivity
import kotlin.system.exitProcess
import app.threedollars.manager.sign.ui.LoginScreen
import app.threedollars.manager.sign.ui.SignScreen
import app.threedollars.manager.sign.ui.SplashScreen
import app.threedollars.manager.sign.ui.WaitingScreen
import app.threedollars.manager.sign.viewmodel.LoginViewModel
import com.kakao.sdk.user.UserApiClient
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class LoginActivity : ComponentActivity() {

    private val loginViewModel: LoginViewModel by viewModels()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            LoginNavigationGraph(loginViewModel) {
                loginKakao()
            }
        }
    }

    private fun loginKakao() {
        if (!isNetworkConnected()) {
            toast(R.string.kakao_login_failed)
            return
        }
        if (UserApiClient.instance.isKakaoTalkLoginAvailable(this)) {
            UserApiClient.instance.loginWithKakaoTalk(this) { token, error ->
                when (val result = KakaoLoginResult.of(token?.accessToken, error)) {
                    is KakaoLoginResult.Success -> loginViewModel.login(result.accessToken)
                    KakaoLoginResult.Cancelled -> Unit
                    KakaoLoginResult.Failure -> {
                        Log.e(KAKAO_LOG_TAG, "카카오톡으로 로그인 실패", error)
                        loginWithKakaoAccount()
                    }
                }
            }
        } else {
            loginWithKakaoAccount()
        }
    }

    private fun loginWithKakaoAccount() {
        UserApiClient.instance.loginWithKakaoAccount(this) { token, error ->
            when (val result = KakaoLoginResult.of(token?.accessToken, error)) {
                is KakaoLoginResult.Success -> loginViewModel.login(result.accessToken)
                KakaoLoginResult.Cancelled -> Unit
                KakaoLoginResult.Failure -> {
                    Log.e(KAKAO_LOG_TAG, "카카오계정으로 로그인 실패", error)
                    toast(R.string.kakao_login_failed)
                }
            }
        }
    }

    private fun isNetworkConnected(): Boolean {
        val connectivityManager = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val capabilities = connectivityManager.getNetworkCapabilities(connectivityManager.activeNetwork)
        return capabilities?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true
    }
}

private const val KAKAO_LOG_TAG = "kakao"

@Composable
fun LoginNavigationGraph(viewModel: LoginViewModel, loginKakao: () -> Unit) {
    val navController = rememberNavController()
    val showMaintenanceDialog by MaintenanceStateManager.showMaintenanceDialog.collectAsState()
    val context = LocalContext.current

    NavHost(
        navController, startDestination = LoginNavItem.Splash.screenRoute, modifier = Modifier.fillMaxSize()
    ) {
        composable(LoginNavItem.Splash.screenRoute) {
            SplashScreen(navController)
        }

        composable(LoginNavItem.Login.screenRoute) {
            LoginScreen(navController, loginKakao, viewModel)
        }
        composable(LoginNavItem.Sign.screenRoute) {
            SignScreen(navController)
        }
        composable(LoginNavItem.Waiting.screenRoute) {
            WaitingScreen(navController)
        }
    }

    if (showMaintenanceDialog) {
        MaintenanceDialog(
            onDismiss = {
                MaintenanceStateManager.reset()
                context.findActivity().finish()
                exitProcess(0)
            }
        )
    }
}
