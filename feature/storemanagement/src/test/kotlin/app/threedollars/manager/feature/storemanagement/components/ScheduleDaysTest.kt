package app.threedollars.manager.feature.storemanagement.components

import app.threedollars.manager.feature.storemanagement.defaultScheduleDays
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalTime

class ScheduleDaysTest {

    private fun List<ScheduleDay>.day(dayOfTheWeek: String) = first { it.dayOfTheWeek == dayOfTheWeek }

    private fun List<ScheduleDay>.withHours(
        dayOfTheWeek: String,
        start: String,
        end: String,
        location: String = "",
    ) = toggleDay(dayOfTheWeek)
        .updateDay(dayOfTheWeek) { it.copy(startTime = start, endTime = end, locationDescription = location) }

    @Test
    fun `TH1679_TC1_저장된_시간이_없으면_선택기는_현재_시각의_정시로_열린다`() {
        val now = LocalTime.of(14, 37, 12)

        val initial = timePickerInitialTime(savedTime = "", now = now)

        assertEquals(LocalTime.of(14, 0), initial)
    }

    @Test
    fun `TH1679_TC2_저장된_시간이_있으면_선택기는_그_시간으로_열린다`() {
        val initial = timePickerInitialTime(savedTime = "09:30", now = LocalTime.of(14, 37))

        assertEquals(LocalTime.of(9, 30), initial)
    }

    @Test
    fun `TH1679_TC3_처음_켠_요일은_시간이_비어_있다`() {
        val days = defaultScheduleDays.toggleDay("WEDNESDAY")

        val wednesday = days.day("WEDNESDAY")
        assertTrue(wednesday.isSelected)
        assertEquals("", wednesday.startTime)
        assertEquals("", wednesday.endTime)
    }

    @Test
    fun `TH1679_TC4_새_요일을_켜면_가장_가까운_앞_요일의_시간을_복사하고_출몰지역은_복사하지_않는다`() {
        val days = defaultScheduleDays
            .withHours("MONDAY", "09:00", "18:00", "역 앞")
            .withHours("WEDNESDAY", "11:00", "20:00", "시장")

        val result = days.toggleDay("THURSDAY").day("THURSDAY")

        assertEquals("11:00", result.startTime)
        assertEquals("20:00", result.endTime)
        assertEquals("", result.locationDescription)
    }

    @Test
    fun `TH1679_TC5_앞_요일이_없으면_가장_가까운_뒤_요일의_시간을_복사한다`() {
        val days = defaultScheduleDays
            .withHours("FRIDAY", "10:00", "19:00")
            .withHours("SUNDAY", "12:00", "17:00")

        val result = days.toggleDay("TUESDAY").day("TUESDAY")

        assertEquals("10:00", result.startTime)
        assertEquals("19:00", result.endTime)
    }

    @Test
    fun `TH1679_TC5_시간이_비어_있는_요일은_복사_기준에서_건너뛴다`() {
        val days = defaultScheduleDays
            .withHours("MONDAY", "09:00", "18:00")
            .toggleDay("TUESDAY")
            .updateDay("TUESDAY") { it.copy(startTime = "", endTime = "") }

        val result = days.toggleDay("WEDNESDAY").day("WEDNESDAY")

        assertEquals("09:00", result.startTime)
    }

    @Test
    fun `TH1679_TC6_요일을_끄면_시간과_출몰지역이_비워진다`() {
        val days = defaultScheduleDays.withHours("MONDAY", "09:00", "18:00", "역 앞")

        val monday = days.toggleDay("MONDAY").day("MONDAY")

        assertFalse(monday.isSelected)
        assertEquals("", monday.startTime)
        assertEquals("", monday.locationDescription)
    }

    @Test
    fun `TH1679_TC6_꺼진_요일의_시간은_바뀌지_않는다`() {
        val days = defaultScheduleDays.updateDay("MONDAY") { it.copy(startTime = "09:00") }

        assertEquals("", days.day("MONDAY").startTime)
    }

    @Test
    fun `TH1679_TC7_어떤_순서로_켜도_저장_요청은_월부터_일_순서다`() {
        val days = defaultScheduleDays
            .withHours("SUNDAY", "09:00", "18:00")
            .withHours("FRIDAY", "09:00", "18:00")
            .withHours("MONDAY", "09:00", "18:00")
            .withHours("WEDNESDAY", "09:00", "18:00")
            .shuffled(kotlin.random.Random(7))

        val requestDays = days.toAppearanceDayRequests().map { it.dayOfTheWeek }

        assertEquals(listOf("MONDAY", "WEDNESDAY", "FRIDAY", "SUNDAY"), requestDays)
    }

    @Test
    fun `TH1679_TC8_켜진_요일마다_시작과_종료_시간이_있어야_저장할_수_있다`() {
        val filled = defaultScheduleDays.withHours("MONDAY", "09:00", "18:00")
        val missingEnd = filled.toggleDay("TUESDAY").updateDay("TUESDAY") { it.copy(startTime = "10:00", endTime = "") }

        assertTrue(filled.isSavable())
        assertFalse(missingEnd.isSavable())
        assertTrue(defaultScheduleDays.isSavable())
    }
}
