package app.formulaone.shared.di

import app.formulaone.shared.data.JolpicaF1Repository
import app.formulaone.shared.data.cache.CacheStore
import app.formulaone.shared.data.cache.SettingsCacheStore
import app.formulaone.shared.data.remote.JolpicaApi
import app.formulaone.shared.data.remote.createJolpicaHttpClient
import app.formulaone.shared.domain.F1Repository
import com.russhwolf.settings.Settings
import org.koin.dsl.module

/** Data-layer bindings. To swap provider, bind a different [F1Repository] here. */
val sharedModule = module {
    single { createJolpicaHttpClient() }
    single { JolpicaApi(get()) }
    single<CacheStore> { SettingsCacheStore(Settings()) }
    single<F1Repository> { JolpicaF1Repository(api = get(), cache = get()) }
}
