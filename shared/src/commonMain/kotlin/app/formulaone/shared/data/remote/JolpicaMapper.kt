package app.formulaone.shared.data.remote

import app.formulaone.shared.domain.Circuit
import app.formulaone.shared.domain.Constructor
import app.formulaone.shared.domain.ConstructorStanding
import app.formulaone.shared.domain.Driver
import app.formulaone.shared.domain.DriverStanding
import app.formulaone.shared.domain.Race
import app.formulaone.shared.domain.RaceResult
import app.formulaone.shared.domain.RaceWithResults
import kotlin.time.Instant

internal fun RaceDto.toDomain(): Race = Race(
    season = season,
    round = round.toInt(),
    name = raceName,
    circuit = Circuit(circuit.circuitId, circuit.circuitName, circuit.location.locality, circuit.location.country),
    startUtc = parseStart(date, time),
    date = date,
)

/** Jolpica gives date and time separately; time is optional and ends in "Z". */
internal fun parseStart(date: String, time: String?): Instant? {
    if (time.isNullOrBlank()) return null
    val normalised = if (time.endsWith("Z")) time else "${time}Z"
    return runCatching { Instant.parse("${date}T$normalised") }.getOrNull()
}

internal fun DriverDto.toDomain() = Driver(
    id = driverId,
    code = code,
    number = permanentNumber,
    givenName = givenName,
    familyName = familyName,
    nationality = nationality,
)

internal fun ConstructorDto.toDomain() = Constructor(constructorId, name, nationality)

internal fun ResultDto.toDomain() = RaceResult(
    position = position.toIntOrNull() ?: 0,
    positionText = positionText,
    driver = driver.toDomain(),
    constructor = constructor.toDomain(),
    grid = grid.toIntOrNull() ?: 0,
    laps = laps.toIntOrNull() ?: 0,
    status = status,
    time = time?.time,
    points = points.toDoubleOrNull() ?: 0.0,
    fastestLapRank = fastestLap?.rank?.toIntOrNull(),
    fastestLapTime = fastestLap?.time?.time,
)

internal fun JolpicaResponse.toCalendar(): List<Race> =
    data.raceTable?.races.orEmpty().map { it.toDomain() }.sortedBy { it.round }

/** Returns null when the response has no race for the requested round (e.g. it does not exist). */
internal fun JolpicaResponse.toRaceWithResults(): RaceWithResults? {
    val race = data.raceTable?.races?.firstOrNull() ?: return null
    return RaceWithResults(
        race = race.toDomain(),
        results = race.results.map { it.toDomain() }.sortedBy { if (it.position == 0) Int.MAX_VALUE else it.position },
    )
}

internal fun JolpicaResponse.toDriverStandings(): List<DriverStanding> =
    data.standingsTable?.standingsLists?.firstOrNull()?.driverStandings.orEmpty().map {
        DriverStanding(
            position = it.position?.toIntOrNull() ?: it.positionText.toIntOrNull() ?: 0,
            driver = it.driver.toDomain(),
            constructors = it.constructors.map(ConstructorDto::toDomain),
            points = it.points.toDoubleOrNull() ?: 0.0,
            wins = it.wins.toIntOrNull() ?: 0,
        )
    }.sortedBy { it.position }

internal fun JolpicaResponse.toConstructorStandings(): List<ConstructorStanding> =
    data.standingsTable?.standingsLists?.firstOrNull()?.constructorStandings.orEmpty().map {
        ConstructorStanding(
            position = it.position?.toIntOrNull() ?: it.positionText.toIntOrNull() ?: 0,
            constructor = it.constructor.toDomain(),
            points = it.points.toDoubleOrNull() ?: 0.0,
            wins = it.wins.toIntOrNull() ?: 0,
        )
    }.sortedBy { it.position }
