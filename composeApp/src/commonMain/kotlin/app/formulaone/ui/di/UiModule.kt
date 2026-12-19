package app.formulaone.ui.di

import app.formulaone.shared.di.sharedModule
import app.formulaone.ui.calendar.CalendarViewModel
import app.formulaone.ui.results.RaceResultsViewModel
import app.formulaone.ui.standings.ConstructorStandingsViewModel
import app.formulaone.ui.standings.DriverStandingsViewModel
import org.koin.core.KoinApplication
import org.koin.core.context.startKoin
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val uiModule = module {
    viewModel { CalendarViewModel(get()) }
    viewModel { DriverStandingsViewModel(get()) }
    viewModel { ConstructorStandingsViewModel(get()) }
    viewModel { params -> RaceResultsViewModel(season = params.get(), round = params.get(), repository = get()) }
}

/** Starts Koin once with all app modules. Safe to call from platform entry points. */
fun initKoin(configure: KoinApplication.() -> Unit = {}) {
    if (org.koin.mp.KoinPlatformTools.defaultContext().getOrNull() != null) return
    startKoin {
        configure()
        modules(sharedModule, uiModule)
    }
}
