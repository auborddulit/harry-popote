package de.lukasneugebauer.nextcloudcookbook.recipe.presentation.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import de.lukasneugebauer.nextcloudcookbook.R
import de.lukasneugebauer.nextcloudcookbook.recipe.data.dto.RecipeConflictDto
import de.lukasneugebauer.nextcloudcookbook.recipe.presentation.detail.BANNER_MARGIN
import io.github.auborddulit.kit.BandeauHote
import io.github.auborddulit.kit.montrer

@Composable
fun ConflictSnackbar(
    conflictingRecipeName: String?,
    conflictingRecipeId: String?,
    onViewOriginal: (String) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val actionLabelText = stringResource(id = R.string.banner_action_view_original)
    val recipeExistsMessage =
        RecipeConflictDto(
            id = conflictingRecipeId,
            name = conflictingRecipeName.orEmpty(),
        ).toUiText().asString()

    LaunchedEffect(conflictingRecipeName, conflictingRecipeId) {
        if (conflictingRecipeName != null) {
            val isTouched =
                snackbarHostState.montrer(
                    message = recipeExistsMessage,
                    action = if (conflictingRecipeId != null) actionLabelText else null,
                    long = true,
                )
            if (isTouched && conflictingRecipeId != null) onViewOriginal(conflictingRecipeId)
            onDismiss()
        } else {
            snackbarHostState.currentSnackbarData?.dismiss()
        }
    }

    BandeauHote(etat = snackbarHostState, modifier = modifier.padding(bottom = BANNER_MARGIN))
}
