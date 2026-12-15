package de.lukasneugebauer.nextcloudcookbook.recipe.presentation.components

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.Whatshot
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dokar.chiptextfield.Chip
import com.dokar.chiptextfield.m3.OutlinedChipTextField
import com.dokar.chiptextfield.rememberChipTextFieldState
import de.lukasneugebauer.nextcloudcookbook.R
import de.lukasneugebauer.nextcloudcookbook.category.domain.model.Category
import de.lukasneugebauer.nextcloudcookbook.core.presentation.components.DefaultOutlinedTextField
import de.lukasneugebauer.nextcloudcookbook.core.presentation.components.Gap
import de.lukasneugebauer.nextcloudcookbook.core.presentation.ui.theme.NextcloudCookbookTheme
import de.lukasneugebauer.nextcloudcookbook.recipe.domain.model.DurationComponents
import de.lukasneugebauer.nextcloudcookbook.recipe.domain.model.Recipe

@Composable
internal fun PrepTime(
    prepTime: DurationComponents,
    modifier: Modifier,
    onPrepTimeChange: (time: DurationComponents) -> Unit,
) {
    TimeRow(
        time = prepTime,
        onTimeChange = onPrepTimeChange,
        label = R.string.recipe_prep_time,
        icon = Icons.Outlined.Timer,
        modifier = modifier,
    )
}

@Composable
internal fun CookTime(
    cookTime: DurationComponents,
    modifier: Modifier,
    onCookTimeChange: (time: DurationComponents) -> Unit,
) {
    TimeRow(
        time = cookTime,
        onTimeChange = onCookTimeChange,
        label = R.string.recipe_cook_time,
        icon = Icons.Outlined.Whatshot,
        modifier = modifier,
    )
}

@Composable
internal fun TotalTime(
    totalTime: DurationComponents,
    modifier: Modifier,
    onTotalTimeChange: (time: DurationComponents) -> Unit,
) {
    TimeRow(
        time = totalTime,
        onTimeChange = onTotalTimeChange,
        label = R.string.recipe_total_time,
        icon = Icons.Outlined.Schedule,
        modifier = modifier,
    )
}

/** From this text size on, a time's name goes above its boxes. */
private const val LARGE_TEXT_FONT_SCALE = 1.5f

/** One time on a single line: icon and name on the left, a box for hours and one for minutes. */
@Composable
internal fun TimeRow(
    time: DurationComponents,
    onTimeChange: (time: DurationComponents) -> Unit,
    @StringRes label: Int,
    icon: ImageVector,
    modifier: Modifier,
) {
    val focusManager = LocalFocusManager.current
    val labelText = stringResource(id = label)
    val hoursDescription = "$labelText, ${stringResource(id = R.string.common_hours)}"
    val minutesDescription = "$labelText, ${stringResource(id = R.string.common_minutes)}"
    val keyboardOptions =
        KeyboardOptions.Default.copy(
            keyboardType = KeyboardType.Number,
            imeAction = ImeAction.Next,
        )
    val keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Next) })
    val numberStyle = LocalTextStyle.current.copy(textAlign = TextAlign.End)

    val gap = dimensionResource(id = R.dimen.padding_s)
    val labelContent: @Composable RowScope.() -> Unit = {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
        )
        Text(
            text = labelText,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyLarge,
        )
    }
    val fields: @Composable (hoursModifier: Modifier, minutesModifier: Modifier) -> Unit = { hoursModifier, minutesModifier ->
        OutlinedTextField(
            value = time.hours,
            onValueChange = { onTimeChange(DurationComponents(it, time.minutes)) },
            modifier = hoursModifier.semantics { contentDescription = hoursDescription },
            textStyle = numberStyle,
            suffix = { Text(text = stringResource(id = R.string.recipe_form_hours_short)) },
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            singleLine = true,
        )
        OutlinedTextField(
            value = time.minutes,
            onValueChange = { onTimeChange(DurationComponents(time.hours, it)) },
            modifier = minutesModifier.semantics { contentDescription = minutesDescription },
            textStyle = numberStyle,
            suffix = { Text(text = stringResource(id = R.string.recipe_form_minutes_short)) },
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            singleLine = true,
        )
    }

    if (LocalDensity.current.fontScale >= LARGE_TEXT_FONT_SCALE) {
        // Very large text: the name goes on its own line and the two boxes share the line below.
        Column(
            modifier = modifier,
            verticalArrangement = Arrangement.spacedBy(gap),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(gap),
                verticalAlignment = Alignment.CenterVertically,
                content = labelContent,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(gap),
            ) {
                fields(Modifier.weight(1f), Modifier.weight(1f))
            }
        }
    } else {
        Row(
            modifier = modifier,
            horizontalArrangement = Arrangement.spacedBy(gap),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            labelContent()
            fields(Modifier.width(88.dp), Modifier.width(104.dp))
        }
    }
}

