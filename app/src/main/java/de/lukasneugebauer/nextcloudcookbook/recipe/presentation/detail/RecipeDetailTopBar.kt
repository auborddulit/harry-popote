package de.lukasneugebauer.nextcloudcookbook.recipe.presentation.detail

import android.content.Context
import android.content.Intent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.AddShoppingCart
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import de.lukasneugebauer.nextcloudcookbook.R
import de.lukasneugebauer.nextcloudcookbook.core.util.openInBrowser
import de.lukasneugebauer.nextcloudcookbook.recipe.domain.model.Recipe

/**
 * Round buttons over the picture. Once the picture has scrolled away ([isSolid]), the bar gets
 * the background color and shows the recipe name.
 */
@Composable
internal fun RecipeDetailTopBar(
    recipe: Recipe,
    isSolid: Boolean,
    onNavIconClick: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    shareText: String,
    modifier: Modifier = Modifier,
    isFavorite: Boolean = false,
    onFavoriteClick: () -> Unit = {},
    onAddToShoppingListClick: (() -> Unit)? = null,
) {
    val context = LocalContext.current
    var expanded by remember { mutableStateOf(false) }

    fun shareRecipe() {
        val sendIntent: Intent =
            Intent().apply {
                action = Intent.ACTION_SEND
                putExtra(Intent.EXTRA_TEXT, shareText)
                putExtra(Intent.EXTRA_TITLE, recipe.name)
                type = "text/plain"
            }

        val shareIntent = Intent.createChooser(sendIntent, null)
        context.startActivity(shareIntent)
    }

    val containerColor by animateColorAsState(
        targetValue = if (isSolid) MaterialTheme.colorScheme.background else Color.Transparent,
        label = "topBarContainer",
    )
    val titleAlpha by animateFloatAsState(
        targetValue = if (isSolid) 1f else 0f,
        label = "topBarTitle",
    )
    val buttonColors =
        IconButtonDefaults.iconButtonColors(
            containerColor =
                if (isSolid) {
                    MaterialTheme.colorScheme.surfaceContainer
                } else {
                    MaterialTheme.colorScheme.background.copy(alpha = 0.92f)
                },
            contentColor = MaterialTheme.colorScheme.onSurface,
        )

    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .background(containerColor)
                .statusBarsPadding()
                .height(64.dp)
                .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onNavIconClick, colors = buttonColors) {
            Icon(
                Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = stringResource(id = R.string.common_back),
            )
        }
        Box(
            modifier =
                Modifier
                    .weight(1f)
                    .padding(horizontal = 8.dp),
        ) {
            if (titleAlpha > 0f) {
                Text(
                    text = recipe.name,
                    modifier = Modifier.alpha(titleAlpha),
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        onAddToShoppingListClick?.let { onClick ->
            IconButton(onClick = onClick, colors = buttonColors) {
                Icon(
                    Icons.Outlined.AddShoppingCart,
                    contentDescription = stringResource(id = R.string.shopping_add),
                )
            }
        }
        IconButton(onClick = onFavoriteClick, colors = buttonColors) {
            if (isFavorite) {
                Icon(
                    Icons.Filled.Favorite,
                    contentDescription = stringResource(id = R.string.recipe_favorite_remove),
                    tint = MaterialTheme.colorScheme.primary,
                )
            } else {
                Icon(
                    Icons.Outlined.FavoriteBorder,
                    contentDescription = stringResource(id = R.string.recipe_favorite_add),
                )
            }
        }
        IconButton(onClick = { shareRecipe() }, colors = buttonColors) {
            Icon(
                Icons.Default.Share,
                contentDescription = stringResource(id = R.string.common_share),
            )
        }
        Box {
            IconButton(onClick = { expanded = true }, colors = buttonColors) {
                Icon(
                    Icons.Filled.MoreVert,
                    contentDescription = stringResource(id = R.string.common_more),
                )
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                DropDownMenuItemOpenSource(context, recipe.url)
                DropDownMenuItemEdit {
                    expanded = false
                    onEditClick()
                }
                DropDownMenuItemDelete {
                    expanded = false
                    onDeleteClick()
                }
            }
        }
    }
}

@Composable
internal fun DropDownMenuItemOpenSource(
    context: Context,
    recipeUrl: String,
) {
    if (recipeUrl.isNotBlank()) {
        DropdownMenuItem(
            onClick = { recipeUrl.toUri().openInBrowser(context) },
            text = { Text(stringResource(id = R.string.recipe_more_menu_share)) },
        )
    }
}

@Composable
internal fun DropDownMenuItemEdit(onClick: () -> Unit) {
    DropdownMenuItem(
        onClick = onClick,
        text = { Text(text = stringResource(id = R.string.recipe_more_menu_edit)) },
    )
}

@Composable
internal fun DropDownMenuItemDelete(onClick: () -> Unit) {
    DropdownMenuItem(
        onClick = onClick,
        text = { Text(text = stringResource(id = R.string.recipe_more_menu_delete)) },
    )
}
