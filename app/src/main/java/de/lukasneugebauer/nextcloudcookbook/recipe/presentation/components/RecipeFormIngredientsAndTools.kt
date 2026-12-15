package de.lukasneugebauer.nextcloudcookbook.recipe.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import de.lukasneugebauer.nextcloudcookbook.R
import de.lukasneugebauer.nextcloudcookbook.core.presentation.components.DefaultOutlinedTextField
import de.lukasneugebauer.nextcloudcookbook.core.presentation.ui.theme.NextcloudCookbookTheme
import de.lukasneugebauer.nextcloudcookbook.recipe.domain.model.Recipe
import sh.calvin.reorderable.ReorderableColumn

@Composable
internal fun Ingredients(
    recipe: Recipe,
    onIngredientChanged: (index: Int, ingredient: String) -> Unit,
    onIngredientDeleted: (index: Int) -> Unit,
    onAddIngredient: () -> Unit,
    onSwapIngredient: (fromIndex: Int, toIndex: Int) -> Unit,
) {
    val focusManager = LocalFocusManager.current

    FormSectionTitle(
        text = stringResource(id = R.string.recipe_ingredients),
        count = recipe.ingredients.size,
    )
    ReorderableColumn(
        list = recipe.ingredients,
        onSettle = { fromIndex, toIndex ->
            onSwapIngredient.invoke(fromIndex, toIndex)
        },
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_s)),
    ) { index, ingredient, isDragging ->
        key(ingredient.id) {
            val itemLabel = stringResource(id = R.string.recipe_ingredient) + " ${index + 1}"
            Row(
                modifier =
                    if (isDragging) {
                        Modifier.background(
                            color = MaterialTheme.colorScheme.surfaceContainerHighest,
                            shape = MaterialTheme.shapes.small,
                        )
                    } else {
                        Modifier
                    },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    modifier = Modifier.draggableHandle(),
                    onClick = {},
                ) {
                    Icon(
                        imageVector = Icons.Default.DragHandle,
                        contentDescription = stringResource(R.string.common_reorder),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                DefaultOutlinedTextField(
                    value = ingredient.value,
                    onValueChange = { onIngredientChanged.invoke(index, it) },
                    modifier =
                        Modifier
                            .padding(end = dimensionResource(R.dimen.padding_m))
                            .fillMaxWidth()
                            .semantics { contentDescription = itemLabel },
                    placeholder = { Text(text = itemLabel) },
                    trailingIcon = {
                        IconButton(onClick = { onIngredientDeleted.invoke(index) }) {
                            Icon(
                                imageVector = Icons.Outlined.Delete,
                                contentDescription = stringResource(R.string.recipe_ingredient_delete),
                            )
                        }
                    },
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
        }
    }
    FilledTonalButton(
        onClick = onAddIngredient,
        modifier = AddButtonModifier,
    ) {
        Icon(
            imageVector = Icons.Default.Add,
            contentDescription = null,
        )
        Text(text = stringResource(R.string.recipe_ingredient_add))
    }
}

@Composable
internal fun Tools(
    recipe: Recipe,
    onToolChanged: (index: Int, tool: String) -> Unit,
    onToolDeleted: (index: Int) -> Unit,
    onAddTool: () -> Unit,
    onSwapTool: (fromIndex: Int, toIndex: Int) -> Unit,
) {
    val focusManager = LocalFocusManager.current

    FormSectionTitle(
        text = stringResource(id = R.string.recipe_tools),
        count = recipe.tools.size,
    )
    ReorderableColumn(
        list = recipe.tools,
        onSettle = { fromIndex, toIndex ->
            onSwapTool.invoke(fromIndex, toIndex)
        },
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_s)),
    ) { index, tool, isDragging ->
        key(tool.id) {
            val itemLabel = stringResource(id = R.string.recipe_tool) + " ${index + 1}"
            Row(
                modifier =
                    if (isDragging) {
                        Modifier.background(
                            color = MaterialTheme.colorScheme.surfaceContainerHighest,
                            shape = MaterialTheme.shapes.small,
                        )
                    } else {
                        Modifier
                    },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    modifier = Modifier.draggableHandle(),
                    onClick = {},
                ) {
                    Icon(
                        imageVector = Icons.Default.DragHandle,
                        contentDescription = stringResource(R.string.common_reorder),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                DefaultOutlinedTextField(
                    value = tool.value,
                    onValueChange = { onToolChanged.invoke(index, it) },
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(end = dimensionResource(R.dimen.padding_m))
                            .semantics { contentDescription = itemLabel },
                    placeholder = { Text(text = itemLabel) },
                    trailingIcon = {
                        IconButton(onClick = { onToolDeleted.invoke(index) }) {
                            Icon(
                                imageVector = Icons.Outlined.Delete,
                                contentDescription = stringResource(R.string.recipe_tool_delete),
                            )
                        }
                    },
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
        }
    }
    FilledTonalButton(
        onClick = onAddTool,
        modifier = AddButtonModifier,
    ) {
        Icon(
            imageVector = Icons.Default.Add,
            contentDescription = null,
        )
        Text(text = stringResource(R.string.recipe_tool_add))
    }
}

/** "Add …" buttons line up with the text boxes, after the drag handles. */
internal val AddButtonModifier =
    Modifier.padding(start = 48.dp, top = 8.dp, end = 16.dp, bottom = 16.dp)

@Preview(showBackground = true)
@Composable
private fun IngredientsPreview() {
    NextcloudCookbookTheme {
        Column {
            Ingredients(
                recipe = MockedRecipe,
                onIngredientChanged = { _, _ -> },
                onIngredientDeleted = {},
                onAddIngredient = {},
                onSwapIngredient = { _, _ -> },
            )
        }
    }
}
