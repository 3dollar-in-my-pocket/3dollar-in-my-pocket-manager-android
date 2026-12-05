package app.threedollars.manager.sign

import com.kakao.sdk.common.model.AuthError
import com.kakao.sdk.common.model.AuthErrorCause
import com.kakao.sdk.common.model.AuthErrorResponse
import com.kakao.sdk.common.model.ClientError
import com.kakao.sdk.common.model.ClientErrorCause
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.IOException

class KakaoLoginResultTest {

    @Test
    fun `TH1702_TC1_네트워크_오류로_로그인에_실패하면_실패로_분류한다`() {
        val result = KakaoLoginResult.of(accessToken = null, error = IOException("offline"))

        assertEquals(KakaoLoginResult.Failure, result)
    }

    @Test
    fun `TH1702_TC1_취소가_아닌_카카오_클라이언트_오류도_실패로_분류한다`() {
        val result = KakaoLoginResult.of(accessToken = null, error = ClientError(ClientErrorCause.Unknown))

        assertEquals(KakaoLoginResult.Failure, result)
    }

    @Test
    fun `TH1702_TC1_오류도_토큰도_없으면_실패로_분류한다`() {
        val missingTokens = listOf(null, "", " ")

        missingTokens.forEach { accessToken ->
            assertEquals(KakaoLoginResult.Failure, KakaoLoginResult.of(accessToken = accessToken, error = null))
        }
    }

    @Test
    fun `TH1702_TC2_카카오톡_로그인을_취소하면_취소로_분류한다`() {
        val result = KakaoLoginResult.of(accessToken = null, error = ClientError(ClientErrorCause.Cancelled))

        assertEquals(KakaoLoginResult.Cancelled, result)
    }

    @Test
    fun `TH1702_TC2_카카오계정_로그인_화면에서_취소하면_취소로_분류한다`() {
        val accessDenied = AuthError(
            statusCode = 302,
            reason = AuthErrorCause.AccessDenied,
            response = AuthErrorResponse(error = "access_denied", errorDescription = null),
        )

        val result = KakaoLoginResult.of(accessToken = null, error = accessDenied)

        assertEquals(KakaoLoginResult.Cancelled, result)
    }

    @Test
    fun `TH1702_TC1_접근거부가_아닌_인증_오류는_실패로_분류한다`() {
        val serverError = AuthError(
            statusCode = 302,
            reason = AuthErrorCause.ServerError,
            response = AuthErrorResponse(error = "server_error", errorDescription = null),
        )

        val result = KakaoLoginResult.of(accessToken = null, error = serverError)

        assertEquals(KakaoLoginResult.Failure, result)
    }

    @Test
    fun `TH1702_TC3_토큰을_받으면_그_토큰으로_로그인한다`() {
        val result = KakaoLoginResult.of(accessToken = "kakao-token", error = null)

        assertEquals(KakaoLoginResult.Success("kakao-token"), result)
    }
}
