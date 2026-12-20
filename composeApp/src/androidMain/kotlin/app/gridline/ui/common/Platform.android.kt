package app.gridline.ui.common

import android.content.Context
import android.text.format.DateFormat
import org.koin.mp.KoinPlatformTools

actual fun systemUses24HourClock(): Boolean {
    val context = KoinPlatformTools.defaultContext().getOrNull()?.getOrNull<Context>() ?: return true
    return DateFormat.is24HourFormat(context)
}
actual val currentPlatform: UiPlatform = UiPlatform.Android
