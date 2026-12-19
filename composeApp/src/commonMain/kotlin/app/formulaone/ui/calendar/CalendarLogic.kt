package app.formulaone.ui.calendar

import app.formulaone.shared.domain.Race
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant

/** When the race is considered over: start + 3h, or the end of its date if no start time is known. */
internal fun Race.endsAt(): Instant =
    startUtc?.plus(3.hours) ?: LocalDate.parse(date).let { Instant.parse("${it}T00:00:00Z") + 1.days }

/** The first race that has not finished yet, or null when the whole season is done. */
fun nextRace(races: List<Race>, now: Instant): Race? =
    races.filter { it.endsAt() > now }.minByOrNull { it.round }

fun Race.isFinished(now: Instant): Boolean = endsAt() <= now

private val MONTHS = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")

/** "8 Mar" — uses the race-day date as published, independent of the viewer's time zone. */
fun formatDay(date: String): String {
    val d = runCatching { LocalDate.parse(date) }.getOrNull() ?: return date
    return "${d.day} ${MONTHS[d.month.ordinal]}"
}

/** "Sun 8 Mar, 15:00" in the viewer's local time zone, or just the day if the time is unknown. */
fun formatLocalStart(race: Race, zone: TimeZone = TimeZone.currentSystemDefault()): String {
    val start = race.startUtc ?: return formatDay(race.date)
    val t = start.toLocalDateTime(zone)
    val dow = t.dayOfWeek.name.take(3).lowercase().replaceFirstChar { it.uppercase() }
    val mm = t.minute.toString().padStart(2, '0')
    val hh = t.hour.toString().padStart(2, '0')
    return "$dow ${t.day} ${MONTHS[t.month.ordinal]}, $hh:$mm"
}

/** "in 3 days", "in 5 hours", "starting soon" / "live window" for races about to start. */
fun countdownLabel(race: Race, now: Instant): String {
    val start = race.startUtc ?: return "date ${formatDay(race.date)}"
    val remaining = start - now
    return when {
        remaining <= kotlin.time.Duration.ZERO -> "in progress"
        remaining < 1.hours -> "in ${remaining.inWholeMinutes.coerceAtLeast(1)} min"
        remaining < 48.hours -> "in ${remaining.inWholeHours} h"
        else -> "in ${remaining.inWholeDays} days"
    }
}
