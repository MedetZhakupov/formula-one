package app.gridline.ui.calendar

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.gridline.shared.domain.Race
import app.gridline.shared.domain.Session
import app.gridline.ui.common.EmptyView
import app.gridline.ui.common.ListSkeletonForCalendar
import app.gridline.ui.common.StateContent
import app.gridline.ui.common.systemUses24HourClock
import app.gridline.ui.components.GridlineCard
import app.gridline.ui.components.GridlineIcons
import app.gridline.ui.components.GridlineMark
import app.gridline.ui.components.IconAction
import app.gridline.ui.components.Pill
import app.gridline.ui.components.ScreenHeader
import app.gridline.ui.components.SectionHeader
import app.gridline.ui.components.SegmentedTabs
import app.gridline.ui.components.CountdownTiles
import app.gridline.ui.components.staggeredEntrance
import app.gridline.ui.theme.Gridline
import app.gridline.ui.theme.Shapes
import app.gridline.ui.theme.Spacing
import kotlinx.coroutines.delay
import kotlin.time.Clock
import kotlin.time.Instant

@Composable
fun CalendarScreen(
    viewModel: CalendarViewModel,
    onRaceClick: (Race) -> Unit,
    modifier: Modifier = Modifier,
    onAbout: () -> Unit = {},
) {
    val state by viewModel.state.collectAsState()
    StateContent(
        state, viewModel::retry, viewModel::refresh, modifier,
        loading = { ListSkeletonForCalendar() },
    ) { races ->
        if (races.isEmpty()) EmptyView("No races scheduled yet.")
        else CalendarList(races, onRaceClick, onAbout = onAbout)
    }
}

/** A clock that ticks every [periodMs]. */
@Composable
internal fun rememberNow(periodMs: Long): State<Instant> {
    val now = remember { mutableStateOf(Clock.System.now()) }
    LaunchedEffect(periodMs) {
        while (true) {
            delay(periodMs)
            now.value = Clock.System.now()
        }
    }
    return now
}

@Composable
internal fun CalendarList(
    races: List<Race>,
    onRaceClick: (Race) -> Unit,
    onAbout: () -> Unit = {},
    nowOverride: Instant? = null,
) {
    val tickedNow by rememberNow(30_000)
    val now = nowOverride ?: tickedNow
    val use24h = remember { systemUses24HourClock() }
    val upcoming = remember(races, now) { nextSession(races, now) }
    val next = upcoming?.race ?: remember(races, now) { nextRace(races, now) }
    val finishedCount = races.count { it.isFinished(now) }
    var filter by rememberSaveable { mutableIntStateOf(if (next != null) 0 else 2) }
    val shown = when (filter) {
        0 -> races.filter { !it.isFinished(now) }
        1 -> races.filter { it.isFinished(now) }.asReversed()
        else -> races
    }
    val seen = remember { HashSet<Any>() }
    LazyColumn(
        state = rememberLazyListState(),
        contentPadding = PaddingValues(horizontal = Spacing.lg, vertical = Spacing.sm),
        verticalArrangement = Arrangement.spacedBy(Spacing.md),
    ) {
        item(key = "header") {
            ScreenHeader(
                title = "${races.first().season} season",
                subtitle = "${races.size} rounds · $finishedCount completed",
                leading = { GridlineMark() },
                actions = { IconAction(GridlineIcons.Info, "About & settings", onAbout) },
            )
        }
        if (upcoming != null) {
            item(key = "hero") {
                NextUpHero(upcoming, use24h, nowOverride, Modifier.staggeredEntrance(0, seen, "hero"))
            }
            if (upcoming.race.sessions.isNotEmpty()) {
                item(key = "weekend") {
                    Column(Modifier.staggeredEntrance(1, seen, "weekend"), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                        SectionHeader("This weekend")
                        WeekendSchedule(upcoming.race, now, use24h)
                    }
                }
            }
        } else {
            item(key = "complete") {
                GridlineCard(Modifier.staggeredEntrance(0, seen, "complete")) {
                    Text("Season complete", style = Gridline.type.title, color = Gridline.colors.textPrimary)
                    Text(
                        "${races.size} races. Tap a race for its results.",
                        style = Gridline.type.body, color = Gridline.colors.textSecondary,
                    )
                }
            }
        }
        item(key = "filter") {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
                SectionHeader("Season")
                SegmentedTabs(listOf("Upcoming", "Completed", "All"), filter, { filter = it })
            }
        }
        if (shown.isEmpty()) {
            item(key = "none") {
                Text(
                    if (filter == 0) "No upcoming races." else "No completed races yet.",
                    style = Gridline.type.body, color = Gridline.colors.textSecondary,
                    modifier = Modifier.padding(Spacing.lg),
                )
            }
        }
        itemsIndexed(shown, key = { _, race -> race.round }) { index, race ->
            RaceRow(
                race = race,
                isNext = race.round == next?.round,
                isFinished = race.isFinished(now),
                use24h = use24h,
                onClick = { onRaceClick(race) },
                modifier = Modifier.animateItem().staggeredEntrance(index + 2, seen, "race-${race.round}"),
            )
        }
    }
}

