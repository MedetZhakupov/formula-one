package app.gridline.ui.calendar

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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.unit.dp
import app.gridline.shared.domain.Race
import app.gridline.ui.common.EmptyView
import app.gridline.ui.common.StateContent
import app.gridline.shared.domain.Session
import app.gridline.ui.common.systemUses24HourClock
import kotlinx.coroutines.delay
import kotlin.time.Clock
import kotlin.time.Instant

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
    var now by remember { mutableStateOf(Clock.System.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(30_000)
            now = Clock.System.now()
        }
    }
    val use24h = remember { systemUses24HourClock() }
    val upcoming = remember(races, now) { nextSession(races, now) }
    val next = upcoming?.race ?: remember(races, now) { nextRace(races, now) }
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
        if (upcoming != null) {
            item { NextUpCard(upcoming, now, use24h) }
        }
        items(races, key = { it.round }) { race ->
            RaceCard(
                race = race,
                isNext = race.round == next?.round,
                isFinished = race.isFinished(now),
                use24h = use24h,
                now = now,
                onClick = { onRaceClick(race) },
            )
        }
    }
}

/** The single most useful thing on the home screen: what happens next, when (local time), and how soon. */
@Composable
private fun NextUpCard(upcoming: UpcomingSession, now: Instant, use24h: Boolean) {
    val (race, session) = upcoming
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                "NEXT UP · ${countdownTo(session.startUtc, now)}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimary,
            )
            Text(session.type.label, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onPrimary)
            Text(race.name, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onPrimary)
            Text(
                formatLocal(session.startUtc, use24h),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onPrimary,
            )
        }
    }
}

@Composable
private fun RaceCard(race: Race, isNext: Boolean, isFinished: Boolean, use24h: Boolean, now: Instant, onClick: () -> Unit) {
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
                        "THIS WEEKEND'S SCHEDULE",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                }
                Text(race.name, style = MaterialTheme.typography.titleMedium)
                Text(
                    "${race.circuit.locality}, ${race.circuit.country}",
                    style = MaterialTheme.typography.bodyMedium,
                )
                if (isNext && race.sessions.isNotEmpty()) {
                    SessionList(race.sessions, now, use24h)
                } else if (!isFinished) {
                    Text(formatLocalStart(race, use24h), style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
private fun SessionList(sessions: List<Session>, now: Instant, use24h: Boolean) {
    Column(Modifier.padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        sessions.forEach { session ->
            val over = session.endsAt() <= now
            Row(Modifier.fillMaxWidth().let { if (over) it.alpha(0.5f) else it }, horizontalArrangement = Arrangement.SpaceBetween) {
                Text(session.type.label, style = MaterialTheme.typography.bodySmall)
                Text(formatLocal(session.startUtc, use24h), style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
