package app.threedollars.domain.sns

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SnsLinkReturnUrlTest {

    @Test
    fun `TH1734_TC6_개발빌드는_dev스킴_운영빌드는_운영스킴_returnUrl을_쓴다`() {
        assertEquals("dollars-manager-dev://snsLink", SnsLinkReturnUrl.of(isDevBuild = true))
        assertEquals("dollars-manager://snsLink", SnsLinkReturnUrl.of(isDevBuild = false))
    }

    @Test
    fun `TH1734_TC6_자기_빌드_스킴의_snsLink_경로만_연동결과로_받는다`() {
        assertTrue(SnsLinkReturnUrl.matches(scheme = "dollars-manager-dev", target = "snsLink", isDevBuild = true))
        assertTrue(SnsLinkReturnUrl.matches(scheme = "dollars-manager", target = "snsLink", isDevBuild = false))
        assertFalse(SnsLinkReturnUrl.matches(scheme = "dollars-manager", target = "snsLink", isDevBuild = true))
        assertFalse(SnsLinkReturnUrl.matches(scheme = "dollars-manager-dev", target = "snsLink", isDevBuild = false))
        assertFalse(SnsLinkReturnUrl.matches(scheme = "dollars-manager", target = "store", isDevBuild = false))
        assertFalse(SnsLinkReturnUrl.matches(scheme = "https", target = "snsLink", isDevBuild = false))
    }
}
