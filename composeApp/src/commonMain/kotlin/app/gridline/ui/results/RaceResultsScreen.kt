package app.gridline.ui.results

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import app.gridline.shared.domain.RaceResult
import app.gridline.shared.domain.RaceWithResults
import app.gridline.shared.domain.RevealKeys
import app.gridline.shared.domain.UserPreferences
import app.gridline.ui.calendar.formatDay
import app.gridline.ui.common.EmptyView
import app.gridline.ui.common.SpoilerCover
import app.gridline.ui.common.StateContent
import app.gridline.ui.components.GridlineCard
import app.gridline.ui.components.GridlineIcons
import app.gridline.ui.components.Pill
import app.gridline.ui.components.PositionBadge
import app.gridline.ui.components.PositionDelta
import app.gridline.ui.components.ScreenHeader
import app.gridline.ui.components.SectionHeader
import app.gridline.ui.components.TeamBar
import app.gridline.ui.components.TextAction
import app.gridline.ui.components.staggeredEntrance
import app.gridline.ui.theme.Gridline
import app.gridline.ui.theme.Shapes
import app.gridline.ui.theme.Spacing
import app.gridline.ui.theme.readableOn
import app.gridline.ui.theme.teamColor
import org.koin.compose.koinInject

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
    val seen = remember { HashSet<Any>() }
    val podium = remember(data) { data.results.filter { it.positionText.toIntOrNull() in 1..3 }.sortedBy { it.position } }
    val rest = remember(data) { data.results }
    LazyColumn(
        contentPadding = PaddingValues(horizontal = Spacing.lg, vertical = Spacing.sm),
    ) {
        item(key = "header") {
            Column(Modifier.padding(bottom = Spacing.lg)) {
            ScreenHeader(
                title = data.race.name,
                subtitle = "${data.race.circuit.name} · ${formatDay(data.race.date)} ${data.race.season}",
            )
            Pill("ROUND ${data.race.round}", Modifier.padding(top = Spacing.sm))
            }
        }
        if (hidden) {
            item(key = "cover") {
                SpoilerCover("The result of this race is hidden so it can't be spoiled.", onReveal = onReveal)
            }
        } else if (data.results.isEmpty()) {
            item(key = "empty") {
                EmptyView("No results yet. They appear after the race has finished.", Modifier.height(320.dp))
            }
        } else {
            if (podium.size == 3) {
                item(key = "podium") { Box(Modifier.padding(bottom = Spacing.lg)) { Podium(podium) } }
            }
            item(key = "classification") {
                Box(Modifier.padding(bottom = Spacing.sm)) {
                    SectionHeader("Classification") {
                        if (canHideAgain) TextAction("Hide results", onHide, icon = GridlineIcons.EyeOff)
                    }
                }
            }
            itemsIndexed(rest, key = { _, r -> r.driver.id }) { index, result ->
                Column(
                    Modifier.animateItem().staggeredEntrance(index, seen, result.driver.id)
                        .clip(Shapes.grouped(index, rest.size)).background(Gridline.colors.surface),
                ) {
                    ResultRow(result)
                    if (index < rest.lastIndex) HorizontalDivider(Modifier.padding(start = Spacing.lg), color = Gridline.colors.hairline)
                }
            }
        }
    }
}

/** Places gained (positive) or lost (negative) between grid and finish; null for non-finishers or pit-lane starts. */
internal fun positionDelta(result: RaceResult): Int? {
    val finish = result.positionText.toIntOrNull() ?: return null
    if (result.grid <= 0) return null
    return result.grid - finish
}

@Composable
private fun ResultRow(result: RaceResult) {
    val colors = Gridline.colors
    val classified = result.positionText.toIntOrNull() != null
    Row(
        Modifier.fillMaxWidth().heightIn(min = 64.dp).padding(horizontal = Spacing.md, vertical = Spacing.sm),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.md),
    ) {
        Column(Modifier.width(36.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
            PositionBadge(result.positionText)
            positionDelta(result)?.let { PositionDelta(it) }
        }
        TeamBar(teamColor(result.constructor.id), Modifier.height(36.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(driverName(result), style = Gridline.type.bodyStrong, color = colors.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                val grid = if (result.grid > 0) "Grid ${result.grid}" else "Pit lane"
                Text(
                    "${result.constructor.name} · $grid", style = Gridline.type.bodySmall, color = colors.textSecondary,
                    maxLines = 1, overflow = TextOverflow.Ellipsis,
                )
            }
            if (result.fastestLapRank == 1) {
                Text("● Fastest lap", style = Gridline.type.label, color = colors.fastestLap)
            }
        }
        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                result.time ?: result.status, style = Gridline.type.numberSmall,
                color = if (classified) colors.textPrimary else colors.textTertiary, maxLines = 1,
            )
            Text(
                "${formatPoints(result.points)} pts", style = Gridline.type.numberSmall,
                color = if (result.points > 0) colors.accent else colors.textTertiary,
            )
        }
    }
}

private fun driverName(result: RaceResult): AnnotatedString = buildAnnotatedString {
    append(result.driver.givenName + " ")
    withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(result.driver.familyName) }
}

/** Top three as pedestals (2-1-3 like a real podium) in team colours; the bars rise in on first show. */
@Composable
private fun Podium(top: List<RaceResult>) {
    val order = listOf(top[1], top[0], top[2])
    val heights = listOf(92.dp, 124.dp, 72.dp)
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Spacing.sm), verticalAlignment = Alignment.Bottom) {
        order.forEachIndexed { i, r -> PodiumStep(r, heights[i], Modifier.weight(1f), delayMs = if (r.position == 1) 150 else 0) }
    }
}

@Composable
private fun PodiumStep(result: RaceResult, height: androidx.compose.ui.unit.Dp, modifier: Modifier, delayMs: Int) {
    val colors = Gridline.colors
    val team = teamColor(result.constructor.id)
    val rise = remember { Animatable(0f) }
    LaunchedEffect(Unit) { rise.animateTo(1f, tween(650, delayMillis = delayMs, easing = app.gridline.ui.theme.Motion.Decelerate)) }
    val medal = when (result.position) { 1 -> colors.gold; 2 -> colors.silver; else -> colors.bronze }
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            result.driver.familyName, style = Gridline.type.bodyStrong, color = colors.textPrimary,
            maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center,
        )
        Text(
            result.constructor.name, style = Gridline.type.caption, color = colors.textSecondary,
            maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center,
            modifier = Modifier.padding(bottom = Spacing.sm),
        )
        Box(
            Modifier.fillMaxWidth().height(height * rise.value).clip(Shapes.medium)
                .background(Brush.verticalGradient(listOf(team.copy(alpha = 0.95f), team.copy(alpha = 0.35f)))),
            contentAlignment = Alignment.TopCenter,
        ) {
            if (rise.value > 0.6f) Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(top = Spacing.sm)) {
                Text(result.position.toString(), style = Gridline.type.numberLarge.copy(fontSize = Gridline.type.numberHero.fontSize), color = readableOn(team))
                Box(Modifier.width(24.dp).height(3.dp).clip(Shapes.pill).background(medal))
            }
        }
    }
}

/** 25.0 → "25", 12.5 → "12.5". */
internal fun formatPoints(points: Double): String =
    if (points % 1.0 == 0.0) points.toLong().toString() else points.toString()
