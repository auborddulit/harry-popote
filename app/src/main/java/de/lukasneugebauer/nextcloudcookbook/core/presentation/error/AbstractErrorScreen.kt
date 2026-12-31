package de.lukasneugebauer.nextcloudcookbook.core.presentation.error

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import de.lukasneugebauer.nextcloudcookbook.R
import de.lukasneugebauer.nextcloudcookbook.core.presentation.ui.theme.NextcloudCookbookTheme
import de.lukasneugebauer.nextcloudcookbook.core.util.UiText
import io.github.auborddulit.kit.EcranVide

/** The empty screen of the graphics kit, in the middle of the room left: nothing to show, or an error. */
@Composable
fun AbstractErrorScreen(
    uiText: UiText,
    modifier: Modifier = Modifier,
    icon: ImageVector = Icons.Outlined.WarningAmber,
    details: String? = null,
    onRetryClick: (() -> Unit)? = null,
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        EcranVide(
            icone = rememberVectorPainter(icon),
            titre = uiText.asString(),
            // Scrolls when the text is very large or the phone is on its side.
            modifier = Modifier.verticalScroll(rememberScrollState()),
            texte = details,
            action = onRetryClick?.let { stringResource(R.string.error_retry) },
            onAction = { onRetryClick?.invoke() },
        )
    }
}

@Composable
@Preview
private fun UnknownErrorScreenPreview() {
    NextcloudCookbookTheme {
        AbstractErrorScreen(uiText = UiText.StringResource(R.string.error_unknown), onRetryClick = {})
    }
}
