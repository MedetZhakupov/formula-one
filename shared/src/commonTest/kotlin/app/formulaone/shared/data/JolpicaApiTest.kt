package app.formulaone.shared.data

import app.formulaone.shared.data.remote.JolpicaApi
import io.ktor.http.HttpHeaders
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class JolpicaApiTest {
    private val backend = FakeBackend { json(Fixtures.calendar) }
    private val api = JolpicaApi(backend.client)

    @Test
    fun calendarRequestTargetsErgastPathWithLimit() = runTest {
        api.calendar("current")
        val url = backend.requests.single().url
        assertEquals("api.jolpi.ca", url.host)
        assertEquals("/ergast/f1/current.json", url.encodedPath)
        assertEquals("100", url.parameters["limit"])
    }

    @Test
    fun resultsStandingsPaths() = runTest {
        backend.handler = { json(Fixtures.results) }
        api.raceResults("2025", 24)
        backend.handler = { json(Fixtures.driverStandings) }
        api.driverStandings("2025")
        backend.handler = { json(Fixtures.constructorStandings) }
        api.constructorStandings("current")
        assertEquals(
            listOf(
                "/ergast/f1/2025/24/results.json",
                "/ergast/f1/2025/driverstandings.json",
                "/ergast/f1/current/constructorstandings.json",
            ),
            backend.requests.map { it.url.encodedPath },
        )
    }

    @Test
    fun sendsRequiredCustomUserAgent() = runTest {
        api.calendar("current")
        val agent = backend.requests.single().headers[HttpHeaders.UserAgent]
        assertTrue(agent != null && agent.startsWith("FormulaOneApp/"), "User-Agent was $agent")
    }

    @Test
    fun httpErrorsSurfaceAsExceptions() = runTest {
        backend.handler = { failure() }
        val result = runCatching { api.calendar("current") }
        assertTrue(result.isFailure)
    }
}
