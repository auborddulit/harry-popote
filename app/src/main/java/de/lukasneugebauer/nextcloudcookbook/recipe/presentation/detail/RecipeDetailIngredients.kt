package de.lukasneugebauer.nextcloudcookbook.recipe.presentation.detail

import android.content.ClipData
import android.os.Build
import android.view.View
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Report
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.colintheshots.twain.MarkdownText
import de.lukasneugebauer.nextcloudcookbook.R
import de.lukasneugebauer.nextcloudcookbook.core.presentation.components.pluralResource
import de.lukasneugebauer.nextcloudcookbook.core.presentation.ui.theme.NextcloudCookbookTheme
import de.lukasneugebauer.nextcloudcookbook.core.util.getActivity
import de.lukasneugebauer.nextcloudcookbook.recipe.domain.model.CalculatedIngredient
import kotlinx.coroutines.launch

/**
 * Registers a long-click listener on the interop [View] that [viewId] identifies.
 *
 * [onLongClick] is held in [rememberUpdatedState], so the newest lambda is invoked rather than the
 * one captured when the listener was registered — twain's `MarkdownText` builds its `TextView` in
 * the `AndroidView` factory, so the listener outlives every recomposition of the slot.
 */
@Composable
internal fun BindLongClick(
    viewId: Int,
    onLongClick: () -> Unit,
) {
    val context = LocalContext.current
    val currentOnLongClick by rememberUpdatedState(onLongClick)
    DisposableEffect(viewId) {
        val view = context.getActivity()?.findViewById<View>(viewId)
        view?.setOnLongClickListener {
            currentOnLongClick()
            true
        }
        onDispose { view?.setOnLongClickListener(null) }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun Ingredients(
    ingredients: List<CalculatedIngredient>,
    onDecreaseYield: () -> Unit,
    onIncreaseYield: () -> Unit,
    onResetYield: () -> Unit,
    currentYield: Int,
    showResetButton: Boolean,
    isShowIngredientSyntaxIndicator: Boolean,
    getIngredientAt: (index: Int) -> String,
    onAddToShoppingListClick: (() -> Unit)? = null,
) {
    val clipboard = LocalClipboard.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(id = R.string.recipe_ingredients),
            modifier =
                Modifier
                    .padding(horizontal = dimensionResource(id = R.dimen.padding_m))
                    .weight(1f)
                    .semantics { heading() },
            style = MaterialTheme.typography.titleLarge,
        )
        IconButton(onClick = {
            scope.launch {
                clipboard.setClipEntry(
                    ClipEntry(
                        ClipData.newPlainText(
                            "ingredients",
                            buildAnnotatedString {
                                ingredients.joinTo(this, separator = "\n- ", prefix = "- ") { it.ingredient }
                            }.text,
                        ),
                    ),
                )
                if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.S_V2) {
                    Toast
                        .makeText(
                            context,
                            context.resources.getQuantityString(
                                R.plurals.recipe_ingredients_copied,
                                ingredients.size,
                            ),
                            Toast.LENGTH_SHORT,
                        ).show()
                }
            }
        }, modifier = Modifier.padding(end = 8.dp)) {
            Icon(
                imageVector = Icons.Outlined.ContentCopy,
                contentDescription = stringResource(R.string.recipe_ingredients_copy),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
    FlowRow(
        modifier =
            Modifier
                .padding(horizontal = dimensionResource(id = R.dimen.padding_m))
                .padding(bottom = dimensionResource(id = R.dimen.padding_s)),
        horizontalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_s)),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_s)),
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.background,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onDecreaseYield,
                    enabled = currentYield > 1,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Remove,
                        contentDescription = stringResource(id = R.string.recipe_servings_decrease),
                    )
                }
                Text(
                    text = pluralResource(resId = R.plurals.recipe_servings, currentYield, currentYield),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = dimensionResource(id = R.dimen.padding_xs)),
                    style = MaterialTheme.typography.labelLarge,
                )
                IconButton(onClick = onIncreaseYield) {
                    Icon(
                        imageVector = Icons.Outlined.Add,
                        contentDescription = stringResource(id = R.string.recipe_servings_increase),
                    )
                }
            }
        }
        if (showResetButton) {
            OutlinedIconButton(
                onClick = onResetYield,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Refresh,
                    contentDescription = stringResource(id = R.string.recipe_servings_reset),
                )
            }
        }
    }
    onAddToShoppingListClick?.let { onClick ->
        FilledTonalButton(
            onClick = onClick,
            shape = RoundedCornerShape(12.dp),
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = dimensionResource(id = R.dimen.padding_m))
                    .padding(bottom = dimensionResource(id = R.dimen.padding_s))
                    .heightIn(min = 48.dp),
        ) {
            Icon(imageVector = Icons.Outlined.ShoppingCart, contentDescription = null)
            Text(
                text = stringResource(id = R.string.shopping_add),
                modifier = Modifier.padding(start = 12.dp),
            )
        }
    }
    ingredients.forEachIndexed { index, (ingredient, hasCorrectSyntax) ->
        var checked by rememberSaveable { mutableStateOf(false) }

        Row {
            if (!ingredient.startsWith("##")) {
                // Gives the box the ingredient's text, so the phone's reading voice says what is being ticked.
                val spokenIngredient = remember(ingredient) { ingredient.replace(Regex("[*_~`#\\[\\]]"), "").trim() }
                Checkbox(
                    checked = checked,
                    onCheckedChange = { checked = !checked },
                    modifier = Modifier.semantics { contentDescription = spokenIngredient },
                )
            }
            val textViewId = remember { View.generateViewId() }
            with(LocalDensity.current) {
                var modifier =
                    Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()

                if (ingredient.startsWith("##")) {
                    modifier = modifier.then(Modifier.padding(start = dimensionResource(id = R.dimen.padding_m)))
                }
                if (hasCorrectSyntax) {
                    modifier = modifier.then(Modifier.padding(end = dimensionResource(id = R.dimen.padding_m)))
                }

                MarkdownText(
                    markdown =
                        if (checked) {
                            "~~$ingredient~~"
                        } else {
                            ingredient
                        },
                    modifier = modifier,
                    fontSize = LocalTextStyle.current.fontSize * this.fontScale,
                    style = LocalTextStyle.current.copy(color = LocalContentColor.current),
                    viewId = textViewId,
                )
            }
            if (isShowIngredientSyntaxIndicator && !hasCorrectSyntax) {
                Box(modifier = Modifier.minimumInteractiveComponentSize()) {
                    Icon(imageVector = Icons.Default.Report, contentDescription = stringResource(R.string.recipe_ingredient_syntax_error))
                }
            }
            BindLongClick(viewId = textViewId) {
                val ingredientToCopy = getIngredientAt(index)
                if (ingredientToCopy.isNotBlank()) {
                    scope.launch {
                        clipboard.setClipEntry(
                            ClipEntry(
                                ClipData.newPlainText(
                                    "ingredient",
                                    ingredientToCopy,
                                ),
                            ),
                        )

                        if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.S_V2) {
                            Toast
                                .makeText(
                                    context,
                                    context.resources.getQuantityString(
                                        R.plurals.recipe_ingredients_copied,
                                        1,
                                    ),
                                    Toast.LENGTH_SHORT,
                                ).show()
                        }
                    }
                }
            }
        }
        if (index != ingredients.lastIndex) {
            HorizontalDivider(
                modifier = Modifier.padding(start = 48.dp, end = dimensionResource(id = R.dimen.padding_m)),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
            )
        }
    }
    Spacer(modifier = Modifier.size(dimensionResource(id = R.dimen.padding_l)))
}

@Preview(showBackground = true)
@Composable
private fun IngredientsPreview() {
    val loremIpsum = "Lorem ipsum dolor sit amet, consetetur sadipscing elitr, sed"
    val loremIpsumList = loremIpsum.split(" ")
    val ingredients =
        MutableList(3) {
            val stringArray = loremIpsumList.take((it + 1) * (it + 1))
            CalculatedIngredient(ingredient = stringArray.joinToString(" "), hasCorrectSyntax = it != 1)
        }
    ingredients.add(0, CalculatedIngredient("## A headline", true))
    NextcloudCookbookTheme {
        Column {
            Ingredients(
                ingredients = ingredients,
                onDecreaseYield = {},
                onIncreaseYield = {},
                onResetYield = {},
                currentYield = 2,
                showResetButton = false,
                isShowIngredientSyntaxIndicator = true,
                getIngredientAt = { "" },
            )
        }
    }
}
