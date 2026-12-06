package app.threedollars.manager.feature.storemanagement.components

import app.threedollars.domain.dto.AppearanceDaysRequestDto
import java.time.LocalTime

internal fun List<ScheduleDay>.toggleDay(dayOfTheWeek: String): List<ScheduleDay> {
    val index = indexOfFirst { it.dayOfTheWeek == dayOfTheWeek }
    if (index < 0) return this
    val target = this[index]
    val toggled = if (target.isSelected) {
        target.copy(startTime = "", endTime = "", locationDescription = "", isSelected = false)
    } else {
        val source = nearestScheduledDay(index)
        target.copy(
            startTime = source?.startTime.orEmpty(),
            endTime = source?.endTime.orEmpty(),
            isSelected = true,
        )
    }
    return toMutableList().apply { set(index, toggled) }
}

private fun List<ScheduleDay>.nearestScheduledDay(index: Int): ScheduleDay? =
    subList(0, index).lastOrNull { it.hasOpeningHours() }
        ?: subList(index + 1, size).firstOrNull { it.hasOpeningHours() }

private fun ScheduleDay.hasOpeningHours(): Boolean =
    isSelected && startTime.isNotEmpty() && endTime.isNotEmpty()

internal fun List<ScheduleDay>.updateDay(
    dayOfTheWeek: String,
    transform: (ScheduleDay) -> ScheduleDay,
): List<ScheduleDay> = map { if (it.dayOfTheWeek == dayOfTheWeek && it.isSelected) transform(it) else it }

internal fun List<ScheduleDay>.isSavable(): Boolean =
    filter { it.isSelected }.all { it.startTime.isNotEmpty() && it.endTime.isNotEmpty() }

internal fun List<ScheduleDay>.toAppearanceDayRequests(): List<AppearanceDaysRequestDto> =
    filter { it.isSelected }
        .sortedBy { day -> weekOrder.indexOf(day.dayOfTheWeek) }
        .map {
            AppearanceDaysRequestDto(
                dayOfTheWeek = it.dayOfTheWeek,
                startTime = it.startTime,
                endTime = it.endTime,
                locationDescription = it.locationDescription,
            )
        }

private val weekOrder = listOf("MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY", "SATURDAY", "SUNDAY")

internal fun timePickerInitialTime(savedTime: String, now: LocalTime): LocalTime =
    runCatching { LocalTime.parse(savedTime) }.getOrNull()
        ?: now.withMinute(0).withSecond(0).withNano(0)
