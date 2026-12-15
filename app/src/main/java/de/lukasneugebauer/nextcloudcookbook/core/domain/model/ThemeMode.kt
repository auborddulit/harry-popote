package de.lukasneugebauer.nextcloudcookbook.core.domain.model

/**
 * Light or dark appearance chosen in the settings. [System] follows the phone setting.
 */
enum class ThemeMode(
    val key: String,
) {
    System("system"),
    Light("light"),
    Dark("dark"),
    ;

    companion object {
        val DEFAULT = System

        fun fromKey(key: String?): ThemeMode = entries.firstOrNull { it.key == key } ?: DEFAULT
    }
}
