package app.gridline.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.text.TextStyle
import org.jetbrains.compose.resources.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import app.gridline.ui.resources.Res
import app.gridline.ui.resources.inter_bold
import app.gridline.ui.resources.inter_medium
import app.gridline.ui.resources.inter_regular
import app.gridline.ui.resources.inter_semibold

/** Typography scale. All sizes are `sp`, so they follow the system font-size setting. */
@Immutable
data class GridlineTypography(
    val largeTitle: TextStyle,
    val title: TextStyle,
    val titleSmall: TextStyle,
    val body: TextStyle,
    val bodyStrong: TextStyle,
    val bodySmall: TextStyle,
    val label: TextStyle,
    val caption: TextStyle,
    /** Small upper-case section label; callers upper-case the text. */
    val overline: TextStyle,
    /** Tabular-figure styles for times, gaps, points and countdowns, so digits never jiggle. */
    val numberHero: TextStyle,
    val numberLarge: TextStyle,
    val number: TextStyle,
    val numberSmall: TextStyle,
)

private const val TABULAR = "tnum"

/** Inter (SIL OFL 1.1, bundled in `composeResources/font`) with tabular figures for numeric styles. */
@Composable
fun rememberGridlineFontFamily(): FontFamily {
    val regular = Font(Res.font.inter_regular, FontWeight.Normal)
    val medium = Font(Res.font.inter_medium, FontWeight.Medium)
    val semi = Font(Res.font.inter_semibold, FontWeight.SemiBold)
    val bold = Font(Res.font.inter_bold, FontWeight.Bold)
    return remember(regular, medium, semi, bold) { FontFamily(regular, medium, semi, bold) }
}

internal fun gridlineTypography(family: FontFamily): GridlineTypography {
    fun style(size: TextUnit, line: TextUnit, weight: FontWeight, tracking: TextUnit = 0.sp, features: String? = null) =
        TextStyle(
            fontFamily = family, fontSize = size, lineHeight = line, fontWeight = weight,
            letterSpacing = tracking, fontFeatureSettings = features,
        )
    return GridlineTypography(
        largeTitle = style(32.sp, 38.sp, FontWeight.Bold, (-0.6).sp),
        title = style(22.sp, 28.sp, FontWeight.SemiBold, (-0.3).sp),
        titleSmall = style(17.sp, 22.sp, FontWeight.SemiBold, (-0.1).sp),
        body = style(16.sp, 22.sp, FontWeight.Normal),
        bodyStrong = style(16.sp, 22.sp, FontWeight.SemiBold),
        bodySmall = style(14.sp, 20.sp, FontWeight.Normal),
        label = style(13.sp, 18.sp, FontWeight.Medium, 0.1.sp),
        caption = style(12.sp, 16.sp, FontWeight.Normal, 0.1.sp),
        overline = style(11.sp, 14.sp, FontWeight.SemiBold, 0.09.em),
        numberHero = style(40.sp, 44.sp, FontWeight.Bold, (-0.5).sp, TABULAR),
        numberLarge = style(22.sp, 26.sp, FontWeight.Bold, (-0.2).sp, TABULAR),
        number = style(16.sp, 22.sp, FontWeight.SemiBold, 0.sp, TABULAR),
        numberSmall = style(13.sp, 18.sp, FontWeight.Medium, 0.sp, TABULAR),
    )
}

internal fun GridlineTypography.toMaterial(): Typography = Typography(
    displayLarge = largeTitle, displayMedium = largeTitle, displaySmall = largeTitle,
    headlineLarge = largeTitle, headlineMedium = title, headlineSmall = title,
    titleLarge = title, titleMedium = titleSmall, titleSmall = bodyStrong,
    bodyLarge = body, bodyMedium = bodySmall, bodySmall = caption,
    labelLarge = label, labelMedium = label, labelSmall = overline,
)