/** The single most useful thing on the home screen: what happens next, when (local time), and how soon. */
@Composable
private fun NextUpHero(upcoming: UpcomingSession, use24h: Boolean, nowOverride: Instant?, modifier: Modifier = Modifier) {
    val (race, session) = upcoming
    val colors = Gridline.colors
    val tickedNow by rememberNow(1_000)
    val now = nowOverride ?: tickedNow
    val parts = remember(session, now) { countdownParts(session.startUtc, now) }
    Box(
        modifier.fillMaxWidth().clip(Shapes.large)
            .background(Brush.linearGradient(listOf(colors.heroStart, colors.heroEnd)))
            .border(1.dp, Color.White.copy(alpha = 0.08f), Shapes.large)
            .drawBehind {
                // Faint converging grid lines in the corner: the brand motif, drawn once.
                val stroke = 2.dp.toPx()
                listOf(0f, 14.dp.toPx(), 28.dp.toPx()).forEachIndexed { i, offset ->
                    drawLine(
                        colors.heroAccent.copy(alpha = 0.10f - i * 0.025f),
                        Offset(size.width - 90.dp.toPx() + offset, 0f), Offset(size.width, 90.dp.toPx() - offset),
                        strokeWidth = stroke, cap = StrokeCap.Round,
                    )
                }
            }
            .padding(Spacing.xl),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Pill("NEXT UP", background = colors.heroAccent.copy(alpha = 0.16f), content = colors.heroAccent)
                if (parts == null) {
                    Box(Modifier.weight(1f))
                    LiveIndicator()
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.xxs)) {
                Text(session.type.label, style = Gridline.type.largeTitle, color = colors.onHero)
                Text(race.name, style = Gridline.type.bodyStrong, color = colors.onHero)
                Text(
                    "${race.circuit.locality}, ${race.circuit.country}",
                    style = Gridline.type.bodySmall, color = colors.onHeroMuted,
                )
            }
            if (parts != null) CountdownTiles(parts)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                Icon(GridlineIcons.Clock, null, Modifier.size(18.dp), tint = colors.onHeroMuted)
                Text(formatLocal(session.startUtc, use24h), style = Gridline.type.numberSmall, color = colors.onHero)
            }
        }
    }
}

@Composable
private fun LiveIndicator() {
    val colors = Gridline.colors
    val pulse by rememberInfiniteTransition(label = "live").animateFloat(
        0.35f, 1f, infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "livePulse",
    )
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        Box(Modifier.size(10.dp).alpha(pulse).clip(CircleShape).background(colors.heroAccent))
        Text("IN PROGRESS", style = Gridline.type.overline, color = colors.heroAccent)
    }
}

/** Timeline of the weekend's sessions: finished ones ticked off, the next one highlighted. */
@Composable
private fun WeekendSchedule(race: Race, now: Instant, use24h: Boolean) {
    val colors = Gridline.colors
    val nextStart = race.sessions.firstOrNull { it.endsAt() > now }?.startUtc
    GridlineCard(contentPadding = PaddingValues(vertical = Spacing.xs, horizontal = Spacing.lg)) {
        race.sessions.forEachIndexed { index, session ->
            val over = session.endsAt() <= now
            val isNext = session.startUtc == nextStart
            val (day, clock) = formatSessionTime(session.startUtc, use24h)
            Row(
                Modifier.fillMaxWidth().padding(vertical = Spacing.md),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Spacing.md),
            ) {
                when {
                    over -> Icon(GridlineIcons.Check, "Finished", Modifier.size(20.dp), tint = colors.positive)
                    isNext -> Box(Modifier.size(20.dp).padding(3.dp).clip(CircleShape).background(colors.accent))
                    else -> Box(Modifier.size(20.dp).padding(3.dp).border(2.dp, colors.hairline, CircleShape))
                }
                Text(
                    session.type.label,
                    style = if (isNext) Gridline.type.bodyStrong else Gridline.type.body,
                    color = if (over) colors.textTertiary else colors.textPrimary,
                    modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis,
                )
                Column(horizontalAlignment = Alignment.End) {
                    Text(clock, style = Gridline.type.number, color = if (over) colors.textTertiary else if (isNext) colors.accent else colors.textPrimary)
                    Text(day, style = Gridline.type.caption, color = colors.textTertiary)
                }
            }
            if (index < race.sessions.lastIndex) HorizontalDivider(color = colors.hairline)
        }
    }
}

@Composable
private fun RaceRow(race: Race, isNext: Boolean, isFinished: Boolean, use24h: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = Gridline.colors
    val (day, month) = dayAndMonth(race.date) ?: ("" to "")
    GridlineCard(modifier.fillMaxWidth(), onClick = onClick, contentPadding = PaddingValues(Spacing.md)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
            Column(
                Modifier.width(56.dp).clip(Shapes.small)
                    .background(if (isNext) colors.accentSoft else colors.surfaceHigh).padding(vertical = Spacing.sm),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(day, style = Gridline.type.numberLarge, color = if (isNext) colors.onAccentSoft else colors.textPrimary)
                Text(month.uppercase(), style = Gridline.type.overline, color = if (isNext) colors.onAccentSoft else colors.textSecondary)
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    "ROUND ${race.round}", style = Gridline.type.overline,
                    color = if (isNext) colors.accent else colors.textTertiary,
                )
                Text(
                    race.name, style = Gridline.type.titleSmall,
                    color = if (isFinished) colors.textSecondary else colors.textPrimary,
                    maxLines = 2, overflow = TextOverflow.Ellipsis,
                )
                Text(
                    "${race.circuit.locality}, ${race.circuit.country}",
                    style = Gridline.type.bodySmall, color = colors.textSecondary,
                    maxLines = 1, overflow = TextOverflow.Ellipsis,
                )
                if (!isFinished) {
                    Text(formatLocalStart(race, use24h), style = Gridline.type.numberSmall, color = colors.textTertiary)
                }
            }
            when {
                isNext -> Pill("Next")
                isFinished -> Icon(GridlineIcons.Check, "Finished", Modifier.size(20.dp), tint = colors.textTertiary)
            }
            Icon(GridlineIcons.Chevron, null, Modifier.size(20.dp), tint = colors.textTertiary)
        }
    }
}
