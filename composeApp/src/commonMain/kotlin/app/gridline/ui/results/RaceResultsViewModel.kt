package app.gridline.ui.results

import app.gridline.shared.domain.F1Repository
import app.gridline.shared.domain.RaceWithResults
import app.gridline.ui.common.LoadableViewModel

class RaceResultsViewModel(season: String, round: Int, repository: F1Repository) :
    LoadableViewModel<RaceWithResults>({ force -> repository.raceResults(season, round, forceRefresh = force) })
