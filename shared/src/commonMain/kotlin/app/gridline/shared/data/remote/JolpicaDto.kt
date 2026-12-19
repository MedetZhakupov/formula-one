package app.gridline.shared.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Wire format of Jolpica-F1 (Ergast-compatible). Every number is a JSON string. */
@Serializable
data class JolpicaResponse(@SerialName("MRData") val data: MrData)

@Serializable
data class MrData(
    val total: String? = null,
    @SerialName("RaceTable") val raceTable: RaceTableDto? = null,
    @SerialName("StandingsTable") val standingsTable: StandingsTableDto? = null,
)

@Serializable
data class RaceTableDto(
    val season: String? = null,
    @SerialName("Races") val races: List<RaceDto> = emptyList(),
)

@Serializable
data class RaceDto(
    val season: String,
    val round: String,
    val raceName: String,
    @SerialName("Circuit") val circuit: CircuitDto,
    val date: String,
    val time: String? = null,
    @SerialName("Results") val results: List<ResultDto> = emptyList(),
    @SerialName("FirstPractice") val firstPractice: SessionTimeDto? = null,
    @SerialName("SecondPractice") val secondPractice: SessionTimeDto? = null,
    @SerialName("ThirdPractice") val thirdPractice: SessionTimeDto? = null,
    @SerialName("Qualifying") val qualifying: SessionTimeDto? = null,
    @SerialName("Sprint") val sprint: SessionTimeDto? = null,
    @SerialName("SprintQualifying") val sprintQualifying: SessionTimeDto? = null,
    /** Name used for sprint qualifying in the 2023 season. */
    @SerialName("SprintShootout") val sprintShootout: SessionTimeDto? = null,
)

@Serializable
data class SessionTimeDto(val date: String, val time: String? = null)

@Serializable
data class CircuitDto(
    val circuitId: String,
    val circuitName: String,
    @SerialName("Location") val location: LocationDto,
)

@Serializable
data class LocationDto(val locality: String, val country: String)

@Serializable
data class DriverDto(
    val driverId: String,
    val permanentNumber: String? = null,
    val code: String? = null,
    val givenName: String,
    val familyName: String,
    val nationality: String = "",
)

@Serializable
data class ConstructorDto(
    val constructorId: String,
    val name: String,
    val nationality: String = "",
)

@Serializable
data class ResultDto(
    val number: String? = null,
    val position: String,
    val positionText: String,
    val points: String,
    @SerialName("Driver") val driver: DriverDto,
    @SerialName("Constructor") val constructor: ConstructorDto,
    val grid: String = "0",
    val laps: String = "0",
    val status: String = "",
    @SerialName("Time") val time: TimeDto? = null,
    @SerialName("FastestLap") val fastestLap: FastestLapDto? = null,
)

@Serializable
data class TimeDto(val time: String? = null)

@Serializable
data class FastestLapDto(
    val rank: String? = null,
    @SerialName("Time") val time: TimeDto? = null,
)

@Serializable
data class StandingsTableDto(
    val season: String? = null,
    @SerialName("StandingsLists") val standingsLists: List<StandingsListDto> = emptyList(),
)

@Serializable
data class StandingsListDto(
    val season: String,
    val round: String,
    @SerialName("DriverStandings") val driverStandings: List<DriverStandingDto> = emptyList(),
    @SerialName("ConstructorStandings") val constructorStandings: List<ConstructorStandingDto> = emptyList(),
)

@Serializable
data class DriverStandingDto(
    val position: String? = null,
    val positionText: String,
    val points: String,
    val wins: String,
    @SerialName("Driver") val driver: DriverDto,
    @SerialName("Constructors") val constructors: List<ConstructorDto> = emptyList(),
)

@Serializable
data class ConstructorStandingDto(
    val position: String? = null,
    val positionText: String,
    val points: String,
    val wins: String,
    @SerialName("Constructor") val constructor: ConstructorDto,
)
