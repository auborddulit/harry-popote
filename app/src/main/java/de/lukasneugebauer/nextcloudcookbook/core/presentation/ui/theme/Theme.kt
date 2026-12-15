package de.lukasneugebauer.nextcloudcookbook.core.presentation.ui.theme

import android.content.Context
import android.os.Build
import androidx.annotation.ChecksSdkIntAtLeast
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import de.lukasneugebauer.nextcloudcookbook.core.domain.model.AccentColor

/** Wallpaper colors ("Phone" accent) exist from Android 12 on. */
@ChecksSdkIntAtLeast(api = Build.VERSION_CODES.S)
fun isDynamicColorAvailable(): Boolean = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

fun AccentColor.palette(): AccentPalette =
    when (this) {
        AccentColor.Phone, AccentColor.TerraCotta -> TerraCottaPalette
        AccentColor.Olive -> OlivePalette
        AccentColor.Slate -> SlatePalette
        AccentColor.Plum -> PlumPalette
        AccentColor.Mustard -> MustardPalette
    }

private fun lightScheme(tones: AccentTones): ColorScheme =
    lightColorScheme(
        primary = tones.primary,
        onPrimary = tones.onPrimary,
        primaryContainer = tones.primaryContainer,
        onPrimaryContainer = tones.onPrimaryContainer,
        inversePrimary = tones.primaryContainer,
        secondary = tones.primary,
        onSecondary = tones.onPrimary,
        secondaryContainer = tones.primaryContainer,
        onSecondaryContainer = tones.onPrimaryContainer,
        tertiary = tones.primary,
        onTertiary = tones.onPrimary,
        tertiaryContainer = tones.primaryContainer,
        onTertiaryContainer = tones.onPrimaryContainer,
    ).withNeutrals(darkTheme = false)

private fun darkScheme(tones: AccentTones): ColorScheme =
    darkColorScheme(
        primary = tones.primary,
        onPrimary = tones.onPrimary,
        primaryContainer = tones.primaryContainer,
        onPrimaryContainer = tones.onPrimaryContainer,
        inversePrimary = tones.primaryContainer,
        secondary = tones.primary,
        onSecondary = tones.onPrimary,
        secondaryContainer = tones.primaryContainer,
        onSecondaryContainer = tones.onPrimaryContainer,
        tertiary = tones.primary,
        onTertiary = tones.onPrimary,
        tertiaryContainer = tones.primaryContainer,
        onTertiaryContainer = tones.onPrimaryContainer,
    ).withNeutrals(darkTheme = true)

/** Replaces backgrounds and surfaces with pure white / pure black and neutral greys. */
private fun ColorScheme.withNeutrals(darkTheme: Boolean): ColorScheme =
    if (darkTheme) {
        copy(
            background = DarkNeutrals.background,
            onBackground = DarkNeutrals.onBackground,
            surface = DarkNeutrals.background,
            onSurface = DarkNeutrals.onBackground,
            surfaceVariant = DarkNeutrals.surfaceVariant,
            onSurfaceVariant = DarkNeutrals.onSurfaceVariant,
            surfaceTint = DarkNeutrals.onSurfaceVariant,
            inverseSurface = DarkNeutrals.inverseSurface,
            inverseOnSurface = DarkNeutrals.inverseOnSurface,
            outline = DarkNeutrals.outline,
            outlineVariant = DarkNeutrals.outlineVariant,
            surfaceBright = DarkNeutrals.surfaceBright,
            surfaceDim = DarkNeutrals.background,
            surfaceContainerLowest = DarkNeutrals.surfaceContainerLowest,
            surfaceContainerLow = DarkNeutrals.surfaceContainerLow,
            surfaceContainer = DarkNeutrals.surfaceContainer,
            surfaceContainerHigh = DarkNeutrals.surfaceContainerHigh,
            surfaceContainerHighest = DarkNeutrals.surfaceContainerHighest,
            error = DarkNeutrals.error,
            onError = DarkNeutrals.onError,
            errorContainer = DarkNeutrals.errorContainer,
            onErrorContainer = DarkNeutrals.onErrorContainer,
        )
    } else {
        copy(
            background = LightNeutrals.background,
            onBackground = LightNeutrals.onBackground,
            surface = LightNeutrals.background,
            onSurface = LightNeutrals.onBackground,
            surfaceVariant = LightNeutrals.surfaceVariant,
            onSurfaceVariant = LightNeutrals.onSurfaceVariant,
            surfaceTint = LightNeutrals.onSurfaceVariant,
            inverseSurface = LightNeutrals.inverseSurface,
            inverseOnSurface = LightNeutrals.inverseOnSurface,
            outline = LightNeutrals.outline,
            outlineVariant = LightNeutrals.outlineVariant,
            surfaceBright = LightNeutrals.background,
            surfaceDim = LightNeutrals.surfaceDim,
            surfaceContainerLowest = LightNeutrals.surfaceContainerLowest,
            surfaceContainerLow = LightNeutrals.surfaceContainerLow,
            surfaceContainer = LightNeutrals.surfaceContainer,
            surfaceContainerHigh = LightNeutrals.surfaceContainerHigh,
            surfaceContainerHighest = LightNeutrals.surfaceContainerHighest,
            error = LightNeutrals.error,
            onError = LightNeutrals.onError,
            errorContainer = LightNeutrals.errorContainer,
            onErrorContainer = LightNeutrals.onErrorContainer,
        )
    }

/** Builds the color scheme for an accent. Used by the theme and by the accent swatches. */
fun colorSchemeFor(
    accentColor: AccentColor,
    darkTheme: Boolean,
    context: Context,
): ColorScheme =
    if (accentColor == AccentColor.Phone && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val dynamic = if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        dynamic.withNeutrals(darkTheme)
    } else {
        val palette = accentColor.palette()
        if (darkTheme) darkScheme(palette.dark) else lightScheme(palette.light)
    }

@Composable
fun NextcloudCookbookTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    accentColor: AccentColor = AccentColor.DEFAULT,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current

    MaterialTheme(
        colorScheme = colorSchemeFor(accentColor, darkTheme, context),
        typography = Typography,
        shapes = Shapes,
        content = content,
    )
}
