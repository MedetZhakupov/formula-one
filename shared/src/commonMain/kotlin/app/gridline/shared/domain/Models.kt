package app.gridline.shared.domain

import kotlin.time.Instant

data class Circuit(
    val id: String,
    val name: String,
    val locality: String,
    val country: String,
)

enum class SessionType(val label: String, val shortLabel: String) {
    FirstPractice("Practice 1", "FP1"),
    SecondPractice("Practice 2", "FP2"),
    ThirdPractice("Practice 3", "FP3"),
    SprintQualifying("Sprint Qualifying", "SQ"),
    Sprint("Sprint", "Sprint"),
    Qualifying("Qualifying", "Quali"),
    Race("Race", "Race"),
}

data class Session(val type: SessionType, val startUtc: Instant)

data class Race(
    val season: String,
    val round: Int,
    val name: String,
    val circuit: Circuit,
    /** Race start, or null when the schedule has no time yet. */
    val startUtc: Instant?,
    /** ISO date (yyyy-MM-dd) of the race day, always present. */
    val date: String,
    /** All sessions of the weekend that have a known start time, in chronological order. */
    val sessions: List<Session> = emptyList(),
)

data class Driver(
    val id: String,
    val code: String?,
    val number: String?,
    val givenName: String,
    val familyName: String,
    val nationality: String,
) {
    val fullName: String get() = "$givenName $familyName"
}

data class Constructor(
    val id: String,
    val name: String,
    val nationality: String,
)

data class RaceResult(
    val position: Int,
    /** "R", "D", "W"... for non-classified entries, otherwise the position. */
    val positionText: String,
    val driver: Driver,
    val constructor: Constructor,
    val grid: Int,
    val laps: Int,
    val status: String,
    /** Race time or gap to the winner, when the driver finished on the lead lap. */
    val time: String?,
    val points: Double,
    val fastestLapRank: Int?,
    val fastestLapTime: String?,
)

data class RaceWithResults(
    val race: Race,
    val results: List<RaceResult>,
)

/** Standings after [round] of [season]; [rows] is ordered by position. */
data class Standings<T>(
    val season: String,
    val round: Int,
    val rows: List<T>,
)

data class DriverStanding(
    val position: Int,
    val driver: Driver,
    val constructors: List<Constructor>,
    val points: Double,
    val wins: Int,
)

data class ConstructorStanding(
    val position: Int,
    val constructor: Constructor,
    val points: Double,
    val wins: Int,
)

/** A value plus how fresh it is. [isStale] means the network failed and an expired cache entry was served. */
data class Loaded<T>(
    val value: T,
    val fetchedAt: Instant,
    val isStale: Boolean = false,
)
