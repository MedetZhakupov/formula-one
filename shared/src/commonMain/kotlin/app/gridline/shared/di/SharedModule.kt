package app.gridline.shared.di

import app.gridline.shared.data.JolpicaF1Repository
import app.gridline.shared.data.cache.CacheStore
import app.gridline.shared.data.cache.SettingsCacheStore
import app.gridline.shared.data.remote.JolpicaApi
import app.gridline.shared.data.remote.createJolpicaHttpClient
import app.gridline.shared.domain.F1Repository
import app.gridline.shared.domain.UserPreferences
import app.gridline.shared.data.SettingsUserPreferences
import com.russhwolf.settings.Settings
import org.koin.dsl.module

/** Data-layer bindings. To swap provider, bind a different [F1Repository] here. */
val sharedModule = module {
    single { createJolpicaHttpClient() }
    single { JolpicaApi(get()) }
    single<CacheStore> { SettingsCacheStore(Settings()) }
    single<UserPreferences> { SettingsUserPreferences(Settings()) }
    single<F1Repository> { JolpicaF1Repository(api = get(), cache = get()) }
}
