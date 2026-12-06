package app.threedollars.manager.sign.viewmodel

import androidx.lifecycle.viewModelScope
import app.threedollars.common.BaseViewModel
import app.threedollars.common.EventFlow
import app.threedollars.common.MutableEventFlow
import app.threedollars.domain.usecase.AuthUseCase
import app.threedollars.domain.usecase.BossAccountUseCase
import app.threedollars.domain.usecase.BossDeviceUseCase
import app.threedollars.manager.sign.LoginNavItem
import com.google.firebase.messaging.FirebaseMessaging
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull
import javax.inject.Inject

@HiltViewModel
class WaitingViewModel @Inject constructor(
    private val authUseCase: AuthUseCase,
    private val bossAccountUseCase: BossAccountUseCase,
    private val bossDeviceUseCase: BossDeviceUseCase,
) : BaseViewModel() {

    private val _loginNavItem = MutableEventFlow<LoginNavItem>()
    val loginNavItem: EventFlow<LoginNavItem> get() = _loginNavItem

    private val _registrationResult = MutableStateFlow<RegistrationStatus?>(null)
    val registrationResult: StateFlow<RegistrationStatus?> = _registrationResult.asStateFlow()

    private var isCheckingRegistration = false

    fun checkRegistrationStatus() {
        if (isCheckingRegistration || _registrationResult.value != null) return
        isCheckingRegistration = true
        viewModelScope.launch(exceptionHandler) {
            try {
                val code = bossAccountUseCase.getBossAccount().firstOrNull()?.code
                when (RegistrationStatus.fromAccountResponseCode(code)) {
                    RegistrationStatus.APPROVED -> {
                        registerDeviceToken()
                        _registrationResult.value = RegistrationStatus.APPROVED
                    }

                    RegistrationStatus.REJECTED -> _registrationResult.value = RegistrationStatus.REJECTED
                    RegistrationStatus.WAITING, RegistrationStatus.UNKNOWN -> Unit
                }
            } finally {
                isCheckingRegistration = false
            }
        }
    }

    fun onApprovalConfirmed() {
        viewModelScope.launch(exceptionHandler) {
            _loginNavItem.emit(LoginNavItem.Home)
        }
    }

    fun onRejectionConfirmed() {
        viewModelScope.launch(exceptionHandler) {
            clearTokens()
            _loginNavItem.emit(LoginNavItem.Login)
        }
    }

    private suspend fun registerDeviceToken() {
        val firebaseToken = fetchFirebaseTokenOrNull() ?: return
        bossDeviceUseCase.putBossDeviceToken(PUSH_PLATFORM_TYPE, firebaseToken).firstOrNull()
    }

    private suspend fun clearTokens() {
        authUseCase.saveAccessToken("").collect()
        authUseCase.saveSocialAccessToken("").collect()
    }

    fun logout() {
        viewModelScope.launch(exceptionHandler) {
            authUseCase.logout(fetchFirebaseTokenOrNull()).collect {
                val accessTokenDeferred = async { authUseCase.saveAccessToken("") }
                val socialAccessTokenDeferred = async { authUseCase.saveSocialAccessToken("") }
                awaitAll(accessTokenDeferred, socialAccessTokenDeferred).forEach { flow ->
                    flow.collect()
                }
                _loginNavItem.emit(LoginNavItem.Login)
            }
        }
    }

    private suspend fun fetchFirebaseTokenOrNull(): String? = try {
        withTimeoutOrNull(FIREBASE_TOKEN_TIMEOUT_MILLIS) { FirebaseMessaging.getInstance().token.await() }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        null
    }

    private companion object {
        const val FIREBASE_TOKEN_TIMEOUT_MILLIS = 3_000L
        const val PUSH_PLATFORM_TYPE = "FCM"
    }
}
