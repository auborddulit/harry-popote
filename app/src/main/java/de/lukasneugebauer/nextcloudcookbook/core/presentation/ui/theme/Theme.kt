package de.lukasneugebauer.nextcloudcookbook.core.presentation.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import io.github.auborddulit.kit.Accent
import io.github.auborddulit.kit.KitTheme
import io.github.auborddulit.kit.ModeTheme

/**
 * The colors come from the graphics kit shared by all the apps ([KitTheme]): pure white or pure
 * black backgrounds, and the accent chosen in the settings ("System" = the phone's colors).
 * The app keeps its own text sizes and shapes for now.
 */
@Composable
fun NextcloudCookbookTheme(
    mode: ModeTheme = ModeTheme.SYSTEME,
    accent: Accent = Accent.SYSTEME,
    content: @Composable () -> Unit,
) {
    KitTheme(mode = mode, accent = accent) {
        MaterialTheme(
            colorScheme = MaterialTheme.colorScheme,
            typography = Typography,
            shapes = Shapes,
            content = content,
        )
    }
}
