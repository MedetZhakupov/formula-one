package app.formulaone.ui

import app.formulaone.shared.domain.Circuit
import app.formulaone.shared.domain.Race
import app.formulaone.ui.calendar.countdownLabel
import app.formulaone.ui.calendar.formatDay
import app.formulaone.ui.calendar.formatLocalStart
import app.formulaone.ui.calendar.isFinished
import app.formulaone.ui.calendar.nextRace
import app.formulaone.ui.results.formatPoints
import app.formulaone.ui.theme.teamColor
import kotlinx.datetime.TimeZone
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Instant

class CalendarLogicTest {
    private fun race(round: Int, date: String, time: String? = "13:00:00Z") = Race(
        season = "2026",
        round = round,
        name = "GP $round",
        circuit = Circuit("c$round", "Circuit $round", "Town", "Land"),
        startUtc = time?.let { Instant.parse("${date}T$it") },
        date = date,
    )

    private val races = listOf(race(1, "2026-03-08"), race(2, "2026-03-15"), race(3, "2026-03-29"))

    @Test
    fun nextRaceIsFirstUnfinished() {
        assertEquals(2, nextRace(races, Instant.parse("2026-03-10T00:00:00Z"))?.round)
    }

    @Test
    fun raceInProgressIsStillNext() {
        assertEquals(2, nextRace(races, Instant.parse("2026-03-15T14:00:00Z"))?.round)
    }

    @Test
    fun seasonOverHasNoNextRace() {
        assertNull(nextRace(races, Instant.parse("2026-12-19T00:00:00Z")))
        assertTrue(races.all { it.isFinished(Instant.parse("2026-12-19T00:00:00Z")) })
    }

    @Test
    fun raceWithoutTimeRunsUntilEndOfDay() {
        val r = race(1, "2026-03-08", time = null)
        assertFalse(r.isFinished(Instant.parse("2026-03-08T23:00:00Z")))
        assertTrue(r.isFinished(Instant.parse("2026-03-09T00:00:01Z")))
    }

    @Test
    fun countdownLabels() {
        val r = race(1, "2026-03-08")
        assertEquals("in 3 days", countdownLabel(r, Instant.parse("2026-03-05T12:00:00Z")))
        assertEquals("in 5 h", countdownLabel(r, Instant.parse("2026-03-08T08:00:00Z")))
        assertEquals("in 30 min", countdownLabel(r, Instant.parse("2026-03-08T12:30:00Z")))
        assertEquals("in progress", countdownLabel(r, Instant.parse("2026-03-08T13:30:00Z")))
    }

    @Test
    fun dateFormatting() {
        assertEquals("8 Mar", formatDay("2026-03-08"))
        assertEquals("garbage", formatDay("garbage"))
        assertEquals("Sun 8 Mar, 14:00", formatLocalStart(race(1, "2026-03-08", "13:00:00Z"), TimeZone.of("Europe/Berlin")))
    }

    @Test
    fun pointsFormatting() {
        assertEquals("25", formatPoints(25.0))
        assertEquals("12.5", formatPoints(12.5))
    }

    @Test
    fun teamColorIsStableAndDistinct() {
        assertEquals(teamColor("mclaren"), teamColor("mclaren"))
        assertNotEquals(teamColor("mclaren"), teamColor("ferrari"))
    }
}
