package app.gridline.ui.calendar

import app.gridline.shared.domain.F1Repository
import app.gridline.shared.domain.Race
import app.gridline.ui.common.LoadableViewModel

class CalendarViewModel(repository: F1Repository) :
    LoadableViewModel<List<Race>>({ force -> repository.calendar(forceRefresh = force) })
