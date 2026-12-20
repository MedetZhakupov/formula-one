package app.gridline.ui.preview

import app.gridline.shared.domain.Circuit
import app.gridline.shared.domain.Constructor
import app.gridline.shared.domain.ConstructorStanding
import app.gridline.shared.domain.Driver
import app.gridline.shared.domain.DriverStanding
import app.gridline.shared.domain.Race
import app.gridline.shared.domain.RaceResult
import app.gridline.shared.domain.RaceWithResults
import app.gridline.shared.domain.Session
import app.gridline.shared.domain.SessionType
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant

/** Fictional fixture data for `@Preview`s and screenshot tests. Names are invented; no real people or teams. */
internal object SampleData {
    /** A fixed "now" so previews and screenshots are reproducible. */
    val now: Instant = Instant.parse("2099-03-06T09:00:00Z")

    private val teams = listOf(
        Constructor("red_bull", "Northwind Racing", "Austrian"),
        Constructor("ferrari", "Scuderia Corsa", "Italian"),
        Constructor("mclaren", "Orchard Works", "British"),
        Constructor("mercedes", "Silverline GP", "German"),
        Constructor("aston_martin", "Pinegrove Motorsport", "British"),
        Constructor("alpine", "Bluebird Alpine", "French"),
        Constructor("williams", "Harbor Racing", "British"),
        Constructor("haas", "Granite Team", "American"),
    )

    private val names = listOf(
        "Max" to "Verhoek", "Lando" to "Nordin", "Charles" to "Leblanc", "Oscar" to "Piasta",
        "George" to "Russo", "Carlos" to "Sainte", "Lewis" to "Hamden", "Fernando" to "Alvarez",
        "Pierre" to "Gaslin", "Alex" to "Albrecht", "Esteban" to "Ocampo", "Nico" to "Hulken",
        "Kevin" to "Magnus", "Yuki" to "Tsukada", "Lance" to "Strand", "Daniel" to "Ricco",
        "Valtteri" to "Bottan", "Zhou" to "Guan", "Logan" to "Sargeant", "Oliver" to "Bearing",
    )

    val drivers: List<Driver> = names.mapIndexed { i, (g, f) -> Driver("d$i", f.take(3).uppercase(), "${i + 1}", g, f, "—") }

    fun teamOf(driverIndex: Int): Constructor = teams[(driverIndex / 2) % teams.size]

    private val venues = listOf(
        Triple("Bahrain Grand Prix", "Sakhir", "Bahrain"), Triple("Saudi Arabian Grand Prix", "Jeddah", "Saudi Arabia"),
        Triple("Australian Grand Prix", "Melbourne", "Australia"), Triple("Japanese Grand Prix", "Suzuka", "Japan"),
        Triple("Chinese Grand Prix", "Shanghai", "China"), Triple("Miami Grand Prix", "Miami", "USA"),
        Triple("Emilia Romagna Grand Prix", "Imola", "Italy"), Triple("Monaco Grand Prix", "Monte Carlo", "Monaco"),
    )

    /** Round 3 is the upcoming weekend (practice starts a few hours after [now]). */
    val races: List<Race> = venues.mapIndexed { i, (name, town, country) ->
        val round = i + 1
        val raceStart = now + ((round - 3) * 14L).days + 2.days + 6.hours
        Race(
            season = "2099", round = round, name = name,
            circuit = Circuit("c$round", "$town International Circuit", town, country),
            startUtc = raceStart, date = raceStart.toString().take(10),
            sessions = listOf(
                Session(SessionType.FirstPractice, raceStart - 2.days - 4.hours),
                Session(SessionType.SecondPractice, raceStart - 2.days),
                Session(SessionType.ThirdPractice, raceStart - 1.days - 4.hours),
                Session(SessionType.Qualifying, raceStart - 1.days),
                Session(SessionType.Race, raceStart),
            ),
        )
    }

    private val points = listOf(25.0, 18.0, 15.0, 12.0, 10.0, 8.0, 6.0, 4.0, 2.0, 1.0)

    val raceWithResults = RaceWithResults(
        races[0],
        drivers.mapIndexed { i, d ->
            val classified = i < 17
            RaceResult(
                position = i + 1, positionText = if (classified) "${i + 1}" else "R", driver = d, constructor = teamOf(i),
                grid = listOf(3, 1, 5, 2, 8, 4, 6, 7, 12, 9, 11, 10, 14, 13, 16, 15, 17, 19, 18, 20)[i],
                laps = 57, status = if (classified) "Finished" else "Retired",
                time = when { i == 0 -> "1:31:44.742"; i < 14 -> "+${format3(i * 4.37 + 2.1)}"; else -> null },
                points = points.getOrElse(i) { 0.0 }, fastestLapRank = if (i == 4) 1 else null, fastestLapTime = null,
            )
        },
    )

    val driverStandings: List<DriverStanding> = drivers.mapIndexed { i, d ->
        DriverStanding(i + 1, d, listOf(teamOf(i)), (176 - i * 9.5).coerceAtLeast(0.0), maxOf(0, 3 - i))
    }

    val constructorStandings: List<ConstructorStanding> = teams.mapIndexed { i, t ->
        ConstructorStanding(i + 1, t, 300.0 - i * 37.5, maxOf(0, 3 - i))
    }
}

/** Three-decimal formatting without `String.format` (not available in common code). */
private fun format3(value: Double): String {
    val scaled = (value * 1000).toLong()
    return "${scaled / 1000}.${(scaled % 1000).toString().padStart(3, '0')}"
}
