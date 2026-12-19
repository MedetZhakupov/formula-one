package app.formulaone.shared.data

import app.formulaone.shared.data.cache.CacheEntry
import app.formulaone.shared.data.cache.SettingsCacheStore
import com.russhwolf.settings.MapSettings
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class SettingsCacheStoreTest {
    @Test
    fun roundTripsEntries() {
        val store = SettingsCacheStore(MapSettings())
        assertNull(store.get("k"))
        store.put("k", CacheEntry("payload", 42L))
        assertEquals(CacheEntry("payload", 42L), store.get("k"))
    }
}
