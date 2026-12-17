package app.threedollars.domain.sns

import app.threedollars.domain.dto.SnsPlatform
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SnsLinkCallbackTest {

    @Test
    fun `TH1734_TC4_state와_handoff가_있으면_연결할_인가결과로_만든다`() {
        val callback = SnsLinkCallback.from(platformKey = "THREADS", state = "eyJzIjoxfQ.abc123", handoff = "q3Vb8x", result = null)

        val authorized = callback as SnsLinkCallback.Authorized
        assertEquals(SnsPlatform.THREADS, authorized.platform)
        assertEquals("eyJzIjoxfQ.abc123", authorized.state)
        assertEquals("q3Vb8x", authorized.handoff)
    }

    @Test
    fun `TH1734_TC4_인가결과를_문자열로_바꿔도_state와_handoff가_드러나지_않는다`() {
        val callback = SnsLinkCallback.from(platformKey = "INSTAGRAM", state = "secret-state", handoff = "secret-handoff", result = null)

        val text = callback.toString()

        assertFalse(text.contains("secret-state"))
        assertFalse(text.contains("secret-handoff"))
    }

    @Test
    fun `TH1734_TC5_result값마다_실패종류로_나누고_모르는값은_FAILED로_처리한다`() {
        val expected = mapOf(
            "DENIED" to SnsLinkFailure.DENIED,
            "EXPIRED_REQUEST" to SnsLinkFailure.EXPIRED_REQUEST,
            "FAILED" to SnsLinkFailure.FAILED,
            "SOMETHING_NEW" to SnsLinkFailure.FAILED,
            null to SnsLinkFailure.FAILED,
        )

        expected.forEach { (result, failure) ->
            val callback = SnsLinkCallback.from(platformKey = "INSTAGRAM", state = null, handoff = null, result = result)
            assertEquals(SnsLinkCallback.Failed(SnsPlatform.INSTAGRAM, failure), callback)
        }
    }

    @Test
    fun `TH1734_TC5_handoff만_빠져도_연결하지_않고_실패로_처리한다`() {
        val callback = SnsLinkCallback.from(platformKey = "THREADS", state = "state", handoff = "", result = null)

        assertTrue(callback is SnsLinkCallback.Failed)
    }

    @Test
    fun `TH1734_TC5_앱이_모르는_플랫폼이면_결과를_만들지_않는다`() {
        assertNull(SnsLinkCallback.from(platformKey = "TIKTOK", state = "s", handoff = "h", result = null))
        assertNull(SnsLinkCallback.from(platformKey = null, state = "s", handoff = "h", result = null))
    }

    @Test
    fun `TH1734_TC4_받은_결과는_한번만_꺼내지고_두번째는_비어있다`() {
        val channel = SnsLinkCallbackChannel()
        channel.publish(SnsLinkCallback.Failed(SnsPlatform.THREADS, SnsLinkFailure.DENIED), receivedAtMillis = 1_000L)

        val first = channel.take(nowMillis = 2_000L)
        val second = channel.take(nowMillis = 2_000L)

        assertEquals(SnsLinkCallback.Failed(SnsPlatform.THREADS, SnsLinkFailure.DENIED), first)
        assertNull(second)
        assertNull(channel.pending.value)
    }

    @Test
    fun `TH1734_TC4_state유효시간_10분이_지난_결과는_연결하지_않고_버린다`() {
        val channel = SnsLinkCallbackChannel()
        val receivedAt = 1_000L
        channel.publish(SnsLinkCallback.Failed(SnsPlatform.THREADS, SnsLinkFailure.DENIED), receivedAtMillis = receivedAt)

        val taken = channel.take(nowMillis = receivedAt + SnsLinkCallbackChannel.STATE_VALID_MILLIS + 1)

        assertNull(taken)
        assertNull(channel.pending.value)
    }

    @Test
    fun `TH1734_TC4_연결화면이_붙어있는지_화면수로_판단한다`() {
        val channel = SnsLinkCallbackChannel()

        assertFalse(channel.hasAttachedScreen)
        channel.attachScreen()
        assertTrue(channel.hasAttachedScreen)
        channel.detachScreen()
        channel.detachScreen()
        assertFalse(channel.hasAttachedScreen)
    }
}
