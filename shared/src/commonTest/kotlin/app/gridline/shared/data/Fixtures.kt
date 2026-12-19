package app.gridline.shared.data

import app.gridline.shared.data.remote.createJolpicaHttpClient
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.respondError
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.HttpResponseData
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlin.time.Clock
import kotlin.time.Instant

object Fixtures {
    val calendar = """
    {"MRData":{"xmlns":"","series":"f1","limit":"100","offset":"0","total":"2","RaceTable":{"season":"2026","Races":[
      {"season":"2026","round":"2","url":"x","raceName":"Chinese Grand Prix","Circuit":{"circuitId":"shanghai","url":"x","circuitName":"Shanghai International Circuit","Location":{"lat":"31","long":"121","locality":"Shanghai","country":"China"}},"date":"2026-03-15","time":"07:00:00Z","FirstPractice":{"date":"2026-03-13","time":"03:30:00Z"},"SprintQualifying":{"date":"2026-03-13","time":"07:30:00Z"},"Sprint":{"date":"2026-03-14","time":"03:00:00Z"},"Qualifying":{"date":"2026-03-14","time":"07:00:00Z"}},
      {"season":"2026","round":"1","url":"x","raceName":"Australian Grand Prix","Circuit":{"circuitId":"albert_park","url":"x","circuitName":"Albert Park Grand Prix Circuit","Location":{"lat":"-37","long":"144","locality":"Melbourne","country":"Australia"}},"date":"2026-03-08","time":"04:00:00Z","FirstPractice":{"date":"2026-03-06","time":"01:30:00Z"}}
    ]}}}
    """.trimIndent()

    val calendarNoTime = """
    {"MRData":{"total":"1","RaceTable":{"season":"2027","Races":[
      {"season":"2027","round":"1","raceName":"Some GP","Circuit":{"circuitId":"c","circuitName":"C","Location":{"locality":"L","country":"X"}},"date":"2027-03-07"}
    ]}}}
    """.trimIndent()

    val results = """
    {"MRData":{"total":"3","RaceTable":{"season":"2025","round":"24","Races":[{"season":"2025","round":"24","raceName":"Abu Dhabi Grand Prix","Circuit":{"circuitId":"yas_marina","circuitName":"Yas Marina Circuit","Location":{"locality":"Abu Dhabi","country":"UAE"}},"date":"2025-12-07","time":"13:00:00Z","Results":[
      {"number":"1","position":"2","positionText":"2","points":"18","Driver":{"driverId":"piastri","permanentNumber":"81","code":"PIA","givenName":"Oscar","familyName":"Piastri","nationality":"Australian"},"Constructor":{"constructorId":"mclaren","name":"McLaren","nationality":"British"},"grid":"2","laps":"58","status":"Finished","Time":{"millis":"1","time":"+12.594"},"FastestLap":{"rank":"3","lap":"40","Time":{"time":"1:27.100"}}},
      {"number":"3","position":"1","positionText":"1","points":"25","Driver":{"driverId":"max_verstappen","permanentNumber":"3","code":"VER","givenName":"Max","familyName":"Verstappen","nationality":"Dutch"},"Constructor":{"constructorId":"red_bull","name":"Red Bull","nationality":"Austrian"},"grid":"1","laps":"58","status":"Finished","Time":{"millis":"5400000","time":"1:26:07.469"},"FastestLap":{"rank":"1","lap":"41","Time":{"time":"1:26.500"}}},
      {"number":"9","position":"20","positionText":"R","points":"0","Driver":{"driverId":"x","givenName":"Ex","familyName":"Ample"},"Constructor":{"constructorId":"y","name":"Y","nationality":"Z"},"grid":"0","laps":"3","status":"Engine"}
    ]}]}}}
    """.trimIndent()

    val emptyRace = """
    {"MRData":{"total":"0","RaceTable":{"season":"2027","round":"1","Races":[]}}}
    """.trimIndent()

    val driverStandings = """
    {"MRData":{"total":"2","StandingsTable":{"season":"2025","round":"24","StandingsLists":[{"season":"2025","round":"24","DriverStandings":[
      {"position":"2","positionText":"2","points":"421.5","wins":"7","Driver":{"driverId":"max_verstappen","permanentNumber":"3","code":"VER","givenName":"Max","familyName":"Verstappen","nationality":"Dutch"},"Constructors":[{"constructorId":"red_bull","name":"Red Bull","nationality":"Austrian"}]},
      {"position":"1","positionText":"1","points":"423","wins":"7","Driver":{"driverId":"norris","permanentNumber":"1","code":"NOR","givenName":"Lando","familyName":"Norris","nationality":"British"},"Constructors":[{"constructorId":"mclaren","name":"McLaren","nationality":"British"}]}
    ]}]}}}
    """.trimIndent()

    val constructorStandings = """
    {"MRData":{"total":"1","StandingsTable":{"season":"2025","round":"24","StandingsLists":[{"season":"2025","round":"24","ConstructorStandings":[
      {"position":"1","positionText":"1","points":"833","wins":"14","Constructor":{"constructorId":"mclaren","name":"McLaren","nationality":"British"}}
    ]}]}}}
    """.trimIndent()
}

/** Mutable clock for tests. */
class FakeClock(var current: Instant = Instant.parse("2026-12-19T12:00:00Z")) : Clock {
    override fun now(): Instant = current
}

/** Records requests and answers from [handler]; swap [handler] mid-test to simulate outages. */
class FakeBackend(var handler: MockRequestHandleScope.(HttpRequestData) -> HttpResponseData) {
    val requests = mutableListOf<HttpRequestData>()

    val client: HttpClient = createJolpicaHttpClient(
        MockEngine { request ->
            requests += request
            handler(request)
        },
    )
}

fun MockRequestHandleScope.json(body: String) =
    respond(body, HttpStatusCode.OK, headersOf(HttpHeaders.ContentType, "application/json"))

fun MockRequestHandleScope.failure(status: HttpStatusCode = HttpStatusCode.InternalServerError) =
    respondError(status)
