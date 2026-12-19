package app.gridline.ui.common

/** Whether the user's system is set to a 24-hour clock (true) or AM/PM (false). */
expect fun systemUses24HourClock(): Boolean

enum class UiPlatform { Android, Ios, Desktop }

/** Used to pick platform-native conventions (navigation bar style, transitions, title alignment). */
expect val currentPlatform: UiPlatform
