package app.gridline.ui.standings

import app.gridline.shared.domain.ConstructorStanding
import app.gridline.shared.domain.DriverStanding
import app.gridline.shared.domain.F1Repository
import app.gridline.shared.domain.Standings
import app.gridline.ui.common.LoadableViewModel

class DriverStandingsViewModel(repository: F1Repository) :
    LoadableViewModel<Standings<DriverStanding>>({ force -> repository.driverStandings(forceRefresh = force) })

class ConstructorStandingsViewModel(repository: F1Repository) :
    LoadableViewModel<Standings<ConstructorStanding>>({ force -> repository.constructorStandings(forceRefresh = force) })
