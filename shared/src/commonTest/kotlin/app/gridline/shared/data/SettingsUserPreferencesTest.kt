package app.gridline.shared.data

import app.gridline.shared.domain.RevealKeys
import com.russhwolf.settings.MapSettings
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SettingsUserPreferencesTest {
    private val settings = MapSettings()

    @Test
    fun spoilerSafeIsOnByDefaultAndPersists() {
        val prefs = SettingsUserPreferences(settings)
        assertTrue(prefs.spoilerSafe.value)
        prefs.setSpoilerSafe(false)
        assertFalse(prefs.spoilerSafe.value)
        assertFalse(SettingsUserPreferences(settings).spoilerSafe.value)
    }

    @Test
    fun revealAndHideRoundTrip() {
        val prefs = SettingsUserPreferences(settings)
        val key = RevealKeys.raceResults("2026", 3)
        prefs.reveal(key)
        assertTrue(key in prefs.revealed.value)
        assertTrue(key in SettingsUserPreferences(settings).revealed.value)
        prefs.hide(key)
        assertFalse(key in prefs.revealed.value)
        assertEquals(emptySet(), SettingsUserPreferences(settings).revealed.value)
    }

    @Test
    fun revealedListKeepsOnlyMostRecentEntries() {
        val prefs = SettingsUserPreferences(settings)
        repeat(130) { prefs.reveal("race:2026:$it") }
        assertEquals(100, prefs.revealed.value.size)
        assertFalse("race:2026:0" in prefs.revealed.value)
        assertTrue("race:2026:129" in prefs.revealed.value)
    }

    @Test
    fun standingsRevealKeyChangesWithRound() {
        assertTrue(RevealKeys.standings("2026", 4) != RevealKeys.standings("2026", 5))
    }
}
