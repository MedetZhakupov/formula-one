package app.formulaone.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Original neutral palette: graphite + amber accent. No F1 branding colours or assets.
private val Dark = darkColorScheme(
    primary = Color(0xFFFFB347),
    onPrimary = Color(0xFF241500),
    primaryContainer = Color(0xFF3B2A0A),
    onPrimaryContainer = Color(0xFFFFDDB0),
    background = Color(0xFF0F1114),
    surface = Color(0xFF16191D),
    surfaceVariant = Color(0xFF22262B),
)
private val Light = lightColorScheme(
    primary = Color(0xFF8A5300),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFDDB0),
    onPrimaryContainer = Color(0xFF2B1700),
    background = Color(0xFFFAF8F5),
    surface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFFEDE8E1),
)

@Composable
fun FormulaOneTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (darkTheme) Dark else Light, content = content)
}

/** Deterministic accent colour per constructor id, so teams are distinguishable without using team branding. */
fun teamColor(constructorId: String): Color {
    var hash = 7
    constructorId.forEach { hash = hash * 31 + it.code }
    val hue = ((hash % 360) + 360) % 360
    return hsv(hue.toFloat(), 0.55f, 0.85f)
}

private fun hsv(h: Float, s: Float, v: Float): Color = Color.hsv(h, s, v)
