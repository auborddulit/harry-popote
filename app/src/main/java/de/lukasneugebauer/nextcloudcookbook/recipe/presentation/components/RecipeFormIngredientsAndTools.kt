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
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import de.lukasneugebauer.nextcloudcookbook.R
import de.lukasneugebauer.nextcloudcookbook.core.presentation.components.DefaultButton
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

    Text(
        text = stringResource(id = R.string.recipe_ingredients),
        modifier = Modifier.padding(start = dimensionResource(R.dimen.padding_m)),
        style = MaterialTheme.typography.headlineSmall,
    )
    ReorderableColumn(
        list = recipe.ingredients,
        onSettle = { fromIndex, toIndex ->
            onSwapIngredient.invoke(fromIndex, toIndex)
        },
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_m)),
    ) { index, ingredient, isDragging ->
        key(ingredient.id) {
            Row(
                modifier =
                    if (isDragging) {
                        Modifier.background(color = Color.Yellow.copy(alpha = 0.5f))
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
                    )
                }
                DefaultOutlinedTextField(
                    value = ingredient.value,
                    onValueChange = { onIngredientChanged.invoke(index, it) },
                    modifier =
                        Modifier
                            .padding(end = dimensionResource(R.dimen.padding_m))
                            .fillMaxWidth(),
                    label = { Text(text = stringResource(id = R.string.recipe_ingredient) + " ${index + 1}") },
                    trailingIcon = {
                        IconButton(onClick = { onIngredientDeleted.invoke(index) }) {
                            Icon(
                                imageVector = Icons.Default.Delete,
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
    DefaultButton(
        onClick = onAddIngredient,
        modifier = Modifier.padding(all = dimensionResource(R.dimen.padding_m)),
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

    Text(
        text = stringResource(id = R.string.recipe_tools),
        modifier = Modifier.padding(start = dimensionResource(R.dimen.padding_m)),
        style = MaterialTheme.typography.headlineSmall,
    )
    ReorderableColumn(
        list = recipe.tools,
        onSettle = { fromIndex, toIndex ->
            onSwapTool.invoke(fromIndex, toIndex)
        },
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_m)),
    ) { index, tool, isDragging ->
        key(tool.id) {
            Row(
                modifier =
                    if (isDragging) {
                        Modifier.background(color = Color.Yellow.copy(alpha = 0.5f))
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
                    )
                }
                DefaultOutlinedTextField(
                    value = tool.value,
                    onValueChange = { onToolChanged.invoke(index, it) },
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(end = dimensionResource(R.dimen.padding_m)),
                    label = { Text(text = stringResource(id = R.string.recipe_tool) + " ${index + 1}") },
                    trailingIcon = {
                        IconButton(onClick = { onToolDeleted.invoke(index) }) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = null,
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
    DefaultButton(
        onClick = onAddTool,
        modifier = Modifier.padding(all = dimensionResource(R.dimen.padding_m)),
    ) {
        Icon(
            imageVector = Icons.Default.Add,
            contentDescription = null,
        )
        Text(text = stringResource(R.string.recipe_tool_add))
    }
}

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
