package app.threedollars.network

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SensitiveRequestSkippingInterceptorTest {

    @Test
    fun `TH1734_TC8_state_handoff를_보내는_연결요청과_authorizeUrl을_받는_연동시작요청은_로그를_건너뛴다`() {
        assertTrue(SensitiveRequestSkippingInterceptor.isSnsLinkHandshake("POST", "/boss/v1/boss/store/1/sns-link/THREADS"))
        assertTrue(SensitiveRequestSkippingInterceptor.isSnsLinkHandshake("POST", "/boss/v1/boss/store/1/sns-link/INSTAGRAM/authorization"))
    }

    @Test
    fun `TH1734_TC8_목록조회_해제와_다른_API는_그대로_로그를_남긴다`() {
        assertFalse(SensitiveRequestSkippingInterceptor.isSnsLinkHandshake("GET", "/boss/v1/boss/store/1/sns-links"))
        assertFalse(SensitiveRequestSkippingInterceptor.isSnsLinkHandshake("DELETE", "/boss/v1/boss/store/1/sns-link/123"))
        assertFalse(SensitiveRequestSkippingInterceptor.isSnsLinkHandshake("POST", "/boss/v1/store/1/news-post"))
    }
}
