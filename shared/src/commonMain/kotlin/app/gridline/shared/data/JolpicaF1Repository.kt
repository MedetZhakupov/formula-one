package app.gridline.shared.data

import app.gridline.shared.data.cache.CacheEntry
import app.gridline.shared.data.cache.CacheStore
import app.gridline.shared.data.remote.JolpicaApi
import app.gridline.shared.data.remote.JolpicaResponse
import app.gridline.shared.data.remote.toCalendar
import app.gridline.shared.data.remote.toConstructorStandings
import app.gridline.shared.data.remote.toDriverStandings
import app.gridline.shared.data.remote.toRaceWithResults
import app.gridline.shared.domain.ConstructorStanding
import app.gridline.shared.domain.DriverStanding
import app.gridline.shared.domain.F1Repository
import app.gridline.shared.domain.Loaded
import app.gridline.shared.domain.Race
import app.gridline.shared.domain.RaceWithResults
import app.gridline.shared.domain.Standings
import kotlinx.coroutines.CancellationException
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

class CacheTtl(
    val calendar: Duration = 6.hours,
    val standings: Duration = 15.minutes,
    /** Past race results are effectively immutable; a result for an unrun race is re-checked sooner. */
    val results: Duration = 12.hours,
    val emptyResults: Duration = 10.minutes,
)

/**
 * [F1Repository] backed by Jolpica-F1 with a cache-first policy:
 * fresh cache → serve it; otherwise fetch; if the fetch fails, serve an expired entry flagged stale; else rethrow.
 * The raw response is cached (not the domain model) so mapping fixes apply to old cache entries too.
 */
class JolpicaF1Repository(
    private val api: JolpicaApi,
    private val cache: CacheStore,
    private val clock: Clock = Clock.System,
    private val ttl: CacheTtl = CacheTtl(),
) : F1Repository {

    override suspend fun calendar(season: String, forceRefresh: Boolean): Loaded<List<Race>> =
        load("calendar/$season", forceRefresh, { ttl.calendar }, { api.calendar(season) }) { it.toCalendar() }

    override suspend fun raceResults(season: String, round: Int, forceRefresh: Boolean): Loaded<RaceWithResults> =
        load(
            key = "results/$season/$round",
            forceRefresh = forceRefresh,
            ttlFor = { response -> if (response.toRaceWithResults()?.results.isNullOrEmpty()) ttl.emptyResults else ttl.results },
            fetch = { api.raceResults(season, round) },
        ) { it.toRaceWithResults() ?: throw NoSuchElementException("No race for $season round $round") }

    override suspend fun driverStandings(season: String, forceRefresh: Boolean): Loaded<Standings<DriverStanding>> =
        load("drivers/$season", forceRefresh, { ttl.standings }, { api.driverStandings(season) }) { it.toDriverStandings() }

    override suspend fun constructorStandings(season: String, forceRefresh: Boolean): Loaded<Standings<ConstructorStanding>> =
        load("constructors/$season", forceRefresh, { ttl.standings }, { api.constructorStandings(season) }) { it.toConstructorStandings() }

    private suspend fun <T> load(
        key: String,
        forceRefresh: Boolean,
        ttlFor: (JolpicaResponse) -> Duration,
        fetch: suspend () -> JolpicaResponse,
        map: (JolpicaResponse) -> T,
    ): Loaded<T> {
        val now = clock.now()
        val cached = cache.get(key)?.let { entry ->
            runCatching { JolpicaApi.json.decodeFromString<JolpicaResponse>(entry.payload) to entry.storedAtEpochMs }.getOrNull()
        }
        if (cached != null && !forceRefresh) {
            val age = now - Instant.fromEpochMilliseconds(cached.second)
            if (age < ttlFor(cached.first)) {
                return Loaded(map(cached.first), Instant.fromEpochMilliseconds(cached.second))
            }
        }
        return try {
            val response = fetch()
            val mapped = map(response)
            cache.put(key, CacheEntry(JolpicaApi.json.encodeToString(JolpicaResponse.serializer(), response), now.toEpochMilliseconds()))
            Loaded(mapped, now)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (cached == null) throw e
            Loaded(map(cached.first), Instant.fromEpochMilliseconds(cached.second), isStale = true)
        }
    }
}
