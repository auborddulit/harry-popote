package de.lukasneugebauer.nextcloudcookbook.recipe.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import de.lukasneugebauer.nextcloudcookbook.R
import de.lukasneugebauer.nextcloudcookbook.core.presentation.components.DefaultButton
import de.lukasneugebauer.nextcloudcookbook.core.presentation.components.DefaultOutlinedTextField
import de.lukasneugebauer.nextcloudcookbook.recipe.domain.model.Recipe
import sh.calvin.reorderable.ReorderableColumn

@Composable
internal fun Instructions(
    recipe: Recipe,
    onInstructionChanged: (index: Int, instruction: String) -> Unit,
    onInstructionDeleted: (index: Int) -> Unit,
    onAddInstruction: () -> Unit,
    onSwapInstruction: (fromIndex: Int, toIndex: Int) -> Unit,
) {
    Text(
        text = stringResource(id = R.string.recipe_instructions),
        modifier = Modifier.padding(start = dimensionResource(R.dimen.padding_m)),
        style = MaterialTheme.typography.headlineSmall,
    )
    ReorderableColumn(
        list = recipe.instructions,
        onSettle = { fromIndex, toIndex ->
            onSwapInstruction.invoke(fromIndex, toIndex)
        },
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_m)),
    ) { index, instruction, isDragging ->
        key(instruction.id) {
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
                    value = instruction.value,
                    onValueChange = { onInstructionChanged.invoke(index, it) },
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(end = dimensionResource(R.dimen.padding_m)),
                    label = { Text(text = stringResource(id = R.string.recipe_instruction) + " ${index + 1}") },
                    trailingIcon = {
                        IconButton(onClick = { onInstructionDeleted.invoke(index) }) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = stringResource(R.string.recipe_instruction_delete),
                            )
                        }
                    },
                )
            }
        }
    }
    DefaultButton(
        onClick = onAddInstruction,
        modifier = Modifier.padding(all = dimensionResource(R.dimen.padding_m)),
    ) {
        Icon(
            imageVector = Icons.Default.Add,
            contentDescription = stringResource(R.string.recipe_instruction_add),
        )
        Text(text = stringResource(R.string.recipe_instruction_add))
    }
}
