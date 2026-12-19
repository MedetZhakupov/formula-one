package app.gridline.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.gridline.ui.theme.Gridline
import app.gridline.ui.theme.Motion
import app.gridline.ui.theme.Shapes
import app.gridline.ui.theme.Spacing

/** Finishing position: gold/silver/bronze discs for the podium, plain numerals below, a muted ring for non-finishers. */
@Composable
fun PositionBadge(positionText: String, modifier: Modifier = Modifier) {
    val colors = Gridline.colors
    val position = positionText.toIntOrNull()
    val medal = when (position) { 1 -> colors.gold; 2 -> colors.silver; 3 -> colors.bronze; else -> null }
    val base = modifier.size(34.dp)
    Box(
        when {
            medal != null -> base.clip(CircleShape).background(medal)
            position == null -> base.border(1.dp, colors.hairline, CircleShape)
            else -> base
        },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            positionText,
            style = Gridline.type.number,
            color = if (medal != null) colors.onMedal else if (position == null) colors.textTertiary else colors.textPrimary,
            textAlign = TextAlign.Center, maxLines = 1,
        )
    }
}

/** Grid → finish movement: green up-triangle for places gained, red down-triangle for places lost. */
@Composable
fun PositionDelta(delta: Int, modifier: Modifier = Modifier) {
    val colors = Gridline.colors
    val tint = when { delta > 0 -> colors.positive; delta < 0 -> colors.negative; else -> colors.textTertiary }
    val spoken = when { delta > 0 -> "gained $delta places"; delta < 0 -> "lost ${-delta} places"; else -> "no change from grid" }
    Row(
        modifier.semantics { contentDescription = spoken },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        if (delta == 0) {
            Box(Modifier.width(8.dp).height(2.dp).background(tint, Shapes.pill))
        } else {
            Canvas(Modifier.size(8.dp)) {
                val path = Path().apply {
                    if (delta > 0) { moveTo(size.width / 2, 0f); lineTo(size.width, size.height); lineTo(0f, size.height) }
                    else { moveTo(0f, 0f); lineTo(size.width, 0f); lineTo(size.width / 2, size.height) }
                    close()
                }
                drawPath(path, tint)
            }
            Text(kotlin.math.abs(delta).toString(), style = Gridline.type.numberSmall.copy(fontSize = Gridline.type.caption.fontSize), color = tint)
        }
    }
}

/** Slim vertical team-colour marker used at the start of rows. */
@Composable
fun TeamBar(color: Color, modifier: Modifier = Modifier) {
    Box(modifier.width(4.dp).fillMaxHeight().clip(Shapes.pill).background(color))
}

/** Thin progress track (e.g. points relative to the leader) that grows in when first shown. */
@Composable
fun PointsBar(fraction: Float, color: Color, modifier: Modifier = Modifier) {
    val target = fraction.coerceIn(0f, 1f)
    val progress = remember { Animatable(0f) }
    LaunchedEffect(target) { progress.animateTo(target, tween(Motion.Emphasized + 200, easing = Motion.Decelerate)) }
    Box(modifier.fillMaxWidth().height(4.dp).clip(Shapes.pill).background(Gridline.colors.surfaceHigh)) {
        Box(Modifier.fillMaxWidth(progress.value).fillMaxHeight().clip(Shapes.pill).background(color))
    }
}

/** The Gridline mark: three converging grid lines. Original artwork. */
@Composable
fun GridlineMark(modifier: Modifier = Modifier, color: Color = Gridline.colors.accent) {
    Canvas(modifier.size(28.dp)) {
        val stroke = size.height / 7f
        listOf(1f to 0f, 0.72f to 0.5f, 0.44f to 1f).forEach { (w, y) ->
            val top = y * (size.height - stroke)
            drawRoundRect(
                color, topLeft = Offset(0f, top), size = androidx.compose.ui.geometry.Size(size.width * w, stroke),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(stroke / 2),
            )
        }
    }
}
