package app.threedollars.manager.feature.storemanagement.components.sns

import app.threedollars.domain.dto.SnsLinkDto
import app.threedollars.domain.dto.SnsLinkStatus
import app.threedollars.domain.dto.SnsPlatform
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SnsProGuideStateTest {

    private fun instagramLink(status: SnsLinkStatus) =
        SnsLinkDto(snsLinkId = "1", platform = SnsPlatform.INSTAGRAM, status = status, username = "bungeo_lab", connectedAt = "2026-12-13T14:05:00")

    @Test
    fun `TH1734_TC11_미연결_인스타_연결하기는_기기에서_건너뛰지_않았으면_확인_시트를_먼저_띄운다`() {
        assertTrue(SnsLinkState(isLoaded = true).needsInstagramPrecheck(SnsPlatform.INSTAGRAM))
    }

    @Test
    fun `TH1734_TC11_다시_보지_않기나_연결_성공_이력이_있는_기기는_확인_시트를_건너뛴다`() {
        val state = SnsLinkState(isLoaded = true, isInstagramPrecheckSkippedOnDevice = true)

        assertFalse(state.needsInstagramPrecheck(SnsPlatform.INSTAGRAM))
    }

    @Test
    fun `TH1734_TC11_쓰레드와_인스타_다시_연결은_확인_시트_없이_바로_연동한다`() {
        val expiredInstagram = SnsLinkState(isLoaded = true, links = listOf(instagramLink(SnsLinkStatus.EXPIRED)))

        assertFalse(SnsLinkState(isLoaded = true).needsInstagramPrecheck(SnsPlatform.THREADS))
        assertFalse(expiredInstagram.needsInstagramPrecheck(SnsPlatform.INSTAGRAM))
    }

    @Test
    fun `TH1734_TC12_확인_시트에서_아직이에요를_누르면_같은_시트가_바꾸는_방법으로_바뀐다`() {
        val precheck = SnsLinkState().withProGuide(SnsProGuideStep.PRECHECK)

        val guide = precheck.withProGuide(SnsProGuideStep.GUIDE)

        assertEquals(SnsProGuideStep.PRECHECK, precheck.proGuideStep)
        assertEquals(SnsProGuideStep.GUIDE, guide.proGuideStep)
    }

    @Test
    fun `TH1734_TC12_다시_보지_않기를_체크한_채_확인_시트를_떠날_때만_기기에_기억한다`() {
        val checkedPrecheck = SnsLinkState().withProGuide(SnsProGuideStep.PRECHECK).copy(isPrecheckDontShowAgainChecked = true)
        val uncheckedPrecheck = SnsLinkState().withProGuide(SnsProGuideStep.PRECHECK)
        val checkedGuide = checkedPrecheck.withProGuide(SnsProGuideStep.GUIDE)

        assertTrue(checkedPrecheck.shouldRememberPrecheckDismissal)
        assertFalse(uncheckedPrecheck.shouldRememberPrecheckDismissal)
        assertFalse(checkedGuide.shouldRememberPrecheckDismissal)
        assertFalse(checkedGuide.isPrecheckDontShowAgainChecked)
    }

    @Test
    fun `TH1734_TC12_시트를_닫으면_상태와_체크가_초기화된다`() {
        val closed = SnsLinkState()
            .withProGuide(SnsProGuideStep.PRECHECK)
            .copy(isPrecheckDontShowAgainChecked = true)
            .withProGuide(null)

        assertNull(closed.proGuideStep)
        assertFalse(closed.isPrecheckDontShowAgainChecked)
    }
}
