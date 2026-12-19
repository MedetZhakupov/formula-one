package app.gridline.shared.data

import app.gridline.shared.domain.UserPreferences
import com.russhwolf.settings.Settings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** [UserPreferences] persisted with multiplatform-settings (SharedPreferences / NSUserDefaults). */
class SettingsUserPreferences(private val settings: Settings) : UserPreferences {
    private val _spoilerSafe = MutableStateFlow(settings.getBoolean(KEY_SPOILER_SAFE, true))
    override val spoilerSafe: StateFlow<Boolean> = _spoilerSafe.asStateFlow()

    // Insertion-ordered so the oldest entries can be dropped when the list grows.
    private val _revealed = MutableStateFlow(
        settings.getString(KEY_REVEALED, "").split(SEPARATOR).filter { it.isNotBlank() }.toCollection(LinkedHashSet()) as Set<String>,
    )
    override val revealed: StateFlow<Set<String>> = _revealed.asStateFlow()

    override fun setSpoilerSafe(enabled: Boolean) {
        settings.putBoolean(KEY_SPOILER_SAFE, enabled)
        _spoilerSafe.value = enabled
    }

    override fun reveal(key: String) = updateRevealed { LinkedHashSet(it).apply { add(key) }.toList().takeLast(MAX_REVEALED).toSet() }

    override fun hide(key: String) = updateRevealed { it - key }

    private fun updateRevealed(change: (Set<String>) -> Set<String>) {
        val next = change(_revealed.value)
        settings.putString(KEY_REVEALED, next.joinToString(SEPARATOR))
        _revealed.value = next
    }

    private companion object {
        const val KEY_SPOILER_SAFE = "prefs.spoilerSafe"
        const val KEY_REVEALED = "prefs.revealed"
        const val SEPARATOR = ","
        const val MAX_REVEALED = 100
    }
}
