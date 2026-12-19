package app.gridline.ui.preview

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.gridline.ui.about.AboutContent
import app.gridline.ui.calendar.CalendarList
import app.gridline.ui.common.ErrorView
import app.gridline.ui.common.ListSkeletonForCalendar
import app.gridline.ui.components.GridlineCard
import app.gridline.ui.components.SegmentedTabs
import app.gridline.ui.results.ResultsList
import app.gridline.ui.standings.DriverList
import app.gridline.ui.theme.Gridline
import app.gridline.ui.theme.GridlineTheme
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.material3.Text

@Composable
private fun PreviewHost(dark: Boolean, content: @Composable () -> Unit) {
    GridlineTheme(darkTheme = dark) { Surface(color = Gridline.colors.background) { content() } }
}

@Preview @Composable private fun CalendarDark() = PreviewHost(true) { CalendarList(SampleData.races, {}, nowOverride = SampleData.now) }
@Preview @Composable private fun CalendarLight() = PreviewHost(false) { CalendarList(SampleData.races, {}, nowOverride = SampleData.now) }
@Preview @Composable private fun ResultsDark() = PreviewHost(true) { ResultsList(SampleData.raceWithResults) }
@Preview @Composable private fun ResultsLight() = PreviewHost(false) { ResultsList(SampleData.raceWithResults) }
@Preview @Composable private fun SpoilerDark() = PreviewHost(true) { ResultsList(SampleData.raceWithResults, hidden = true) }
@Preview @Composable private fun DriversDark() = PreviewHost(true) { DriverList(SampleData.driverStandings) }
@Preview @Composable private fun DriversLight() = PreviewHost(false) { DriverList(SampleData.driverStandings) }
@Preview @Composable private fun AboutDark() = PreviewHost(true) { AboutContent(true, {}) }
@Preview @Composable private fun LoadingDark() = PreviewHost(true) { ListSkeletonForCalendar() }
@Preview @Composable private fun ErrorLight() = PreviewHost(false) { ErrorView("Couldn't load data. Check your connection and try again.", {}) }
@Preview @Composable private fun ComponentsDark() = PreviewHost(true) {
    Column(Modifier.padding(16.dp)) {
        SegmentedTabs(listOf("Drivers", "Constructors"), 0, {})
        GridlineCard(Modifier.padding(top = 12.dp)) { Text("Card", color = Gridline.colors.textPrimary) }
    }
}
