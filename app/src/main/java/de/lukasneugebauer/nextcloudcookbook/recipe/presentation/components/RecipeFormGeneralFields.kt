package de.lukasneugebauer.nextcloudcookbook.recipe.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import de.lukasneugebauer.nextcloudcookbook.R
import de.lukasneugebauer.nextcloudcookbook.core.presentation.components.AuthorizedImage
import de.lukasneugebauer.nextcloudcookbook.core.presentation.components.DefaultOutlinedTextField
import de.lukasneugebauer.nextcloudcookbook.core.presentation.components.Gap
import de.lukasneugebauer.nextcloudcookbook.core.presentation.components.ImagePlaceholder
import de.lukasneugebauer.nextcloudcookbook.core.util.UiText
import de.lukasneugebauer.nextcloudcookbook.recipe.domain.model.Recipe

@Composable
internal fun Name(
    recipe: Recipe,
    modifier: Modifier,
    onNameChanged: (name: String) -> Unit,
) {
    val focusManager = LocalFocusManager.current

    DefaultOutlinedTextField(
        value = recipe.name,
        onValueChange = onNameChanged,
        modifier = modifier,
        label = { Text(text = stringResource(R.string.recipe_name)) },
        keyboardOptions =
            KeyboardOptions.Default.copy(
                imeAction = ImeAction.Next,
            ),
        keyboardActions =
            KeyboardActions(
                onNext = {
                    focusManager.moveFocus(FocusDirection.Down)
                },
            ),
        singleLine = true,
    )
}

@Composable
internal fun Description(
    recipe: Recipe,
    modifier: Modifier,
    onDescriptionChanged: (description: String) -> Unit,
) {
    DefaultOutlinedTextField(
        value = recipe.description,
        onValueChange = onDescriptionChanged,
        modifier = modifier,
        label = { Text(text = stringResource(R.string.recipe_description)) },
    )
}

@Composable
internal fun Url(
    recipe: Recipe,
    modifier: Modifier,
    onUrlChanged: (url: String) -> Unit,
) {
    val focusManager = LocalFocusManager.current

    DefaultOutlinedTextField(
        value = recipe.url,
        onValueChange = onUrlChanged,
        modifier = modifier,
        label = { Text(text = stringResource(R.string.recipe_form_source_url)) },
        keyboardOptions =
            KeyboardOptions.Default.copy(
                imeAction = ImeAction.Next,
            ),
        keyboardActions =
            KeyboardActions(
                onNext = {
                    focusManager.moveFocus(FocusDirection.Down)
                },
            ),
        singleLine = true,
    )
}

@Composable
internal fun ImageOrigin(
    recipe: Recipe,
    modifier: Modifier,
    imageUploadError: UiText?,
    onImageOriginChanged: (imageOrigin: String) -> Unit,
) {
    val focusManager = LocalFocusManager.current

    DefaultOutlinedTextField(
        value = recipe.imageOrigin,
        onValueChange = onImageOriginChanged,
        modifier = modifier,
        label = { Text(text = stringResource(R.string.recipe_form_image_url)) },
        trailingIcon = {
            Icon(
                imageVector = Icons.Outlined.Link,
                contentDescription = null,
            )
        },
        errorText = imageUploadError?.asString(),
        keyboardOptions =
            KeyboardOptions.Default.copy(
                imeAction = ImeAction.Next,
            ),
        keyboardActions =
            KeyboardActions(
                onNext = {
                    focusManager.moveFocus(FocusDirection.Down)
                },
            ),
        singleLine = true,
    )
}

/**
 * Top of the form: the recipe's picture (or the grey placeholder) with two buttons to pick one
 * from the phone's gallery or to take a new photo.
 */
@Composable
internal fun RecipeFormImage(
    recipe: Recipe,
    isImageUploading: Boolean,
    onPickImageClick: () -> Unit,
    onTakePhotoClick: () -> Unit,
    onWebImageChosen: (url: String) -> Unit,
    onNoBrowser: () -> Unit,
    modifier: Modifier,
) {
    // The server only gives a picture address for the picture the recipe had when the form was
    // opened. Once another picture is chosen, it can only be shown after saving.
    val initialImageOrigin = remember { recipe.imageOrigin }
    val showCurrentImage =
        recipe.imageUrl.isNotBlank() &&
            recipe.imageOrigin.isNotBlank() &&
            recipe.imageOrigin == initialImageOrigin
    val hasNewImage = recipe.imageOrigin.isNotBlank() && !showCurrentImage
    // A picture chosen on the internet can be shown right away, from its own address.
    val webImageUrl =
        recipe.imageOrigin.takeIf {
            hasNewImage && (it.startsWith("https://", ignoreCase = true) || it.startsWith("http://", ignoreCase = true))
        }

    Column(modifier = modifier) {
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(MaterialTheme.shapes.medium),
            contentAlignment = Alignment.Center,
        ) {
            if (showCurrentImage && !isImageUploading) {
                AuthorizedImage(
                    imageUrl = recipe.imageUrl,
                    contentDescription = null,
                    modifier = Modifier.matchParentSize(),
                )
            } else {
                ImagePlaceholder(
                    contentDescription = null,
                    modifier = Modifier.matchParentSize(),
                )
            }
            if (webImageUrl != null && !isImageUploading) {
                // Plain request, without the Nextcloud sign-in: the picture comes from another site.
                AsyncImage(
                    model = webImageUrl,
                    contentDescription = null,
                    modifier = Modifier.matchParentSize(),
                    contentScale = ContentScale.Crop,
                )
            }
            if (isImageUploading) {
                CircularProgressIndicator()
            } else if (hasNewImage && webImageUrl == null) {
                Surface(
                    modifier =
                        Modifier
                            .align(Alignment.BottomCenter)
                            .padding(dimensionResource(id = R.dimen.padding_s)),
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.surface,
                ) {
                    Text(
                        text = stringResource(R.string.recipe_form_image_pending),
                        modifier =
                            Modifier.padding(
                                horizontal = dimensionResource(id = R.dimen.padding_s),
                                vertical = dimensionResource(id = R.dimen.padding_xs),
                            ),
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        }
        Gap(size = dimensionResource(id = R.dimen.padding_s))
        Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_s))) {
            OutlinedButton(
                onClick = onPickImageClick,
                modifier = Modifier.weight(1f),
                enabled = !isImageUploading,
            ) {
                Icon(
                    imageVector = Icons.Outlined.PhotoLibrary,
                    contentDescription = null,
                    modifier = Modifier.size(ButtonDefaults.IconSize),
                )
                Gap(size = ButtonDefaults.IconSpacing)
                Text(
                    text = stringResource(R.string.recipe_form_gallery),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            OutlinedButton(
                onClick = onTakePhotoClick,
                modifier = Modifier.weight(1f),
                enabled = !isImageUploading,
            ) {
                Icon(
                    imageVector = Icons.Outlined.PhotoCamera,
                    contentDescription = null,
                    modifier = Modifier.size(ButtonDefaults.IconSize),
                )
                Gap(size = ButtonDefaults.IconSpacing)
                Text(
                    text = stringResource(R.string.recipe_form_camera),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Gap(size = dimensionResource(id = R.dimen.padding_s))
        RecipeFormWebImageSearch(
            recipeName = recipe.name,
            enabled = !isImageUploading,
            onUseImage = onWebImageChosen,
            onNoBrowser = onNoBrowser,
        )
    }
}
