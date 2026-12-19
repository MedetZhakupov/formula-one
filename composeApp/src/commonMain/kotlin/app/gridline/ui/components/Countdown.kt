package app.gridline.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.gridline.ui.calendar.CountdownParts
import app.gridline.ui.theme.Gridline
import app.gridline.ui.theme.Motion
import app.gridline.ui.theme.Shapes
import app.gridline.ui.theme.Spacing

/** Days / hours / minutes / seconds tiles whose digits roll when they change. Sits on the dark hero card. */
@Composable
fun CountdownTiles(parts: CountdownParts, modifier: Modifier = Modifier) {
    val spoken = "${parts.days} days, ${parts.hours} hours, ${parts.minutes} minutes"
    Row(
        modifier.fillMaxWidth().semantics(mergeDescendants = true) { contentDescription = spoken },
        horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
    ) {
        CountdownTile(parts.days, "DAYS", Modifier.weight(1f))
        CountdownTile(parts.hours, "HRS", Modifier.weight(1f))
        CountdownTile(parts.minutes, "MIN", Modifier.weight(1f))
        CountdownTile(parts.seconds, "SEC", Modifier.weight(1f), accent = true)
    }
}

@Composable
private fun CountdownTile(value: Int, label: String, modifier: Modifier, accent: Boolean = false) {
    val colors = Gridline.colors
    Column(
        modifier.clip(Shapes.medium).background(Color.White.copy(alpha = 0.07f)).padding(vertical = Spacing.md),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        AnimatedContent(
            targetState = value,
            transitionSpec = {
                (slideInVertically(tween(Motion.Standard, easing = Motion.Decelerate)) { -it / 2 } + fadeIn(tween(Motion.Standard))) togetherWith
                    (slideOutVertically(tween(Motion.Quick)) { it / 2 } + fadeOut(tween(Motion.Quick)))
            },
            label = "digits",
        ) { v ->
            Text(
                v.toString().padStart(2, '0'),
                style = Gridline.type.numberHero.copy(fontSize = Gridline.type.numberLarge.fontSize * 1.3f),
                color = if (accent) colors.heroAccent else colors.onHero,
                textAlign = TextAlign.Center,
                maxLines = 1,
            )
        }
        Text(label, style = Gridline.type.overline, color = colors.onHeroMuted)
    }
}
