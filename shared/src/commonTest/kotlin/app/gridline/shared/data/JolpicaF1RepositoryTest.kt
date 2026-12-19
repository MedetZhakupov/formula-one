package app.gridline.shared.data

import app.gridline.shared.data.cache.InMemoryCacheStore
import app.gridline.shared.data.remote.JolpicaApi
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes

class JolpicaF1RepositoryTest {
    private val clock = FakeClock()
    private val cache = InMemoryCacheStore()
    private val backend = FakeBackend { json(Fixtures.calendar) }
    private val repo = JolpicaF1Repository(JolpicaApi(backend.client), cache, clock)

    @Test
    fun secondCallWithinTtlIsServedFromCache() = runTest {
        val first = repo.calendar()
        clock.current += 1.hours
        val second = repo.calendar()
        assertEquals(1, backend.requests.size)
        assertEquals(first.value, second.value)
        assertFalse(second.isStale)
    }

    @Test
    fun expiredEntryTriggersRefetch() = runTest {
        repo.calendar()
        clock.current += 7.hours
        repo.calendar()
        assertEquals(2, backend.requests.size)
    }

    @Test
    fun forceRefreshBypassesFreshCache() = runTest {
        repo.calendar()
        repo.calendar(forceRefresh = true)
        assertEquals(2, backend.requests.size)
    }

    @Test
    fun networkFailureServesStaleCacheFlaggedStale() = runTest {
        val fresh = repo.calendar()
        clock.current += 7.hours
        backend.handler = { failure() }
        val stale = repo.calendar()
        assertTrue(stale.isStale)
        assertEquals(fresh.value, stale.value)
        assertEquals(fresh.fetchedAt, stale.fetchedAt)
    }

    @Test
    fun networkFailureWithoutCachePropagates() = runTest {
        backend.handler = { failure() }
        assertFailsWith<Exception> { repo.calendar() }
    }

    @Test
    fun failedFetchDoesNotOverwriteCache() = runTest {
        repo.calendar()
        clock.current += 7.hours
        backend.handler = { failure() }
        repo.calendar()
        backend.handler = { json(Fixtures.calendar) }
        clock.current += 1.minutes
        // Still stale on disk, so this must hit the network again and succeed fresh.
        val again = repo.calendar()
        assertFalse(again.isStale)
        assertEquals(3, backend.requests.size)
    }

    @Test
    fun malformedCachedPayloadIsIgnored() = runTest {
        cache.put("calendar/current", app.gridline.shared.data.cache.CacheEntry("{not json", clock.now().toEpochMilliseconds()))
        val loaded = repo.calendar()
        assertEquals(2, loaded.value.size)
        assertEquals(1, backend.requests.size)
    }

    @Test
    fun emptyResultsAreRecheckedSoonerThanFinishedOnes() = runTest {
        backend.handler = { json(Fixtures.emptyRace) }
        assertFailsWith<NoSuchElementException> { repo.raceResults("2027", 1) }
        backend.handler = { json(Fixtures.results) }
        val first = repo.raceResults("2025", 24)
        assertEquals(3, first.value.results.size)
        val calls = backend.requests.size
        clock.current += 11.hours // within the 12h TTL for finished races
        repo.raceResults("2025", 24)
        assertEquals(calls, backend.requests.size)
        clock.current += 2.hours
        repo.raceResults("2025", 24)
        assertEquals(calls + 1, backend.requests.size)
    }

    @Test
    fun standingsMappedThroughRepository() = runTest {
        backend.handler = { req ->
            json(if ("driverstandings" in req.url.encodedPath) Fixtures.driverStandings else Fixtures.constructorStandings)
        }
        assertEquals("norris", repo.driverStandings().value.rows.first().driver.id)
        assertEquals("mclaren", repo.constructorStandings().value.rows.first().constructor.id)
    }
}
