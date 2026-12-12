package com.ilfforever.fujisync.ui.model

/** How the app picks its colours. [Auto] follows the phone: light by day, dark at night. */
enum class ThemeMode(val label: String) {
    Auto("Auto"),
    Light("Light"),
    Dark("Dark"),
    Amoled("AMOLED");

    companion object {
        fun fromName(name: String?): ThemeMode = entries.firstOrNull { it.name == name } ?: Dark
    }
}
