package app.gridline.ui.standings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.gridline.shared.domain.ConstructorStanding
import app.gridline.shared.domain.DriverStanding
import app.gridline.ui.common.EmptyView
import app.gridline.shared.domain.RevealKeys
import app.gridline.shared.domain.UserPreferences
import app.gridline.ui.common.SpoilerCover
import app.gridline.ui.common.StateContent
import org.koin.compose.koinInject
import app.gridline.ui.results.formatPoints
import app.gridline.ui.theme.teamColor

@Composable
fun StandingsScreen(
    drivers: DriverStandingsViewModel,
    constructors: ConstructorStandingsViewModel,
    modifier: Modifier = Modifier,
    prefs: UserPreferences = koinInject(),
) {
    val spoilerSafe by prefs.spoilerSafe.collectAsState()
    val revealed by prefs.revealed.collectAsState()
    var tab by rememberSaveable { mutableIntStateOf(0) }
    Column(modifier) {
        PrimaryTabRow(selectedTabIndex = tab) {
            Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Drivers") })
            Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Constructors") })
        }
        if (tab == 0) {
            val state by drivers.state.collectAsState()
            StateContent(state, drivers::retry, drivers::refresh) { table ->
                Guarded(table.season, table.round, table.rows.isEmpty(), spoilerSafe, revealed, prefs) { DriverList(table.rows) }
            }
        } else {
            val state by constructors.state.collectAsState()
            StateContent(state, constructors::retry, constructors::refresh) { table ->
                Guarded(table.season, table.round, table.rows.isEmpty(), spoilerSafe, revealed, prefs) { ConstructorList(table.rows) }
            }
        }
    }
}

/** Standings reflect the latest race result, so they are covered in spoiler-safe mode until revealed. */
@Composable
private fun Guarded(
    season: String,
    round: Int,
    isEmpty: Boolean,
    spoilerSafe: Boolean,
    revealed: Set<String>,
    prefs: UserPreferences,
    content: @Composable () -> Unit,
) {
    val key = RevealKeys.standings(season, round)
    when {
        isEmpty -> EmptyView("No standings yet.")
        spoilerSafe && key !in revealed -> SpoilerCover(
            "Standings after round $round are hidden because they reveal the latest result.",
            onReveal = { prefs.reveal(key) },
        )
        else -> content()
    }
}

@Composable
internal fun DriverList(list: List<DriverStanding>) {
    LazyColumn {
        items(list, key = { it.driver.id }) { s ->
            StandingRow(
                position = s.position,
                title = s.driver.fullName,
                subtitle = s.constructors.joinToString(" / ") { it.name },
                colorKey = s.constructors.lastOrNull()?.id ?: s.driver.id,
                points = s.points,
                wins = s.wins,
            )
            HorizontalDivider()
        }
    }
}

@Composable
internal fun ConstructorList(list: List<ConstructorStanding>) {
    LazyColumn {
        items(list, key = { it.constructor.id }) { s ->
            StandingRow(
                position = s.position,
                title = s.constructor.name,
                subtitle = s.constructor.nationality,
                colorKey = s.constructor.id,
                points = s.points,
                wins = s.wins,
            )
            HorizontalDivider()
        }
    }
}

@Composable
private fun StandingRow(position: Int, title: String, subtitle: String, colorKey: String, points: Double, wins: Int) {
    Row(
        Modifier.fillMaxWidth().height(60.dp).padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            position.toString(),
            modifier = Modifier.width(28.dp),
            textAlign = TextAlign.End,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
        )
        Box(Modifier.width(4.dp).fillMaxHeight(0.6f).background(teamColor(colorKey)))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            Text(subtitle, style = MaterialTheme.typography.bodySmall)
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(
                "${formatPoints(points)} pts",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(if (wins == 1) "1 win" else "$wins wins", style = MaterialTheme.typography.bodySmall)
        }
    }
}
