package app.formulaone.ui.results

import app.formulaone.shared.domain.F1Repository
import app.formulaone.shared.domain.RaceWithResults
import app.formulaone.ui.common.LoadableViewModel

class RaceResultsViewModel(season: String, round: Int, repository: F1Repository) :
    LoadableViewModel<RaceWithResults>({ force -> repository.raceResults(season, round, forceRefresh = force) })
