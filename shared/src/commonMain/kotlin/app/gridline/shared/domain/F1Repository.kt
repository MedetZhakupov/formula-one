package app.gridline.shared.domain

/**
 * Provider-agnostic access to Formula 1 data. The UI and view models only know this interface,
 * so the backing data source (Jolpica-F1, OpenF1, an own backend...) can be swapped in the DI module.
 *
 * [season] is either a four-digit year or [CURRENT_SEASON].
 * All functions throw on failure when no cached value can be served.
 */
interface F1Repository {
    suspend fun calendar(season: String = CURRENT_SEASON, forceRefresh: Boolean = false): Loaded<List<Race>>

    /** Results of one round. [RaceWithResults.results] is empty if the race has not been run yet. */
    suspend fun raceResults(season: String, round: Int, forceRefresh: Boolean = false): Loaded<RaceWithResults>

    suspend fun driverStandings(season: String = CURRENT_SEASON, forceRefresh: Boolean = false): Loaded<Standings<DriverStanding>>

    suspend fun constructorStandings(season: String = CURRENT_SEASON, forceRefresh: Boolean = false): Loaded<Standings<ConstructorStanding>>

    companion object {
        const val CURRENT_SEASON = "current"
    }
}
