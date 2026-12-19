package app.gridline.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.gridline.ui.theme.Gridline
import app.gridline.ui.theme.Shapes
import app.gridline.ui.theme.Spacing

/** A placeholder block with a travelling highlight. */
@Composable
fun SkeletonBlock(modifier: Modifier = Modifier, shape: Shape = Shapes.small) {
    val colors = Gridline.colors
    val transition = rememberInfiniteTransition(label = "shimmer")
    val x by transition.animateFloat(
        initialValue = -1f, targetValue = 2f,
        animationSpec = infiniteRepeatable(tween(1400, easing = LinearEasing), RepeatMode.Restart), label = "shimmerX",
    )
    val base = colors.surfaceHigh
    val highlight = if (colors.isDark) colors.hairline else colors.surfaceRaised
    Box(
        modifier.clip(shape).background(
            Brush.linearGradient(
                listOf(base, highlight, base),
                start = Offset(x * 900f, 0f), end = Offset(x * 900f + 500f, 0f),
            ),
        ),
    )
}

/** Loading placeholder shaped like the app's list rows, shown instead of a spinner. */
@Composable
fun ListSkeleton(modifier: Modifier = Modifier, rows: Int = 8, showHero: Boolean = false) {
    Column(
        modifier.fillMaxSize().padding(horizontal = Spacing.lg, vertical = Spacing.sm)
            .semantics { contentDescription = "Loading" },
        verticalArrangement = Arrangement.spacedBy(Spacing.md),
    ) {
        SkeletonBlock(Modifier.width(180.dp).height(32.dp))
        if (showHero) SkeletonBlock(Modifier.fillMaxWidth().height(200.dp), Shapes.large)
        repeat(rows) { SkeletonRow() }
    }
}

@Composable
private fun SkeletonRow() {
    Row(
        Modifier.fillMaxWidth().height(64.dp).clip(Shapes.medium).background(Gridline.colors.surface).padding(Spacing.md),
        horizontalArrangement = Arrangement.spacedBy(Spacing.md),
        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
    ) {
        SkeletonBlock(Modifier.size(36.dp), CircleShape)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            SkeletonBlock(Modifier.fillMaxWidth(0.6f).height(14.dp))
            SkeletonBlock(Modifier.fillMaxWidth(0.35f).height(10.dp))
        }
        SkeletonBlock(Modifier.width(48.dp).height(18.dp))
    }
}
