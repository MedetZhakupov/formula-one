package app.gridline.ui.common

import platform.Foundation.NSDateFormatter
import platform.Foundation.NSLocale
import platform.Foundation.currentLocale

actual fun systemUses24HourClock(): Boolean {
    // The "j" template resolves to the locale's preferred hour format; 12-hour formats contain the "a" (AM/PM) marker.
    val format = NSDateFormatter.dateFormatFromTemplate("j", options = 0u, locale = NSLocale.currentLocale) ?: return true
    return !format.contains("a")
}
actual val currentPlatform: UiPlatform = UiPlatform.Ios
