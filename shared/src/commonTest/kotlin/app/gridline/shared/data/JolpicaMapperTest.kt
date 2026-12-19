package app.gridline.shared.data

import app.gridline.shared.data.remote.JolpicaApi
import app.gridline.shared.data.remote.JolpicaResponse
import app.gridline.shared.data.remote.parseStart
import app.gridline.shared.data.remote.toCalendar
import app.gridline.shared.data.remote.toConstructorStandings
import app.gridline.shared.data.remote.toDriverStandings
import app.gridline.shared.data.remote.toRaceWithResults
import app.gridline.shared.domain.SessionType
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.time.Instant

class JolpicaMapperTest {
    private fun parse(json: String) = JolpicaApi.json.decodeFromString<JolpicaResponse>(json)

    @Test
    fun calendarIsSortedByRoundAndParsesStartTime() {
        val races = parse(Fixtures.calendar).toCalendar()
        assertEquals(listOf(1, 2), races.map { it.round })
        val first = races.first()
        assertEquals("Australian Grand Prix", first.name)
        assertEquals("Melbourne", first.circuit.locality)
        assertEquals(Instant.parse("2026-03-08T04:00:00Z"), first.startUtc)
    }

    @Test
    fun sprintWeekendSessionsAreMappedInChronologicalOrder() {
        val race = parse(Fixtures.calendar).toCalendar().last()
        assertEquals(
            listOf(
                SessionType.FirstPractice to "2026-03-13T03:30:00Z",
                SessionType.SprintQualifying to "2026-03-13T07:30:00Z",
                SessionType.Sprint to "2026-03-14T03:00:00Z",
                SessionType.Qualifying to "2026-03-14T07:00:00Z",
                SessionType.Race to "2026-03-15T07:00:00Z",
            ),
            race.sessions.map { it.type to it.startUtc.toString() },
        )
    }

    @Test
    fun raceWithoutTimeHasNoSessions() {
        assertEquals(emptyList(), parse(Fixtures.calendarNoTime).toCalendar().single().sessions)
    }

    @Test
    fun raceWithoutTimeHasNullStartButKeepsDate() {
        val race = parse(Fixtures.calendarNoTime).toCalendar().single()
        assertNull(race.startUtc)
        assertEquals("2027-03-07", race.date)
    }

    @Test
    fun parseStartHandlesMissingOrMalformedTime() {
        assertNull(parseStart("2026-03-08", null))
        assertNull(parseStart("2026-03-08", ""))
        assertNull(parseStart("2026-03-08", "garbage"))
        assertEquals(Instant.parse("2026-03-08T04:00:00Z"), parseStart("2026-03-08", "04:00:00"))
    }

    @Test
    fun resultsAreOrderedAndNumbersParsed() {
        val parsed = assertNotNull(parse(Fixtures.results).toRaceWithResults())
        assertEquals("Abu Dhabi Grand Prix", parsed.race.name)
        assertEquals(listOf("VER", "PIA", null), parsed.results.map { it.driver.code })
        val winner = parsed.results.first()
        assertEquals(25.0, winner.points)
        assertEquals("1:26:07.469", winner.time)
        assertEquals(1, winner.fastestLapRank)
        assertEquals("1:26.500", winner.fastestLapTime)
        assertEquals("Max Verstappen", winner.driver.fullName)
    }

    @Test
    fun retiredDriverKeepsStatusAndHasNoTime() {
        val retired = parse(Fixtures.results).toRaceWithResults()!!.results.last()
        assertEquals("R", retired.positionText)
        assertEquals("Engine", retired.status)
        assertNull(retired.time)
        assertNull(retired.fastestLapRank)
        assertNull(retired.driver.number)
    }

    @Test
    fun unrunRaceMapsToNull() {
        assertNull(parse(Fixtures.emptyRace).toRaceWithResults())
    }

    @Test
    fun driverStandingsSortedWithDecimalPoints() {
        val table = parse(Fixtures.driverStandings).toDriverStandings()
        assertEquals("2025", table.season)
        assertEquals(24, table.round)
        val standings = table.rows
        assertEquals(listOf("norris", "max_verstappen"), standings.map { it.driver.id })
        assertEquals(421.5, standings[1].points)
        assertEquals("McLaren", standings[0].constructors.single().name)
        assertEquals(7, standings[0].wins)
    }

    @Test
    fun constructorStandingsMapped() {
        val s = parse(Fixtures.constructorStandings).toConstructorStandings().rows.single()
        assertEquals(1, s.position)
        assertEquals(833.0, s.points)
        assertEquals("mclaren", s.constructor.id)
    }

    @Test
    fun emptyStandingsTableGivesEmptyList() {
        val empty = parse(Fixtures.emptyRace).toDriverStandings()
        assertEquals(emptyList(), empty.rows)
        assertEquals(0, empty.round)
    }
}
