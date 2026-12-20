package app.gridline.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import kotlin.math.pow

/**
 * Gridline colour tokens. Dark-first: a near-black "ink" canvas with raised surfaces, hairline borders and a single
 * electric "volt" accent. Every text/background pair used by the app is >= 4.5:1 (checked in `ThemeContrastTest`).
 * Original palette; no F1 or team branding colours.
 */
@Immutable
data class GridlineColors(
    val isDark: Boolean,
    /** Screen canvas. */
    val background: Color,
    /** Cards and grouped rows. */
    val surface: Color,
    /** Elements sitting on a card (tiles, inputs). */
    val surfaceRaised: Color,
    /** Pressed / selected fills, track backgrounds. */
    val surfaceHigh: Color,
    val hairline: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    val accent: Color,
    val onAccent: Color,
    val accentSoft: Color,
    val onAccentSoft: Color,
    /** Hero card gradient; the hero is dark in both themes so the countdown always pops. */
    val heroStart: Color,
    val heroEnd: Color,
    val onHero: Color,
    val onHeroMuted: Color,
    val heroAccent: Color,
    val positive: Color,
    val negative: Color,
    val warning: Color,
    val fastestLap: Color,
    val gold: Color,
    val silver: Color,
    val bronze: Color,
    val onMedal: Color,
)

internal val DarkGridlineColors = GridlineColors(
    isDark = true,
    background = Color(0xFF0A0B0E),
    surface = Color(0xFF14161B),
    surfaceRaised = Color(0xFF1B1E25),
    surfaceHigh = Color(0xFF262A33),
    hairline = Color(0xFF2A2E38),
    textPrimary = Color(0xFFF4F5F7),
    textSecondary = Color(0xFFAAB0BD),
    textTertiary = Color(0xFF858C9C),
    accent = Color(0xFFC8F23D),
    onAccent = Color(0xFF0F1405),
    accentSoft = Color(0xFF212B0A),
    onAccentSoft = Color(0xFFDDF98A),
    heroStart = Color(0xFF1E2410),
    heroEnd = Color(0xFF101216),
    onHero = Color(0xFFF4F5F7),
    onHeroMuted = Color(0xFFB4BAC6),
    heroAccent = Color(0xFFC8F23D),
    positive = Color(0xFF4ADE80),
    negative = Color(0xFFFF7070),
    warning = Color(0xFFFFB84D),
    fastestLap = Color(0xFFC792FF),
    gold = Color(0xFFF5C451),
    silver = Color(0xFFC5CBD6),
    bronze = Color(0xFFD99363),
    onMedal = Color(0xFF14161B),
)

internal val LightGridlineColors = GridlineColors(
    isDark = false,
    background = Color(0xFFF2F3F6),
    surface = Color(0xFFFFFFFF),
    surfaceRaised = Color(0xFFF6F7F9),
    surfaceHigh = Color(0xFFE6E8EE),
    hairline = Color(0xFFDCDFE6),
    textPrimary = Color(0xFF0E1116),
    textSecondary = Color(0xFF444B59),
    textTertiary = Color(0xFF5E6676),
    accent = Color(0xFF3F5B00),
    onAccent = Color(0xFFFFFFFF),
    accentSoft = Color(0xFFE4F2B4),
    onAccentSoft = Color(0xFF263800),
    heroStart = Color(0xFF1E2410),
    heroEnd = Color(0xFF101216),
    onHero = Color(0xFFF4F5F7),
    onHeroMuted = Color(0xFFB4BAC6),
    heroAccent = Color(0xFFC8F23D),
    positive = Color(0xFF12713A),
    negative = Color(0xFFBF2626),
    warning = Color(0xFF8F5400),
    fastestLap = Color(0xFF7424C4),
    gold = Color(0xFFE0A92B),
    silver = Color(0xFFB4BBC8),
    bronze = Color(0xFFCF8452),
    onMedal = Color(0xFF14161B),
)

/** Maps the tokens onto Material so stock components (switch, pull-to-refresh, ripples) match the app. */
internal fun GridlineColors.toMaterial(): ColorScheme =
    if (isDark) {
        darkColorScheme(
            primary = accent, onPrimary = onAccent, primaryContainer = accentSoft, onPrimaryContainer = onAccentSoft,
            secondary = textSecondary, onSecondary = background,
            background = background, onBackground = textPrimary,
            surface = surface, onSurface = textPrimary, surfaceVariant = surfaceRaised, onSurfaceVariant = textSecondary,
            surfaceContainer = surface, surfaceContainerHigh = surfaceRaised, surfaceContainerHighest = surfaceHigh,
            outline = hairline, outlineVariant = hairline, error = negative, onError = background,
        )
    } else {
        lightColorScheme(
            primary = accent, onPrimary = onAccent, primaryContainer = accentSoft, onPrimaryContainer = onAccentSoft,
            secondary = textSecondary, onSecondary = surface,
            background = background, onBackground = textPrimary,
            surface = surface, onSurface = textPrimary, surfaceVariant = surfaceRaised, onSurfaceVariant = textSecondary,
            surfaceContainer = surface, surfaceContainerHigh = surfaceRaised, surfaceContainerHighest = surfaceHigh,
            outline = hairline, outlineVariant = hairline, error = negative, onError = surface,
        )
    }

/** WCAG relative luminance. */
fun Color.luminance(): Float {
    fun channel(c: Float) = if (c <= 0.03928f) c / 12.92f else ((c + 0.055f) / 1.055f).pow(2.4f)
    return 0.2126f * channel(red) + 0.7152f * channel(green) + 0.0722f * channel(blue)
}

/** WCAG contrast ratio between two opaque colours, 1..21. */
fun contrastRatio(a: Color, b: Color): Float {
    val la = a.luminance()
    val lb = b.luminance()
    return (maxOf(la, lb) + 0.05f) / (minOf(la, lb) + 0.05f)
}

/** Dark or light ink, whichever reads better on [background]. */
fun readableOn(background: Color): Color =
    if (contrastRatio(background, Color(0xFF0B0C0F)) >= contrastRatio(background, Color.White)) Color(0xFF0B0C0F) else Color.White
