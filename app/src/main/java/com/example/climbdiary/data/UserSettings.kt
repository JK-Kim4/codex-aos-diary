package com.example.climbdiary.data

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK
}

enum class FontOption {
    SYSTEM,
    SANS_SERIF,
    SERIF,
    MONOSPACE,
    CURSIVE,
    CUSTOM
}

data class UserSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val showCalendarMarkers: Boolean = true,
    val textSizeSp: Float = 16f,
    val fontOption: FontOption = FontOption.SYSTEM,
    val customFontUri: String? = null
)
