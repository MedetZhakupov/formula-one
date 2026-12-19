package app.formulaone.shared.data.cache

import com.russhwolf.settings.Settings

data class CacheEntry(val payload: String, val storedAtEpochMs: Long)

/** Minimal key-value store for raw response payloads. */
interface CacheStore {
    fun get(key: String): CacheEntry?
    fun put(key: String, entry: CacheEntry)
}

class InMemoryCacheStore : CacheStore {
    private val map = HashMap<String, CacheEntry>()
    override fun get(key: String) = map[key]
    override fun put(key: String, entry: CacheEntry) {
        map[key] = entry
    }
}

/** Survives app restarts (SharedPreferences on Android, NSUserDefaults on iOS), enabling offline use. */
class SettingsCacheStore(private val settings: Settings) : CacheStore {
    override fun get(key: String): CacheEntry? {
        val payload = settings.getStringOrNull("$PREFIX$key") ?: return null
        val storedAt = settings.getLongOrNull("$PREFIX$key.at") ?: return null
        return CacheEntry(payload, storedAt)
    }

    override fun put(key: String, entry: CacheEntry) {
        settings.putString("$PREFIX$key", entry.payload)
        settings.putLong("$PREFIX$key.at", entry.storedAtEpochMs)
    }

    private companion object {
        const val PREFIX = "f1cache."
    }
}
