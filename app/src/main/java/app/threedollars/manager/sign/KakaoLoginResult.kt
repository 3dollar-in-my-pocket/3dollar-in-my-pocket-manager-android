package app.threedollars.manager.sign

import com.kakao.sdk.common.model.AuthError
import com.kakao.sdk.common.model.AuthErrorCause
import com.kakao.sdk.common.model.ClientError
import com.kakao.sdk.common.model.ClientErrorCause

sealed interface KakaoLoginResult {
    data class Success(val accessToken: String) : KakaoLoginResult
    data object Cancelled : KakaoLoginResult
    data object Failure : KakaoLoginResult

    companion object {
        fun of(accessToken: String?, error: Throwable?): KakaoLoginResult = when {
            error.isUserCancellation() -> Cancelled
            error != null -> Failure
            accessToken.isNullOrBlank() -> Failure
            else -> Success(accessToken)
        }

        private fun Throwable?.isUserCancellation(): Boolean = when (this) {
            is ClientError -> reason == ClientErrorCause.Cancelled
            is AuthError -> reason == AuthErrorCause.AccessDenied
            else -> false
        }
    }
}
