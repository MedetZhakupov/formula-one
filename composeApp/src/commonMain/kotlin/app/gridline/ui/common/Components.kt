package app.gridline.ui.common

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.gridline.ui.components.GridlineIcons
import app.gridline.ui.components.ListSkeleton
import app.gridline.ui.components.PrimaryButton
import app.gridline.ui.theme.Gridline
import app.gridline.ui.theme.Motion
import app.gridline.ui.theme.Spacing
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Surface
import app.gridline.ui.theme.Shapes

/** Centred icon + title + message (+ action): the shared shape of every empty and error state. */
@Composable
fun StatePanel(
    icon: ImageVector,
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    tint: Color = Gridline.colors.accent,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    Column(
        modifier.fillMaxSize().padding(Spacing.xxxl),
        verticalArrangement = Arrangement.spacedBy(Spacing.md, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(Modifier.size(72.dp).clip(CircleShape).background(Gridline.colors.surfaceHigh), contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(32.dp))
        }
        Text(title, style = Gridline.type.title, color = Gridline.colors.textPrimary, textAlign = TextAlign.Center)
        Text(message, style = Gridline.type.body, color = Gridline.colors.textSecondary, textAlign = TextAlign.Center)
        if (actionLabel != null && onAction != null) {
            PrimaryButton(actionLabel, onAction, Modifier.padding(top = Spacing.sm), icon = GridlineIcons.Refresh)
        }
    }
}

@Composable
fun ErrorView(message: String, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    StatePanel(
        icon = GridlineIcons.Warning, title = "Something went wrong", message = message, modifier = modifier,
        tint = Gridline.colors.warning, actionLabel = "Try again", onAction = onRetry,
    )
}

@Composable
fun EmptyView(text: String, modifier: Modifier = Modifier, icon: ImageVector = GridlineIcons.Flag) {
    StatePanel(icon = icon, title = "Nothing here yet", message = text, modifier = modifier)
}

@Composable
fun LoadingView(modifier: Modifier = Modifier) = ListSkeleton(modifier)

/** Slim notice shown above cached content when the network failed. */
@Composable
fun StaleBanner(modifier: Modifier = Modifier) {
    Surface(
        color = Gridline.colors.surface, shape = Shapes.pill,
        border = androidx.compose.foundation.BorderStroke(1.dp, Gridline.colors.warning.copy(alpha = 0.6f)),
        modifier = modifier.fillMaxWidth().padding(horizontal = Spacing.lg, vertical = Spacing.xs).semantics { liveRegion = LiveRegionMode.Polite },
    ) {
        Row(
            Modifier.padding(horizontal = Spacing.md, vertical = Spacing.sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            Icon(GridlineIcons.Warning, null, Modifier.size(16.dp), tint = Gridline.colors.warning)
            Text(
                "Offline — showing saved data. Pull down to retry.",
                style = Gridline.type.label, color = Gridline.colors.textPrimary,
            )
        }
    }
}

private enum class Kind { Loading, Error, Content }

/**
 * Renders the shared Loading / Error / Content states with a cross-fade, pull-to-refresh and a stale-data banner.
 * [loading] is a skeleton shaped like the screen's content.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> StateContent(
    state: UiState<T>,
    onRetry: () -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    loading: @Composable () -> Unit = { ListSkeleton() },
    content: @Composable (T) -> Unit,
) {
    // Keep the last content so it can finish fading out when the state flips to an error.
    var lastContent by remember { mutableStateOf<UiState.Content<T>?>(null) }
    if (state is UiState.Content) lastContent = state
    val kind = when (state) {
        UiState.Loading -> Kind.Loading
        is UiState.Error -> Kind.Error
        is UiState.Content -> Kind.Content
    }
    AnimatedContent(
        targetState = kind, modifier = modifier.fillMaxSize(),
        transitionSpec = { fadeIn(tween(Motion.Standard)) togetherWith fadeOut(tween(Motion.Quick)) },
        label = "stateContent",
    ) { k ->
        when (k) {
            Kind.Loading -> loading()
            Kind.Error -> ErrorView((state as? UiState.Error)?.message ?: "Couldn't load data.", onRetry)
            Kind.Content -> {
                val current = (state as? UiState.Content) ?: lastContent
                if (current != null) Column(Modifier.fillMaxSize()) {
                    AnimatedVisibility(
                        visible = current.isStale,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut(),
                    ) { StaleBanner() }
                    PullToRefreshBox(isRefreshing = current.isRefreshing, onRefresh = onRefresh, modifier = Modifier.fillMaxSize()) {
                        content(current.value)
                    }
                }
            }
        }
    }
}

/** Loading placeholder for the calendar: title, hero card, then rows. */
@Composable
fun ListSkeletonForCalendar(modifier: Modifier = Modifier) = ListSkeleton(modifier, rows = 5, showHero = true)
