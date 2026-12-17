package app.threedollars.manager.feature.storemanagement.components.sns

import app.threedollars.domain.dto.SnsLinkDto
import app.threedollars.domain.dto.SnsLinkStatus
import app.threedollars.domain.dto.SnsPlatform
import app.threedollars.domain.sns.SnsLinkCallback
import app.threedollars.domain.sns.SnsLinkFailure
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SnsLinkStateTest {

    private fun link(id: String, platform: SnsPlatform, status: SnsLinkStatus = SnsLinkStatus.CONNECTED) =
        SnsLinkDto(snsLinkId = id, platform = platform, status = status, username = "user$id", connectedAt = "2026-12-13T14:05:00")

    @Test
    fun `TH1734_TC2_연결이_없으면_쓰레드_인스타그램_순서로_빈_그룹을_보여준다`() {
        val groups = SnsLinkState(isLoaded = true).platformGroups

        assertEquals(listOf(SnsPlatform.THREADS, SnsPlatform.INSTAGRAM), groups.map { it.platform })
        assertTrue(groups.all { it.links.isEmpty() })
    }

    @Test
    fun `TH1734_TC2_같은_플랫폼의_여러_계정은_서버순서대로_한_그룹에_모인다`() {
        val state = SnsLinkState(
            links = listOf(link("1", SnsPlatform.THREADS), link("2", SnsPlatform.INSTAGRAM), link("3", SnsPlatform.THREADS)),
        )

        val threads = state.platformGroups.first { it.platform == SnsPlatform.THREADS }

        assertEquals(listOf("1", "3"), threads.links.map { it.snsLinkId })
    }

    @Test
    fun `TH1734_TC3_만료된_연결이_있는_플랫폼만_배너_대상으로_한번씩_모은다`() {
        val state = SnsLinkState(
            links = listOf(
                link("1", SnsPlatform.THREADS),
                link("2", SnsPlatform.INSTAGRAM, SnsLinkStatus.EXPIRED),
                link("3", SnsPlatform.INSTAGRAM, SnsLinkStatus.EXPIRED),
            ),
        )

        assertEquals(listOf(SnsPlatform.INSTAGRAM), state.expiredPlatforms)
    }

    @Test
    fun `TH1734_TC4_다시_연결한_계정은_같은_snsLinkId_항목을_갱신하고_새_계정은_뒤에_붙인다`() {
        val state = SnsLinkState(links = listOf(link("1", SnsPlatform.THREADS, SnsLinkStatus.EXPIRED), link("2", SnsPlatform.INSTAGRAM)))

        val reconnected = state.withLink(link("1", SnsPlatform.THREADS, SnsLinkStatus.CONNECTED))
        val added = reconnected.withLink(link("9", SnsPlatform.THREADS))

        assertEquals(listOf("1", "2"), reconnected.links.map { it.snsLinkId })
        assertEquals(SnsLinkStatus.CONNECTED, reconnected.links.first().status)
        assertEquals(listOf("1", "2", "9"), added.links.map { it.snsLinkId })
    }

    @Test
    fun `TH1734_TC7_해제한_연결만_목록에서_빠진다`() {
        val state = SnsLinkState(links = listOf(link("1", SnsPlatform.THREADS), link("2", SnsPlatform.THREADS)))

        val result = state.withoutLink("1")

        assertEquals(listOf("2"), result.links.map { it.snsLinkId })
    }

    @Test
    fun `TH1734_TC5_인스타그램_FAILED_결과일때만_프로페셔널계정_안내시트를_띄운다`() {
        assertTrue(SnsLinkCallback.Failed(SnsPlatform.INSTAGRAM, SnsLinkFailure.FAILED).needsProfessionalAccountGuide)
        assertFalse(SnsLinkCallback.Failed(SnsPlatform.INSTAGRAM, SnsLinkFailure.DENIED).needsProfessionalAccountGuide)
        assertFalse(SnsLinkCallback.Failed(SnsPlatform.INSTAGRAM, SnsLinkFailure.EXPIRED_REQUEST).needsProfessionalAccountGuide)
        assertFalse(SnsLinkCallback.Failed(SnsPlatform.THREADS, SnsLinkFailure.FAILED).needsProfessionalAccountGuide)
    }
}
