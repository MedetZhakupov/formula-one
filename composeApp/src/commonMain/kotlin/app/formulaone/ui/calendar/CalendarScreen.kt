package app.formulaone.ui.calendar

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.unit.dp
import app.formulaone.shared.domain.Race
import app.formulaone.ui.common.EmptyView
import app.formulaone.ui.common.StateContent
import kotlin.time.Clock

@Composable
fun CalendarScreen(viewModel: CalendarViewModel, onRaceClick: (Race) -> Unit, modifier: Modifier = Modifier) {
    val state by viewModel.state.collectAsState()
    StateContent(state, viewModel::retry, viewModel::refresh, modifier) { races ->
        if (races.isEmpty()) EmptyView("No races scheduled yet.")
        else CalendarList(races, onRaceClick)
    }
}

@Composable
internal fun CalendarList(races: List<Race>, onRaceClick: (Race) -> Unit) {
    val now = remember { Clock.System.now() }
    val next = remember(races) { nextRace(races, now) }
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Text(
                "${races.first().season} season",
                style = MaterialTheme.typography.headlineSmall,
            )
            if (next == null) {
                Text(
                    "Season complete — ${races.size} races. Tap a race for its results.",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
        }
        items(races, key = { it.round }) { race ->
            RaceCard(
                race = race,
                isNext = race.round == next?.round,
                isFinished = race.isFinished(now),
                countdown = if (race.round == next?.round) countdownLabel(race, now) else null,
                onClick = { onRaceClick(race) },
            )
        }
    }
}

@Composable
private fun RaceCard(race: Race, isNext: Boolean, isFinished: Boolean, countdown: String?, onClick: () -> Unit) {
    val colors = if (isNext) {
        CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    } else {
        CardDefaults.cardColors()
    }
    Card(
        colors = colors,
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).let { if (isFinished) it.alpha(0.8f) else it },
    ) {
        Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Column(Modifier.width(44.dp)) {
                Text("R${race.round}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                Text(formatDay(race.date), style = MaterialTheme.typography.labelSmall)
            }
            Column(Modifier.weight(1f)) {
                if (isNext) {
                    Text(
                        "NEXT RACE · $countdown",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                }
                Text(race.name, style = MaterialTheme.typography.titleMedium)
                Text(
                    "${race.circuit.locality}, ${race.circuit.country}",
                    style = MaterialTheme.typography.bodyMedium,
                )
                if (!isFinished) {
                    Text(formatLocalStart(race), style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}
