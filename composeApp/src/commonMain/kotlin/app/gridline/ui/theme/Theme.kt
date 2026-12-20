package app.gridline.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember

private val LocalColors = compositionLocalOf { DarkGridlineColors }
private val LocalTypography = compositionLocalOf<GridlineTypography> { error("GridlineTheme not installed") }

/** Entry point to the design tokens: `Gridline.colors`, `Gridline.type` (spacing/shape tokens are plain objects). */
object Gridline {
    val colors: GridlineColors @Composable @ReadOnlyComposable get() = LocalColors.current
    val type: GridlineTypography @Composable @ReadOnlyComposable get() = LocalTypography.current
}

@Composable
fun GridlineTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    val colors = if (darkTheme) DarkGridlineColors else LightGridlineColors
    val family = rememberGridlineFontFamily()
    val type = remember(family) { gridlineTypography(family) }
    CompositionLocalProvider(LocalColors provides colors, LocalTypography provides type) {
        MaterialTheme(
            colorScheme = remember(colors) { colors.toMaterial() },
            typography = remember(type) { type.toMaterial() },
            content = content,
        )
    }
}
