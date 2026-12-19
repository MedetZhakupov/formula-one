package app.gridline.shared.domain

import kotlinx.coroutines.flow.StateFlow

/**
 * Local user settings. Spoiler-safe mode is on by default: results and standings stay hidden
 * until the user reveals them, per race / per standings round.
 */
interface UserPreferences {
    val spoilerSafe: StateFlow<Boolean>

    /** Keys of the items the user has chosen to reveal; see [RevealKeys]. */
    val revealed: StateFlow<Set<String>>

    fun setSpoilerSafe(enabled: Boolean)
    fun reveal(key: String)
    fun hide(key: String)
}

object RevealKeys {
    fun raceResults(season: String, round: Int) = "race:$season:$round"

    /** Standings change after every race, so a reveal only lasts until the next round's standings. */
    fun standings(season: String, round: Int) = "standings:$season:$round"
}
