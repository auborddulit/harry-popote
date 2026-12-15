package de.lukasneugebauer.nextcloudcookbook.recipe.presentation.components

import androidx.annotation.StringRes
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import de.lukasneugebauer.nextcloudcookbook.R
import de.lukasneugebauer.nextcloudcookbook.core.presentation.components.DefaultOutlinedTextField
import de.lukasneugebauer.nextcloudcookbook.core.presentation.ui.theme.NextcloudCookbookTheme
import de.lukasneugebauer.nextcloudcookbook.recipe.domain.model.Recipe

@Composable
internal fun Nutritions(
    recipe: Recipe,
    modifier: Modifier,
    onCaloriesChanged: (calories: String) -> Unit,
    onCarbohydrateContentChanged: (carbohydrateContent: String) -> Unit,
    onCholesterolContentChanged: (cholesterolContent: String) -> Unit,
    onFatContentChanged: (fatContent: String) -> Unit,
    onFiberContentChanged: (fiberContent: String) -> Unit,
    onProteinContentChanged: (proteinContent: String) -> Unit,
    onSaturatedFatContentChanged: (saturatedFatContent: String) -> Unit,
    onServingSizeChanged: (servingSize: String) -> Unit,
    onSodiumContentChanged: (sodiumContent: String) -> Unit,
    onSugarContentChanged: (sugarContent: String) -> Unit,
    onTransFatContentChanged: (transFatContent: String) -> Unit,
    onUnsaturatedFatContentChanged: (unsaturatedFatContent: String) -> Unit,
) {
    // Rarely filled in, so folded by default; opened at once when the recipe already has values.
    val hasValues =
        recipe.nutrition?.let { nutrition ->
            listOf(
                nutrition.calories,
                nutrition.carbohydrateContent,
                nutrition.cholesterolContent,
                nutrition.fatContent,
                nutrition.fiberContent,
                nutrition.proteinContent,
                nutrition.saturatedFatContent,
                nutrition.servingSize,
                nutrition.sodiumContent,
                nutrition.sugarContent,
                nutrition.transFatContent,
                nutrition.unsaturatedFatContent,
            ).any { !it.isNullOrBlank() }
        } == true
    var expanded by rememberSaveable { mutableStateOf(hasValues) }

    Column(modifier = modifier.animateContentSize()) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .clickable(role = Role.Button) { expanded = !expanded }
                    .padding(vertical = dimensionResource(id = R.dimen.padding_m)),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(id = R.string.recipe_nutrition),
                    modifier = Modifier.semantics { heading() },
                    style = MaterialTheme.typography.titleLarge,
                )
                Text(
                    text =
                        stringResource(
                            id =
                                if (expanded) {
                                    R.string.recipe_form_optional
                                } else {
                                    R.string.recipe_form_optional_open
                                },
                        ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            Icon(
                imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (!expanded) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        } else {
            NutritionItem(
                value = recipe.nutrition?.calories,
                modifier = Modifier.padding(bottom = dimensionResource(id = R.dimen.padding_m)),
                label = R.string.recipe_nutrition_calories,
                onChange = onCaloriesChanged,
            )
            NutritionItem(
                value = recipe.nutrition?.carbohydrateContent,
                modifier = Modifier.padding(bottom = dimensionResource(id = R.dimen.padding_m)),
                label = R.string.recipe_nutrition_carbohydrate,
                onChange = onCarbohydrateContentChanged,
            )
            NutritionItem(
                value = recipe.nutrition?.cholesterolContent,
                modifier = Modifier.padding(bottom = dimensionResource(id = R.dimen.padding_m)),
                label = R.string.recipe_nutrition_cholesterol,
                onChange = onCholesterolContentChanged,
            )
            NutritionItem(
                value = recipe.nutrition?.fatContent,
                modifier = Modifier.padding(bottom = dimensionResource(id = R.dimen.padding_m)),
                label = R.string.recipe_nutrition_fat_total,
                onChange = onFatContentChanged,
            )
            NutritionItem(
                value = recipe.nutrition?.fiberContent,
                modifier = Modifier.padding(bottom = dimensionResource(id = R.dimen.padding_m)),
                label = R.string.recipe_nutrition_fiber,
                onChange = onFiberContentChanged,
            )
            NutritionItem(
                value = recipe.nutrition?.proteinContent,
                modifier = Modifier.padding(bottom = dimensionResource(id = R.dimen.padding_m)),
                label = R.string.recipe_nutrition_protein,
                onChange = onProteinContentChanged,
            )
            NutritionItem(
                value = recipe.nutrition?.saturatedFatContent,
                modifier = Modifier.padding(bottom = dimensionResource(id = R.dimen.padding_m)),
                label = R.string.recipe_nutrition_saturated_fat,
                onChange = onSaturatedFatContentChanged,
            )
            NutritionItem(
                value = recipe.nutrition?.servingSize,
                modifier = Modifier.padding(bottom = dimensionResource(id = R.dimen.padding_m)),
                label = R.string.recipe_nutrition_serving_size,
                onChange = onServingSizeChanged,
            )
            NutritionItem(
                value = recipe.nutrition?.sodiumContent,
                modifier = Modifier.padding(bottom = dimensionResource(id = R.dimen.padding_m)),
                label = R.string.recipe_nutrition_sodium,
                onChange = onSodiumContentChanged,
            )
            NutritionItem(
                value = recipe.nutrition?.sugarContent,
                modifier = Modifier.padding(bottom = dimensionResource(id = R.dimen.padding_m)),
                label = R.string.recipe_nutrition_sugar,
                onChange = onSugarContentChanged,
            )
            NutritionItem(
                value = recipe.nutrition?.transFatContent,
                modifier = Modifier.padding(bottom = dimensionResource(id = R.dimen.padding_m)),
                label = R.string.recipe_nutrition_trans_fat,
                onChange = onTransFatContentChanged,
            )
            NutritionItem(
                value = recipe.nutrition?.unsaturatedFatContent,
                label = R.string.recipe_nutrition_unsaturated_fat,
                onChange = onUnsaturatedFatContentChanged,
            )
        }
    }
}

@Composable
internal fun NutritionItem(
    value: String?,
    modifier: Modifier = Modifier,
    @StringRes label: Int,
    onChange: (String) -> Unit,
) {
    val focusManager = LocalFocusManager.current

    DefaultOutlinedTextField(
        value = value ?: "",
        onValueChange = onChange,
        modifier = modifier.fillMaxWidth(),
        label = { Text(text = stringResource(id = label)) },
        trailingIcon =
            if (value.isNullOrBlank()) {
                null
            } else {
                {
                    IconButton(onClick = { onChange.invoke("") }) {
                        Icon(
                            imageVector = Icons.Default.Clear,
                            contentDescription = stringResource(id = R.string.common_clear_input),
                        )
                    }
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

@Preview(showBackground = true)
@Composable
private fun NutritionsPreview() {
    NextcloudCookbookTheme {
        Nutritions(
            recipe = MockedRecipe,
            modifier = Modifier,
            onCaloriesChanged = {},
            onCarbohydrateContentChanged = {},
            onCholesterolContentChanged = {},
            onFatContentChanged = {},
            onFiberContentChanged = {},
            onProteinContentChanged = {},
            onSaturatedFatContentChanged = {},
            onServingSizeChanged = {},
            onSodiumContentChanged = {},
            onSugarContentChanged = {},
            onTransFatContentChanged = {},
            onUnsaturatedFatContentChanged = {},
        )
    }
}
