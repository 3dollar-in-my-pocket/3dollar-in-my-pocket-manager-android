package app.threedollars.manager.sign.viewmodel

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AutoLoginPolicyTest {

    @Test
    fun `TH1513_TC1_카카오_토큰을_새로_받으면_그_토큰으로_자동로그인한다`() {
        val refreshResult = KakaoTokenResult.Success("fresh-token")

        val decision = AutoLoginPolicy.decide(refreshResult)

        assertEquals(AutoLoginDecision.Login("fresh-token"), decision)
    }

    @Test
    fun `TH1513_TC2_리프레시_토큰까지_만료되면_로그인_화면으로_보낸다`() {
        val refreshResult = KakaoTokenResult.Expired

        val decision = AutoLoginPolicy.decide(refreshResult)

        assertEquals(AutoLoginDecision.GoToLogin, decision)
    }

    @Test
    fun `TH1513_TC3_네트워크_오류로_갱신에_실패하면_로그아웃하지_않고_재시도_오류를_띄운다`() {
        val refreshResult = KakaoTokenResult.Failure

        val decision = AutoLoginPolicy.decide(refreshResult)

        assertEquals(AutoLoginDecision.Error, decision)
    }

    @Test
    fun `TH1513_TC4_로그아웃해서_저장된_토큰이_없으면_자동로그인하지_않는다`() {
        val loggedOut = listOf(null, "", " ")

        val results = loggedOut.map { AutoLoginPolicy.isLoggedIn(it) }

        results.forEach { assertFalse(it) }
        assertTrue(AutoLoginPolicy.isLoggedIn("stored-token"))
    }

    @Test
    fun `TH1513_TC3_SDK가_빈_토큰을_주면_실패로_취급한다`() {
        val accessTokens = listOf(null, "", " ")

        val results = accessTokens.map { KakaoTokenResult.of(it) }

        results.forEach { assertEquals(KakaoTokenResult.Failure, it) }
    }
}
