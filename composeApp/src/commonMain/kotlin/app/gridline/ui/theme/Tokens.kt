package app.gridline.ui.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** 4-pt spacing scale. */
@Immutable
object Spacing {
    val xxs: Dp = 2.dp
    val xs: Dp = 4.dp
    val sm: Dp = 8.dp
    val md: Dp = 12.dp
    val lg: Dp = 16.dp
    val xl: Dp = 20.dp
    val xxl: Dp = 24.dp
    val xxxl: Dp = 32.dp
    val huge: Dp = 48.dp

    /** Minimum touch target. */
    val touch: Dp = 48.dp

    /** Widest column of content; wider windows (tablets, foldables, desktop) centre it. */
    val contentMaxWidth: Dp = 720.dp
}

@Immutable
object Shapes {
    val small = RoundedCornerShape(8.dp)
    val medium = RoundedCornerShape(14.dp)
    val large = RoundedCornerShape(20.dp)
    val extraLarge = RoundedCornerShape(28.dp)
    val pill = RoundedCornerShape(percent = 50)

    /** Corner shape for row [index] of [count] in a visually grouped list (rounded at the ends only). */
    fun grouped(index: Int, count: Int, radius: Dp = 16.dp): RoundedCornerShape = RoundedCornerShape(
        topStart = if (index == 0) radius else 0.dp,
        topEnd = if (index == 0) radius else 0.dp,
        bottomStart = if (index == count - 1) radius else 0.dp,
        bottomEnd = if (index == count - 1) radius else 0.dp,
    )
}

/** Dark theme separates layers with surface tone + hairlines; light theme adds a soft shadow. */
@Immutable
object Elevation {
    val none: Dp = 0.dp
    val card: Dp = 2.dp
    val raised: Dp = 6.dp
}

@Immutable
object Motion {
    const val Quick = 140
    const val Standard = 260
    const val Emphasized = 420
    val Decelerate = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f)
    val Accelerate = CubicBezierEasing(0.3f, 0f, 0.8f, 0.15f)
}
