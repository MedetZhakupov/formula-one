package app.gridline.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Accent colour per constructor id (Jolpica ids). These are our own stylised hues, chosen to be distinguishable
 * from each other in both themes and loosely evocative of each team's liveries. They are not official team colours
 * and no team imagery is used. Unknown ids get a stable hash-derived hue.
 */
private val TeamPalette: Map<String, Color> = mapOf(
    "red_bull" to Color(0xFF4C6FFF),
    "rb" to Color(0xFF9AA8FF),
    "alphatauri" to Color(0xFF6E80E0),
    "toro_rosso" to Color(0xFF5D6FD0),
    "ferrari" to Color(0xFFE5334B),
    "mercedes" to Color(0xFF22CDB8),
    "mclaren" to Color(0xFFFF8A1F),
    "aston_martin" to Color(0xFF0E9F73),
    "alpine" to Color(0xFFEC6BB5),
    "williams" to Color(0xFF38A8F8),
    "haas" to Color(0xFF94A3B8),
    "sauber" to Color(0xFF5BD66B),
    "alfa" to Color(0xFFB91C4B),
    "renault" to Color(0xFFFFD43B),
    "racing_point" to Color(0xFFF472B6),
    "force_india" to Color(0xFFF9A8D4),
    "lotus_f1" to Color(0xFFCA8A04),
    "cadillac" to Color(0xFFFFC53D),
    "audi" to Color(0xFFB45F2B),
)

/** Deterministic accent colour for a constructor id; see [TeamPalette]. */
fun teamColor(constructorId: String): Color = TeamPalette[constructorId] ?: run {
    var hash = 7
    constructorId.forEach { hash = hash * 31 + it.code }
    Color.hsv((((hash % 360) + 360) % 360).toFloat(), 0.55f, 0.85f)
}
