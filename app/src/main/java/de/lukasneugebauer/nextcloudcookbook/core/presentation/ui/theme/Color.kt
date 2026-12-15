package de.lukasneugebauer.nextcloudcookbook.core.presentation.ui.theme

import androidx.compose.ui.graphics.Color

/** The four accent tones used by one palette, for either light or dark mode. */
data class AccentTones(
    val primary: Color,
    val onPrimary: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color,
)

/** An accent palette: tones for light mode and for dark mode. */
data class AccentPalette(
    val light: AccentTones,
    val dark: AccentTones,
)

private val OnLightAccent = Color(0xFFFFFFFF)
private val OnDarkAccent = Color(0xFF000000)

val TerraCottaPalette =
    AccentPalette(
        light = AccentTones(Color(0xFF9C4A1F), OnLightAccent, Color(0xFFFFDBCB), Color(0xFF3A1200)),
        dark = AccentTones(Color(0xFFFFB596), OnDarkAccent, Color(0xFF7B3010), Color(0xFFFFDBCB)),
    )

val OlivePalette =
    AccentPalette(
        light = AccentTones(Color(0xFF56682A), OnLightAccent, Color(0xFFD8EDA6), Color(0xFF161F00)),
        dark = AccentTones(Color(0xFFBCD28C), OnDarkAccent, Color(0xFF3E5014), Color(0xFFD8EDA6)),
    )

val SlatePalette =
    AccentPalette(
        light = AccentTones(Color(0xFF37617A), OnLightAccent, Color(0xFFC6E7FF), Color(0xFF001E2E)),
        dark = AccentTones(Color(0xFFA1CCE7), OnDarkAccent, Color(0xFF1C4961), Color(0xFFC6E7FF)),
    )

val PlumPalette =
    AccentPalette(
        light = AccentTones(Color(0xFF7D4479), OnLightAccent, Color(0xFFFFD6F8), Color(0xFF33002F)),
        dark = AccentTones(Color(0xFFEEB4E6), OnDarkAccent, Color(0xFF622C5F), Color(0xFFFFD6F8)),
    )

val MustardPalette =
    AccentPalette(
        light = AccentTones(Color(0xFF755B00), OnLightAccent, Color(0xFFFFDF92), Color(0xFF241A00)),
        dark = AccentTones(Color(0xFFECC248), OnDarkAccent, Color(0xFF584400), Color(0xFFFFDF92)),
    )

// Neutral colors: pure white / pure black backgrounds with grey (untinted) surfaces.
object LightNeutrals {
    val background = Color(0xFFFFFFFF)
    val onBackground = Color(0xFF1A1A1A)
    val surfaceVariant = Color(0xFFE8E8E8)
    val onSurfaceVariant = Color(0xFF5C5C5C)
    val outline = Color(0xFF8A8A8A)
    val outlineVariant = Color(0xFFD9D9D9)
    val surfaceContainerLowest = Color(0xFFFFFFFF)
    val surfaceContainerLow = Color(0xFFF8F8F8)
    val surfaceContainer = Color(0xFFF3F3F3)
    val surfaceContainerHigh = Color(0xFFEDEDED)
    val surfaceContainerHighest = Color(0xFFE8E8E8)
    val surfaceDim = Color(0xFFE0E0E0)
    val inverseSurface = Color(0xFF2E2E2E)
    val inverseOnSurface = Color(0xFFF2F2F2)
    val error = Color(0xFFBA1A1A)
    val onError = Color(0xFFFFFFFF)
    val errorContainer = Color(0xFFFFDAD6)
    val onErrorContainer = Color(0xFF410002)
}

object DarkNeutrals {
    val background = Color(0xFF000000)
    val onBackground = Color(0xFFEDEDED)
    val surfaceVariant = Color(0xFF262626)
    val onSurfaceVariant = Color(0xFFB3B3B3)
    val outline = Color(0xFF8C8C8C)
    val outlineVariant = Color(0xFF333333)
    val surfaceContainerLowest = Color(0xFF000000)
    val surfaceContainerLow = Color(0xFF0E0E0E)
    val surfaceContainer = Color(0xFF151515)
    val surfaceContainerHigh = Color(0xFF1E1E1E)
    val surfaceContainerHighest = Color(0xFF262626)
    val surfaceBright = Color(0xFF2A2A2A)
    val inverseSurface = Color(0xFFE6E6E6)
    val inverseOnSurface = Color(0xFF1A1A1A)
    val error = Color(0xFFFFB4AB)
    val onError = Color(0xFF690005)
    val errorContainer = Color(0xFF93000A)
    val onErrorContainer = Color(0xFFFFDAD6)
}
