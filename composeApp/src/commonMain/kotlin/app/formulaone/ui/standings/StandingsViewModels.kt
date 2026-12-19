package app.formulaone.ui.standings

import app.formulaone.shared.domain.ConstructorStanding
import app.formulaone.shared.domain.DriverStanding
import app.formulaone.shared.domain.F1Repository
import app.formulaone.ui.common.LoadableViewModel

class DriverStandingsViewModel(repository: F1Repository) :
    LoadableViewModel<List<DriverStanding>>({ force -> repository.driverStandings(forceRefresh = force) })

class ConstructorStandingsViewModel(repository: F1Repository) :
    LoadableViewModel<List<ConstructorStanding>>({ force -> repository.constructorStandings(forceRefresh = force) })
