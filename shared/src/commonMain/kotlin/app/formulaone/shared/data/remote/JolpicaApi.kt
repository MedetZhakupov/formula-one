package app.formulaone.shared.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.call.body
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.UserAgent
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.http.URLProtocol
import io.ktor.http.encodedPath
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

/** Thin Ktor wrapper over the Jolpica-F1 (Ergast-compatible) REST API. Returns raw DTOs. */
class JolpicaApi(private val client: HttpClient) {

    suspend fun calendar(season: String): JolpicaResponse =
        client.get("$season.json") { parameter("limit", 100) }.body()

    suspend fun raceResults(season: String, round: Int): JolpicaResponse =
        client.get("$season/$round/results.json") { parameter("limit", 100) }.body()

    suspend fun driverStandings(season: String): JolpicaResponse =
        client.get("$season/driverstandings.json") { parameter("limit", 100) }.body()

    suspend fun constructorStandings(season: String): JolpicaResponse =
        client.get("$season/constructorstandings.json") { parameter("limit", 100) }.body()

    companion object {
        const val BASE_HOST = "api.jolpi.ca"
        const val BASE_PATH = "ergast/f1/"

        /** Jolpica requires a custom User-Agent identifying the app. */
        const val USER_AGENT = "FormulaOneApp/0.1.0 (+https://github.com/MedetZhakupov/formula-one)"

        val json = Json {
            ignoreUnknownKeys = true
            isLenient = true
        }
    }
}

/**
 * Builds the HttpClient used for Jolpica. With no [engine], the platform engine on the classpath
 * is used (OkHttp on Android/JVM, Darwin on iOS); tests pass a MockEngine.
 */
fun createJolpicaHttpClient(engine: HttpClientEngine? = null): HttpClient =
    if (engine == null) HttpClient { configureJolpica() } else HttpClient(engine) { configureJolpica() }

private fun HttpClientConfig<*>.configureJolpica() {
    expectSuccess = true
    install(ContentNegotiation) { json(JolpicaApi.json) }
    install(UserAgent) { agent = JolpicaApi.USER_AGENT }
    install(HttpTimeout) {
        requestTimeoutMillis = 20_000
        connectTimeoutMillis = 10_000
    }
    defaultRequest {
        url {
            protocol = URLProtocol.HTTPS
            host = JolpicaApi.BASE_HOST
            encodedPath = "/${JolpicaApi.BASE_PATH}"
        }
    }
}
