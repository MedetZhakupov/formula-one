package app.gridline.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import app.gridline.ui.theme.Motion
import kotlinx.coroutines.delay

/** Gentle press feedback: scales down a touch while [source] is pressed. */
@Composable
fun Modifier.pressScale(source: MutableInteractionSource, pressed: Float = 0.97f): Modifier {
    val isPressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(
        if (isPressed) pressed else 1f,
        spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "pressScale",
    )
    return graphicsLayer { scaleX = scale; scaleY = scale }
}

/**
 * Fade + rise entrance, staggered by [index]. Only the first [maxStagger] items are delayed so long lists never feel
 * slow. Pass a list-level [seen] set so items that scroll out and back in do not replay the animation.
 */
@Composable
fun Modifier.staggeredEntrance(index: Int, seen: MutableSet<Any>? = null, key: Any = index, maxStagger: Int = 10): Modifier {
    val play = remember { seen?.add(key) ?: true }
    val progress = remember { Animatable(if (play) 0f else 1f) }
    LaunchedEffect(Unit) {
        if (play) {
            delay((index.coerceAtMost(maxStagger) * 35).toLong())
            progress.animateTo(1f, tween(Motion.Emphasized, easing = Motion.Decelerate))
        }
    }
    val rise = with(LocalDensity.current) { 14.dp.toPx() }
    return this.alpha(progress.value).graphicsLayer { translationY = (1f - progress.value) * rise }
}
