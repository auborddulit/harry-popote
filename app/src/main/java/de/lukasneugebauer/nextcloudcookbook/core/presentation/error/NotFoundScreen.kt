package de.lukasneugebauer.nextcloudcookbook.core.presentation.error

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import de.lukasneugebauer.nextcloudcookbook.R
import de.lukasneugebauer.nextcloudcookbook.core.presentation.ui.theme.NextcloudCookbookTheme
import de.lukasneugebauer.nextcloudcookbook.core.util.UiText

@Composable
fun NotFoundScreen() {
    AbstractErrorScreen(
        uiText = UiText.StringResource(R.string.error_no_recipes_found),
        icon = Icons.AutoMirrored.Outlined.MenuBook,
    )
}

@Preview
@Composable
fun NotFoundScreenPreview() {
    NextcloudCookbookTheme {
        NotFoundScreen()
    }
}
