package de.lukasneugebauer.nextcloudcookbook.shopping.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import de.lukasneugebauer.nextcloudcookbook.R
import de.lukasneugebauer.nextcloudcookbook.core.presentation.components.pluralResource
import de.lukasneugebauer.nextcloudcookbook.shopping.data.TaskList
import de.lukasneugebauer.nextcloudcookbook.shopping.domain.ShoppingRecipe

/** The sheet opened by "Edit": servings of each recipe, and the way to take one out. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ShoppingRecipesSheet(
    recipes: List<ShoppingRecipe>,
    onYieldChange: (recipeId: String, chosenYield: Int) -> Unit,
    onRemoveRecipe: (recipeId: String) -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Column(
            modifier =
                Modifier
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(bottom = dimensionResource(id = R.dimen.padding_m)),
        ) {
            Text(
                text = stringResource(id = R.string.shopping_edit_title),
                modifier =
                    Modifier
                        .padding(horizontal = dimensionResource(id = R.dimen.padding_m))
                        .padding(bottom = 8.dp)
                        .semantics { heading() },
                style = MaterialTheme.typography.titleLarge,
            )
            recipes.forEachIndexed { index, recipe ->
                if (index > 0) {
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = dimensionResource(id = R.dimen.padding_m)),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    )
                }
                Column(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(start = dimensionResource(id = R.dimen.padding_m), end = 4.dp, top = 8.dp, bottom = 8.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = recipe.name,
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.bodyLarge,
                        )
                        IconButton(onClick = { onRemoveRecipe(recipe.id) }) {
                            Icon(
                                imageVector = Icons.Outlined.Delete,
                                contentDescription = stringResource(id = R.string.shopping_remove_recipe, recipe.name),
                            )
                        }
                    }
                    ServingsStepper(
                        servings = recipe.chosenYield,
                        onChange = { onYieldChange(recipe.id, it) },
                    )
                }
            }
        }
    }
}

@Composable
private fun ServingsStepper(
    servings: Int,
    onChange: (Int) -> Unit,
) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { onChange(servings - 1) }, enabled = servings > 1) {
                Icon(
                    imageVector = Icons.Outlined.Remove,
                    contentDescription = stringResource(id = R.string.recipe_servings_decrease),
                )
            }
            Text(
                text = pluralResource(resId = R.plurals.recipe_servings, servings, servings),
                modifier = Modifier.padding(horizontal = 4.dp),
                style = MaterialTheme.typography.labelLarge,
            )
            IconButton(onClick = { onChange(servings + 1) }) {
                Icon(
                    imageVector = Icons.Outlined.Add,
                    contentDescription = stringResource(id = R.string.recipe_servings_increase),
                )
            }
        }
    }
}

/** The window "In which list of tasks?", while looking for the lists, choosing one and sending. */
@Composable
internal fun SendDialog(
    state: SendDialogState,
    toBuyCount: Int,
    inBasketCount: Int,
    newListName: String,
    onRetry: () -> Unit,
    onDismiss: () -> Unit,
    onSend: (list: TaskList?, withoutBasket: Boolean) -> Unit,
) {
    when (state) {
        SendDialogState.Hidden -> Unit
        SendDialogState.Loading -> WaitDialog(text = stringResource(id = R.string.shopping_send_loading), onDismiss = onDismiss)
        SendDialogState.Sending -> WaitDialog(text = stringResource(id = R.string.shopping_send_sending), onDismiss = {})
        SendDialogState.Failed ->
            AlertDialog(
                onDismissRequest = onDismiss,
                title = { Text(text = stringResource(id = R.string.shopping_send)) },
                text = { Text(text = stringResource(id = R.string.shopping_send_unreachable)) },
                confirmButton = {
                    TextButton(onClick = onRetry) { Text(text = stringResource(id = R.string.shopping_retry)) }
                },
                dismissButton = {
                    TextButton(onClick = onDismiss) { Text(text = stringResource(id = R.string.common_cancel)) }
                },
            )
        is SendDialogState.Choosing ->
            ChooseListDialog(
                lists = state.lists,
                toBuyCount = toBuyCount,
                inBasketCount = inBasketCount,
                newListName = newListName,
                onDismiss = onDismiss,
                onSend = onSend,
            )
    }
}

@Composable
private fun ChooseListDialog(
    lists: List<TaskList>,
    toBuyCount: Int,
    inBasketCount: Int,
    newListName: String,
    onDismiss: () -> Unit,
    onSend: (list: TaskList?, withoutBasket: Boolean) -> Unit,
) {
    // A list that already has the name is used again, rather than making a second one.
    val existing = lists.indexOfFirst { it.name.trim().equals(newListName.trim(), ignoreCase = true) }
    val showNewList = existing < 0
    var selected by rememberSaveable { mutableIntStateOf(if (showNewList) NEW_LIST else existing) }
    var withoutBasket by rememberSaveable { mutableStateOf(true) }
    val count = if (withoutBasket) toBuyCount else toBuyCount + inBasketCount

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = stringResource(id = R.string.shopping_send)) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Text(
                    text = stringResource(id = R.string.shopping_send_title),
                    modifier = Modifier.padding(bottom = 8.dp),
                    style = MaterialTheme.typography.bodyMedium,
                )
                Column(modifier = Modifier.selectableGroup()) {
                    if (showNewList) {
                        ListChoice(
                            text = stringResource(id = R.string.shopping_send_new_list, newListName),
                            selected = selected == NEW_LIST,
                            onClick = { selected = NEW_LIST },
                        )
                    }
                    lists.forEachIndexed { index, list ->
                        ListChoice(text = list.name, selected = selected == index, onClick = { selected = index })
                    }
                }
                if (inBasketCount > 0) {
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    Row(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .toggleable(value = withoutBasket, role = Role.Checkbox, onValueChange = { withoutBasket = it }),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Checkbox(checked = withoutBasket, onCheckedChange = null)
                        Text(
                            text = stringResource(id = R.string.shopping_send_without_basket),
                            modifier = Modifier.padding(start = 12.dp),
                            style = MaterialTheme.typography.bodyLarge,
                        )
                    }
                }
                Text(
                    text = pluralResource(resId = R.plurals.shopping_send_count, count, count),
                    modifier = Modifier.padding(top = 8.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onSend(lists.getOrNull(selected), withoutBasket) },
                enabled = count > 0,
            ) {
                Text(text = stringResource(id = R.string.shopping_send_button))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(text = stringResource(id = R.string.common_cancel)) }
        },
    )
}

@Composable
private fun ListChoice(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .selectable(selected = selected, role = Role.RadioButton, onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = selected, onClick = null)
        Text(
            text = text,
            modifier = Modifier.padding(start = 12.dp),
            style = MaterialTheme.typography.bodyLarge,
        )
    }
}

@Composable
private fun WaitDialog(
    text: String,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = stringResource(id = R.string.shopping_send)) },
        text = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 3.dp)
                Text(text = text, style = MaterialTheme.typography.bodyMedium)
            }
        },
        confirmButton = {},
    )
}

private const val NEW_LIST = -1
