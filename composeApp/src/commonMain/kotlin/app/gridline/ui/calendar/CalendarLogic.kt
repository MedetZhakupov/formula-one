package app.gridline.ui.calendar

import app.gridline.shared.domain.Race
import app.gridline.shared.domain.Session
import app.gridline.shared.domain.SessionType
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Duration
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

/** A session that has not finished yet, with the weekend it belongs to. */
data class UpcomingSession(val race: Race, val session: Session)

internal fun Session.endsAt(): Instant =
    startUtc + if (type == SessionType.Race) 3.hours else 1.hours

/** The first session (across the season) that has not finished yet, or null if there is none with a known time. */
fun nextSession(races: List<Race>, now: Instant): UpcomingSession? =
    races.sortedBy { it.round }
        .flatMap { race -> race.sessions.map { UpcomingSession(race, it) } }
        .filter { it.session.endsAt() > now }
        .minByOrNull { it.session.startUtc }

private val MONTHS = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")

/** "8 Mar" — uses the race-day date as published, independent of the viewer's time zone. */
fun formatDay(date: String): String {
    val d = runCatching { LocalDate.parse(date) }.getOrNull() ?: return date
    return "${d.day} ${MONTHS[d.month.ordinal]}"
}

/** "Sun 8 Mar, 15:00" or "Sun 8 Mar, 3:00 PM" in the viewer's time zone. */
fun formatLocal(start: Instant, use24h: Boolean, zone: TimeZone = TimeZone.currentSystemDefault()): String {
    val t = start.toLocalDateTime(zone)
    val dow = t.dayOfWeek.name.take(3).lowercase().replaceFirstChar { it.uppercase() }
    val mm = t.minute.toString().padStart(2, '0')
    val clock = if (use24h) {
        "${t.hour.toString().padStart(2, '0')}:$mm"
    } else {
        val h12 = if (t.hour % 12 == 0) 12 else t.hour % 12
        "$h12:$mm ${if (t.hour < 12) "AM" else "PM"}"
    }
    return "$dow ${t.day} ${MONTHS[t.month.ordinal]}, $clock"
}

/** Like [formatLocal] for a race start, or just the day if the time is unknown. */
fun formatLocalStart(race: Race, use24h: Boolean, zone: TimeZone = TimeZone.currentSystemDefault()): String =
    race.startUtc?.let { formatLocal(it, use24h, zone) } ?: formatDay(race.date)

/** "in 3 days", "in 5 h", "in 30 min" or "in progress". */
fun countdownTo(start: Instant, now: Instant): String {
    val remaining = start - now
    return when {
        remaining <= Duration.ZERO -> "in progress"
        remaining < 1.hours -> "in ${remaining.inWholeMinutes.coerceAtLeast(1)} min"
        remaining < 48.hours -> "in ${remaining.inWholeHours} h"
        else -> "in ${remaining.inWholeDays} days"
    }
}

fun countdownLabel(race: Race, now: Instant): String =
    race.startUtc?.let { countdownTo(it, now) } ?: "date ${formatDay(race.date)}"

/** Time left until a session starts, split for the countdown tiles. */
data class CountdownParts(val days: Int, val hours: Int, val minutes: Int, val seconds: Int)

/** Null once [start] has passed. */
fun countdownParts(start: Instant, now: Instant): CountdownParts? {
    val remaining = start - now
    if (remaining <= Duration.ZERO) return null
    return remaining.toComponents { days, hours, minutes, seconds, _ ->
        CountdownParts(days.toInt(), hours, minutes, seconds)
    }
}

/** Day of month and short month of a race date as published ("8", "Mar"), for the calendar date tile. */
fun dayAndMonth(date: String): Pair<String, String>? {
    val d = runCatching { LocalDate.parse(date) }.getOrNull() ?: return null
    return d.day.toString() to MONTHS[d.month.ordinal]
}

/** "Sun" style weekday plus local clock time of a session, for the weekend timeline. */
fun formatSessionTime(start: Instant, use24h: Boolean, zone: TimeZone = TimeZone.currentSystemDefault()): Pair<String, String> {
    val full = formatLocal(start, use24h, zone) // "Sun 8 Mar, 15:00"
    val (day, clock) = full.split(", ", limit = 2).let { it[0] to it.getOrElse(1) { "" } }
    return day to clock
}
