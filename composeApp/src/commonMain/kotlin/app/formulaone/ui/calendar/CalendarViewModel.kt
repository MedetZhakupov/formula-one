package app.formulaone.ui.calendar

import app.formulaone.shared.domain.F1Repository
import app.formulaone.shared.domain.Race
import app.formulaone.ui.common.LoadableViewModel

class CalendarViewModel(repository: F1Repository) :
    LoadableViewModel<List<Race>>({ force -> repository.calendar(forceRefresh = force) })
