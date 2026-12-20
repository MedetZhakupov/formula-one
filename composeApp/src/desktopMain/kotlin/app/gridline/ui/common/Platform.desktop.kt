package app.gridline.ui.common

import java.text.DateFormat
import java.text.SimpleDateFormat

actual fun systemUses24HourClock(): Boolean {
    val pattern = (DateFormat.getTimeInstance(DateFormat.SHORT) as? SimpleDateFormat)?.toPattern() ?: return true
    return !pattern.contains('a')
}
actual val currentPlatform: UiPlatform = UiPlatform.Desktop