@Composable
internal fun Category(
    recipe: Recipe,
    categories: List<Category>,
    onCategoryChange: (category: String) -> Unit,
) {
    val focusManager = LocalFocusManager.current

    DefaultOutlinedTextField(
        value = recipe.category,
        onValueChange = onCategoryChange,
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(horizontal = dimensionResource(id = R.dimen.padding_m)),
        label = { Text(text = stringResource(id = R.string.recipe_category)) },
        trailingIcon = {
            if (recipe.category.isBlank()) return@DefaultOutlinedTextField

            IconButton(onClick = { onCategoryChange.invoke("") }) {
                Icon(
                    imageVector = Icons.Default.Clear,
                    contentDescription = stringResource(R.string.common_clear_input),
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

    if (categories.isEmpty()) {
        Gap(size = dimensionResource(id = R.dimen.padding_m))
    } else {
        LazyRow(
            modifier = Modifier.padding(bottom = dimensionResource(id = R.dimen.padding_m)),
            contentPadding = PaddingValues(horizontal = dimensionResource(id = R.dimen.padding_m)),
            horizontalArrangement = Arrangement.spacedBy(space = dimensionResource(id = R.dimen.padding_s)),
        ) {
            categories.forEach {
                item {
                    val selected = it.name == recipe.category
                    FilterChip(
                        selected = selected,
                        onClick = { onCategoryChange.invoke(it.name) },
                        label = {
                            Text(text = it.name)
                        },
                        leadingIcon =
                            if (selected) {
                                {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        modifier = Modifier.size(FilterChipDefaults.IconSize),
                                    )
                                }
                            } else {
                                null
                            },
                    )
                }
            }
        }
    }
}

@Composable
internal fun Keywords(
    recipe: Recipe,
    keywords: Set<String>,
    onKeywordsChange: (keywords: Set<String>) -> Unit,
) {
    val state =
        rememberChipTextFieldState(
            chips = recipe.keywords.map { Chip(text = it) },
        )

    LaunchedEffect(state.chips) {
        onKeywordsChange(state.chips.map { it.text }.toSet())
    }

    OutlinedChipTextField(
        state = state,
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(horizontal = dimensionResource(id = R.dimen.padding_m)),
        onSubmit = ::Chip,
        label = { Text(text = stringResource(R.string.recipe_keywords)) },
        trailingIcon = {
            if (state.chips.isEmpty()) return@OutlinedChipTextField

            IconButton(onClick = { state.chips = emptyList() }) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = stringResource(R.string.common_clear_input),
                )
            }
        },
    )

    if (keywords.isEmpty()) {
        Gap(size = dimensionResource(id = R.dimen.padding_m))
    } else {
        LazyRow(
            modifier = Modifier.padding(bottom = dimensionResource(id = R.dimen.padding_m)),
            contentPadding = PaddingValues(horizontal = dimensionResource(id = R.dimen.padding_m)),
            horizontalArrangement = Arrangement.spacedBy(space = dimensionResource(id = R.dimen.padding_s)),
        ) {
            keywords
                .filter { keyword -> !state.chips.any { it.text == keyword } }
                .forEach {
                    item {
                        SuggestionChip(
                            onClick = { state.addChip(Chip(text = it)) },
                            label = {
                                Text(text = it)
                            },
                        )
                    }
                }
        }
    }
}

@Composable
internal fun Yield(
    recipe: Recipe,
    modifier: Modifier,
    onYieldChanged: (yield: String) -> Unit,
) {
    val focusManager = LocalFocusManager.current

    DefaultOutlinedTextField(
        value = recipe.yield.toString(),
        onValueChange = onYieldChanged,
        modifier = modifier.fillMaxWidth(1f / 3f),
        label = { Text(text = stringResource(R.string.recipe_yield)) },
        keyboardOptions =
            KeyboardOptions.Default.copy(
                keyboardType = KeyboardType.Number,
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
private fun CategoryPreview() {
    NextcloudCookbookTheme {
        Column {
            Category(
                recipe = MockedRecipe,
                categories = MockedCategories,
                onCategoryChange = {},
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun KeywordsPreview() {
    NextcloudCookbookTheme {
        Column {
            Keywords(
                recipe = MockedRecipe,
                keywords = setOf("Lorem Ipsum", "Lorem", "Ipsum"),
                onKeywordsChange = {},
            )
        }
    }
}

@Preview(widthDp = 375, showBackground = true)
@Composable
private fun YieldPreview() {
    NextcloudCookbookTheme {
        Yield(
            recipe = MockedRecipe,
            modifier = Modifier,
            onYieldChanged = {},
        )
    }
}
