package app.gridline.ui

import app.gridline.shared.domain.Circuit
import app.gridline.shared.domain.Race
import app.gridline.shared.domain.Session
import app.gridline.shared.domain.SessionType
import app.gridline.ui.calendar.countdownLabel
import app.gridline.ui.calendar.countdownTo
import app.gridline.ui.calendar.formatLocal
import app.gridline.ui.calendar.nextSession
import app.gridline.ui.calendar.formatDay
import app.gridline.ui.calendar.formatLocalStart
import app.gridline.ui.calendar.isFinished
import app.gridline.ui.calendar.nextRace
import app.gridline.ui.results.formatPoints
import app.gridline.ui.theme.teamColor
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
        assertEquals("Sun 8 Mar, 14:00", formatLocalStart(race(1, "2026-03-08", "13:00:00Z"), true, TimeZone.of("Europe/Berlin")))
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

    private fun weekend(round: Int, vararg sessions: Pair<SessionType, String>) =
        race(round, sessions.last().second.substringBefore("T")).copy(
            sessions = sessions.map { Session(it.first, Instant.parse(it.second)) },
        )

    private val season = listOf(
        weekend(1, SessionType.FirstPractice to "2026-03-06T01:30:00Z", SessionType.Qualifying to "2026-03-07T05:00:00Z", SessionType.Race to "2026-03-08T04:00:00Z"),
        weekend(2, SessionType.FirstPractice to "2026-03-13T03:30:00Z", SessionType.Race to "2026-03-15T07:00:00Z"),
    )

    @Test
    fun nextSessionPicksEarliestUnfinishedSession() {
        val u = nextSession(season, Instant.parse("2026-03-06T12:00:00Z"))!!
        assertEquals(SessionType.Qualifying, u.session.type)
        assertEquals(1, u.race.round)
    }

    @Test
    fun sessionStillRunningCountsAsNext() {
        val u = nextSession(season, Instant.parse("2026-03-06T02:00:00Z"))!!
        assertEquals(SessionType.FirstPractice, u.session.type)
    }

    @Test
    fun nextSessionMovesToNextWeekendAfterTheRace() {
        val u = nextSession(season, Instant.parse("2026-03-08T08:00:00Z"))!!
        assertEquals(2, u.race.round)
        assertEquals(SessionType.FirstPractice, u.session.type)
    }

    @Test
    fun noNextSessionWhenSeasonOverOrNoTimes() {
        assertNull(nextSession(season, Instant.parse("2026-12-01T00:00:00Z")))
        assertNull(nextSession(listOf(race(1, "2026-03-08", time = null)), Instant.parse("2026-01-01T00:00:00Z")))
    }

    @Test
    fun twelveHourClockFormatting() {
        val berlin = TimeZone.of("Europe/Berlin")
        assertEquals("Sun 8 Mar, 2:00 PM", formatLocal(Instant.parse("2026-03-08T13:00:00Z"), false, berlin))
        assertEquals("Sun 8 Mar, 12:05 AM", formatLocal(Instant.parse("2026-03-07T23:05:00Z"), false, berlin))
        assertEquals("Sun 8 Mar, 12:30 PM", formatLocal(Instant.parse("2026-03-08T11:30:00Z"), false, berlin))
        assertEquals("Sun 8 Mar, 00:05", formatLocal(Instant.parse("2026-03-07T23:05:00Z"), true, berlin))
    }

    @Test
    fun countdownToBoundaries() {
        val start = Instant.parse("2026-03-08T12:00:00Z")
        assertEquals("in 2 days", countdownTo(start, Instant.parse("2026-03-06T11:00:00Z")))
        assertEquals("in 47 h", countdownTo(start, Instant.parse("2026-03-06T13:00:00Z")))
        assertEquals("in 1 min", countdownTo(start, Instant.parse("2026-03-08T11:59:50Z")))
        assertEquals("in progress", countdownTo(start, start))
    }
}
