package app.gridline.ui.standings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.gridline.shared.domain.ConstructorStanding
import app.gridline.shared.domain.DriverStanding
import app.gridline.shared.domain.RevealKeys
import app.gridline.shared.domain.Standings
import app.gridline.ui.common.UiState
import app.gridline.shared.domain.UserPreferences
import app.gridline.ui.common.EmptyView
import app.gridline.ui.common.SpoilerCover
import app.gridline.ui.common.StateContent
import app.gridline.ui.components.GridlineIcons
import app.gridline.ui.components.IconAction
import app.gridline.ui.components.PointsBar
import app.gridline.ui.components.PositionBadge
import app.gridline.ui.components.ScreenHeader
import app.gridline.ui.components.SegmentedTabs
import app.gridline.ui.components.TeamBar
import app.gridline.ui.components.staggeredEntrance
import app.gridline.ui.results.formatPoints
import app.gridline.ui.theme.Gridline
import app.gridline.ui.theme.Shapes
import app.gridline.ui.theme.Spacing
import app.gridline.ui.theme.teamColor
import org.koin.compose.koinInject

@Composable
fun StandingsScreen(
    drivers: DriverStandingsViewModel,
    constructors: ConstructorStandingsViewModel,
    modifier: Modifier = Modifier,
    onAbout: () -> Unit = {},
    prefs: UserPreferences = koinInject(),
) {
    val spoilerSafe by prefs.spoilerSafe.collectAsState()
    val revealed by prefs.revealed.collectAsState()
    var tab by rememberSaveable { mutableIntStateOf(0) }
    val driverState by drivers.state.collectAsState()
    val constructorState by constructors.state.collectAsState()
    Column(modifier) {
        Column(Modifier.padding(horizontal = Spacing.lg), verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
            val round = ((if (tab == 0) driverState else constructorState) as? UiState.Content<*>)?.value as? Standings<*>
            ScreenHeader(
                title = "Standings",
                subtitle = round?.let { "${it.season} season · after round ${it.round}" },
                actions = { IconAction(GridlineIcons.Info, "About & settings", onAbout) },
            )
            SegmentedTabs(listOf("Drivers", "Constructors"), tab, { tab = it })
        }
        if (tab == 0) {
            StateContent(driverState, drivers::retry, drivers::refresh) { table ->
                Guarded(table.season, table.round, table.rows.isEmpty(), spoilerSafe, revealed, prefs) { DriverList(table.rows) }
            }
        } else {
            StateContent(constructorState, constructors::retry, constructors::refresh) { table ->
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
        isEmpty -> EmptyView("No standings yet.", icon = GridlineIcons.Trophy)
        spoilerSafe && key !in revealed -> Column(Modifier.padding(Spacing.lg)) {
            SpoilerCover(
                "Standings after round $round are hidden because they reveal the latest result.",
                onReveal = { prefs.reveal(key) },
            )
        }
        else -> content()
    }
}

@Composable
internal fun DriverList(list: List<DriverStanding>) {
    val leader = list.firstOrNull()?.points ?: 0.0
    StandingsList(list.size, { list[it].driver.id }) { i ->
        val s = list[i]
        StandingRow(
            position = s.position,
            title = s.driver.fullName,
            subtitle = s.constructors.joinToString(" / ") { it.name },
            colorKey = s.constructors.lastOrNull()?.id ?: s.driver.id,
            points = s.points,
            wins = s.wins,
            fraction = if (leader > 0) (s.points / leader).toFloat() else 0f,
        )
    }
}

@Composable
internal fun ConstructorList(list: List<ConstructorStanding>) {
    val leader = list.firstOrNull()?.points ?: 0.0
    StandingsList(list.size, { list[it].constructor.id }) { i ->
        val s = list[i]
        StandingRow(
            position = s.position,
            title = s.constructor.name,
            subtitle = s.constructor.nationality,
            colorKey = s.constructor.id,
            points = s.points,
            wins = s.wins,
            fraction = if (leader > 0) (s.points / leader).toFloat() else 0f,
        )
    }
}

@Composable
private fun StandingsList(count: Int, key: (Int) -> Any, row: @Composable (Int) -> Unit) {
    val seen = remember { HashSet<Any>() }
    LazyColumn(contentPadding = PaddingValues(horizontal = Spacing.lg, vertical = Spacing.sm)) {
        itemsIndexed(List(count) { it }, key = { _, i -> key(i) }) { _, i ->
            Column(
                Modifier.animateItem().staggeredEntrance(i, seen, key(i))
                    .clip(Shapes.grouped(i, count)).background(Gridline.colors.surface),
            ) {
                row(i)
                if (i < count - 1) HorizontalDivider(Modifier.padding(start = Spacing.lg), color = Gridline.colors.hairline)
            }
        }
    }
}

@Composable
private fun StandingRow(
    position: Int,
    title: String,
    subtitle: String,
    colorKey: String,
    points: Double,
    wins: Int,
    fraction: Float,
) {
    val colors = Gridline.colors
    val team = teamColor(colorKey)
    Row(
        Modifier.fillMaxWidth().heightIn(min = 68.dp).padding(horizontal = Spacing.md, vertical = Spacing.sm),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.md),
    ) {
        Column(Modifier.width(36.dp), horizontalAlignment = Alignment.CenterHorizontally) { PositionBadge(position.toString()) }
        TeamBar(team, Modifier.height(40.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = Gridline.type.bodyStrong, color = colors.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(subtitle, style = Gridline.type.bodySmall, color = colors.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            PointsBar(fraction, team, Modifier.padding(top = 2.dp))
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(formatPoints(points), style = Gridline.type.numberLarge, color = colors.textPrimary, maxLines = 1)
            Text(
                if (wins == 1) "1 win" else "$wins wins",
                style = Gridline.type.caption, color = if (wins > 0) colors.accent else colors.textTertiary,
            )
        }
    }
}
