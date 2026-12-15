package de.lukasneugebauer.nextcloudcookbook.core.domain.model

/**
 * Accent color chosen in the settings. [Phone] uses the wallpaper colors (Android 12+),
 * the other values are fixed palettes. Backgrounds always stay pure white or pure black.
 */
enum class AccentColor(
    val key: String,
) {
    Phone("phone"),
    TerraCotta("terracotta"),
    Olive("olive"),
    Slate("slate"),
    Plum("plum"),
    Mustard("mustard"),
    ;

    companion object {
        val DEFAULT = Phone

        fun fromKey(key: String?): AccentColor = entries.firstOrNull { it.key == key } ?: DEFAULT
    }
}
