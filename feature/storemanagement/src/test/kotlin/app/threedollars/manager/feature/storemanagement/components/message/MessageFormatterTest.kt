package app.threedollars.manager.feature.storemanagement.components.message

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Duration
import java.time.LocalDateTime

class MessageFormatterTest {

    @Test
    fun `TH391_TC4_전송_24시간_이내면_HH_mm으로_표시한다`() {
        val now = LocalDateTime.of(2024, 10, 24, 21, 0, 0)
        val createdAt = "2024-10-23T21:00:01"

        val text = MessageFormatter.formatSentAt(createdAt, now)

        assertEquals("21:00", text)
    }

    @Test
    fun `TH391_TC4_전송_24시간이_지나면_yyyy_MM_dd_요일로_표시한다`() {
        val now = LocalDateTime.of(2024, 10, 24, 21, 0, 0)
        val createdAt = "2024-10-23T21:00:00"

        val text = MessageFormatter.formatSentAt(createdAt, now)

        assertEquals("2024.10.23 수", text)
    }

    @Test
    fun `TH391_TC4_시각을_해석할_수_없으면_빈_문자열을_돌려준다`() {
        val createdAt = "invalid"

        val text = MessageFormatter.formatSentAt(createdAt, LocalDateTime.of(2024, 10, 24, 21, 0, 0))

        assertEquals("", text)
    }

    @Test
    fun `TH391_TC8_남은_시간을_HH_mm_ss로_표시한다`() {
        val remaining = Duration.ofHours(2).plusMinutes(45).plusSeconds(59)

        val text = MessageFormatter.formatRemaining(remaining)

        assertEquals("02:45:59", text)
    }
}
