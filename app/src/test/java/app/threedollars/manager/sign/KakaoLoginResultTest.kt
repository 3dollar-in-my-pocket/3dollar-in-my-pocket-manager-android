package app.threedollars.manager.sign

import com.kakao.sdk.common.model.ClientError
import com.kakao.sdk.common.model.ClientErrorCause
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.IOException

class KakaoLoginResultTest {

    @Test
    fun `TH1702_TC1_네트워크_오류로_로그인에_실패하면_실패로_분류해_안내한다`() {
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
    fun `TH1702_TC2_사용자가_로그인을_취소하면_취소로_분류해_안내하지_않는다`() {
        val result = KakaoLoginResult.of(accessToken = null, error = ClientError(ClientErrorCause.Cancelled))

        assertEquals(KakaoLoginResult.Cancelled, result)
    }

    @Test
    fun `TH1702_TC3_토큰을_받으면_그_토큰으로_로그인한다`() {
        val result = KakaoLoginResult.of(accessToken = "kakao-token", error = null)

        assertEquals(KakaoLoginResult.Success("kakao-token"), result)
    }
}
