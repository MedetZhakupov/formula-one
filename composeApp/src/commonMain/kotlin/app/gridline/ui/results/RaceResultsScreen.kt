package app.gridline.ui.results

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.gridline.shared.domain.RaceResult
import app.gridline.shared.domain.RaceWithResults
import app.gridline.ui.calendar.formatDay
import app.gridline.ui.common.EmptyView
import app.gridline.shared.domain.RevealKeys
import app.gridline.shared.domain.UserPreferences
import app.gridline.ui.common.SpoilerCover
import app.gridline.ui.common.StateContent
import org.koin.compose.koinInject
import app.gridline.ui.theme.teamColor

@Composable
fun RaceResultsScreen(
    viewModel: RaceResultsViewModel,
    modifier: Modifier = Modifier,
    prefs: UserPreferences = koinInject(),
) {
    val state by viewModel.state.collectAsState()
    val spoilerSafe by prefs.spoilerSafe.collectAsState()
    val revealed by prefs.revealed.collectAsState()
    StateContent(state, viewModel::retry, viewModel::refresh, modifier) { data ->
        val key = RevealKeys.raceResults(data.race.season, data.race.round)
        val hidden = spoilerSafe && key !in revealed && data.results.isNotEmpty()
        ResultsList(
            data = data,
            hidden = hidden,
            canHideAgain = spoilerSafe && key in revealed,
            onReveal = { prefs.reveal(key) },
            onHide = { prefs.hide(key) },
        )
    }
}

@Composable
internal fun ResultsList(
    data: RaceWithResults,
    hidden: Boolean = false,
    canHideAgain: Boolean = false,
    onReveal: () -> Unit = {},
    onHide: () -> Unit = {},
) {
    LazyColumn(contentPadding = PaddingValues(vertical = 8.dp)) {
        item {
            Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                Text(data.race.name, style = MaterialTheme.typography.headlineSmall)
                Text(
                    "${data.race.circuit.name} · ${formatDay(data.race.date)} ${data.race.season}",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
        if (hidden) {
            item {
                SpoilerCover(
                    "The result of this race is hidden so it can't be spoiled.",
                    onReveal = onReveal,
                )
            }
        } else if (data.results.isEmpty()) {
            item { EmptyView("No results yet. They appear after the race has finished.", Modifier.height(240.dp)) }
        } else {
            if (canHideAgain) {
                item { TextButton(onClick = onHide, modifier = Modifier.padding(horizontal = 8.dp)) { Text("Hide results again") } }
            }
            items(data.results, key = { it.driver.id }) { result ->
                ResultRow(result)
                HorizontalDivider()
            }
        }
    }
}

@Composable
private fun ResultRow(result: RaceResult) {
    Row(
        Modifier.fillMaxWidth().height(60.dp).padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            result.positionText,
            modifier = Modifier.width(28.dp),
            textAlign = TextAlign.End,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
        )
        Box(Modifier.width(4.dp).fillMaxHeight(0.6f).background(teamColor(result.constructor.id)))
        Column(Modifier.weight(1f)) {
            Text(result.driver.fullName, style = MaterialTheme.typography.bodyLarge)
            val grid = if (result.grid > 0) "Grid ${result.grid}" else "Pit lane"
            val fastest = if (result.fastestLapRank == 1) " · Fastest lap" else ""
            Text("${result.constructor.name} · $grid$fastest", style = MaterialTheme.typography.bodySmall)
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(result.time ?: result.status, style = MaterialTheme.typography.bodyMedium)
            Text(
                "${formatPoints(result.points)} pts",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

/** 25.0 → "25", 12.5 → "12.5". */
internal fun formatPoints(points: Double): String =
    if (points % 1.0 == 0.0) points.toLong().toString() else points.toString()
