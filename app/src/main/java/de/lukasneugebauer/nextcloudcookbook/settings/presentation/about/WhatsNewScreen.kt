package de.lukasneugebauer.nextcloudcookbook.settings.presentation.about

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import de.lukasneugebauer.nextcloudcookbook.core.presentation.MainGraph
import de.lukasneugebauer.nextcloudcookbook.core.presentation.components.HideBottomNavigation
import io.github.auborddulit.kit.EcranQuoiDeNeuf

/** "What's new": the CHANGELOG.md of the repository, shown by the graphics kit without the Internet. */
@Destination<MainGraph>
@Composable
fun AnimatedVisibilityScope.WhatsNewScreen(navigator: DestinationsNavigator) {
    HideBottomNavigation()
    KitScreen {
        EcranQuoiDeNeuf(onRetour = { navigator.navigateUp() })
    }
}

/** The background behind a whole screen of the graphics kit, which has its own title bar. */
@Composable
internal fun KitScreen(content: @Composable () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
        content = content,
    )
}
