package app.gridline.ui.standings

import app.gridline.shared.domain.ConstructorStanding
import app.gridline.shared.domain.DriverStanding
import app.gridline.shared.domain.F1Repository
import app.gridline.ui.common.LoadableViewModel

class DriverStandingsViewModel(repository: F1Repository) :
    LoadableViewModel<List<DriverStanding>>({ force -> repository.driverStandings(forceRefresh = force) })

class ConstructorStandingsViewModel(repository: F1Repository) :
    LoadableViewModel<List<ConstructorStanding>>({ force -> repository.constructorStandings(forceRefresh = force) })
