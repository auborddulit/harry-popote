package de.lukasneugebauer.nextcloudcookbook.recipe.presentation.keywords

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.generated.destinations.RecipeDetailScreenDestination
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import de.lukasneugebauer.nextcloudcookbook.R
import de.lukasneugebauer.nextcloudcookbook.core.domain.state.LocalAppState
import de.lukasneugebauer.nextcloudcookbook.core.presentation.MainGraph
import de.lukasneugebauer.nextcloudcookbook.core.presentation.components.Loader
import de.lukasneugebauer.nextcloudcookbook.core.presentation.components.RecipeRow
import de.lukasneugebauer.nextcloudcookbook.core.presentation.components.pluralResource
import de.lukasneugebauer.nextcloudcookbook.core.presentation.error.AbstractErrorScreen
import de.lukasneugebauer.nextcloudcookbook.core.presentation.ui.theme.NextcloudCookbookTheme
import de.lukasneugebauer.nextcloudcookbook.recipe.domain.model.RecipePreview
import kotlinx.coroutines.launch

@Destination<MainGraph>
@Composable
fun AnimatedVisibilityScope.KeywordsScreen(
    navigator: DestinationsNavigator,
    viewModel: KeywordsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    val filter by viewModel.filter.collectAsState()
    KeywordsScreen(
        uiState = uiState,
        filter = filter,
        onFilterChange = viewModel::updateFilter,
        onKeywordClick = viewModel::toggleKeyword,
        onClearClick = viewModel::clearSelection,
        onRecipeClick = { recipeId -> navigator.navigate(RecipeDetailScreenDestination(recipeId = recipeId)) },
    )
}

@Composable
fun KeywordsScreen(
    uiState: KeywordsScreenState,
    filter: String,
    onFilterChange: (String) -> Unit,
    onKeywordClick: (keyword: String) -> Unit,
    onClearClick: () -> Unit,
    onRecipeClick: (recipeId: String) -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(id = R.string.common_keywords)) },
                colors =
                    TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                        scrolledContainerColor = MaterialTheme.colorScheme.background,
                    ),
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        val modifier = Modifier.padding(innerPadding)
        when (uiState) {
            KeywordsScreenState.Initial -> Loader(modifier = modifier)
            is KeywordsScreenState.Error -> AbstractErrorScreen(uiText = uiState.uiText, modifier = modifier)
            is KeywordsScreenState.Loaded ->
                KeywordsLayout(
                    state = uiState,
                    filter = filter,
                    onFilterChange = onFilterChange,
                    onKeywordClick = onKeywordClick,
                    onClearClick = onClearClick,
                    onRecipeClick = onRecipeClick,
                    modifier = modifier,
                )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun KeywordsLayout(
    state: KeywordsScreenState.Loaded,
    filter: String,
    onFilterChange: (String) -> Unit,
    onKeywordClick: (keyword: String) -> Unit,
    onClearClick: () -> Unit,
    onRecipeClick: (recipeId: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val lazyListState = rememberLazyListState()
    val appState = LocalAppState.current
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(appState.scrollToTopEvent) {
        if (appState.scrollToTopEvent > 0L) {
            coroutineScope.launch {
                lazyListState.animateScrollToItem(0)
            }
        }
    }

    LazyColumn(
        state = lazyListState,
        modifier = modifier.fillMaxWidth(),
        contentPadding =
            PaddingValues(
                start = dimensionResource(id = R.dimen.padding_m),
                end = dimensionResource(id = R.dimen.padding_m),
                top = dimensionResource(id = R.dimen.padding_s),
                bottom = dimensionResource(id = R.dimen.padding_l),
            ),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (!state.hasKeywords) {
            item(key = "none", contentType = "message") {
                Message(text = stringResource(id = R.string.keywords_none))
            }
            return@LazyColumn
        }

        item(key = "filter", contentType = "filter") {
            KeywordsFilterField(filter = filter, onFilterChange = onFilterChange)
        }

        item(key = "chips", contentType = "chips") {
            if (state.keywords.isEmpty()) {
                Message(text = stringResource(id = R.string.keywords_filter_no_match, filter.trim()))
            } else {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    state.keywords.forEach { keywordCount ->
                        KeywordChip(
                            keywordCount = keywordCount,
                            selected = state.selected.contains(keywordCount.keyword),
                            onClick = { onKeywordClick(keywordCount.keyword) },
                        )
                    }
                }
            }
        }

        item(key = "summary", contentType = "summary") {
            if (state.selected.isEmpty()) {
                Message(text = stringResource(id = R.string.keywords_hint))
            } else {
                SelectionSummary(
                    recipeCount = state.recipes.size,
                    selected = state.selected,
                    onClearClick = onClearClick,
                )
            }
        }

        items(items = state.recipes, key = { it.id }, contentType = { "recipe" }) { recipe ->
            val line = recipeLine(recipe)
            RecipeRow(
                name = recipe.name,
                imageUrl = recipe.imageUrl,
                onClick = { onRecipeClick(recipe.id) },
                supportingContent =
                    if (line.isNotEmpty()) {
                        {
                            Text(
                                text = line,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    } else {
                        null
                    },
            )
        }
    }
}

@Composable
private fun KeywordsFilterField(
    filter: String,
    onFilterChange: (String) -> Unit,
) {
    TextField(
        value = filter,
        onValueChange = onFilterChange,
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
        placeholder = { Text(text = stringResource(id = R.string.keywords_filter_hint)) },
        leadingIcon = { Icon(imageVector = Icons.Outlined.Search, contentDescription = null) },
        trailingIcon =
            if (filter.isNotEmpty()) {
                {
                    IconButton(onClick = { onFilterChange("") }) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = stringResource(id = R.string.keywords_filter_clear),
                        )
                    }
                }
            } else {
                null
            },
        singleLine = true,
        shape = CircleShape,
        colors =
            TextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
            ),
    )
}

@Composable
private fun KeywordChip(
    keywordCount: KeywordCount,
    selected: Boolean,
    onClick: () -> Unit,
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = keywordCount.keyword)
                Text(
                    text = keywordCount.recipeCount.toString(),
                    modifier = Modifier.padding(start = 8.dp),
                    color =
                        if (selected) {
                            MaterialTheme.colorScheme.onSecondaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                )
            }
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

/** "5 recipes · Quick + Vegetarian" and the button that unselects everything. */
@Composable
private fun SelectionSummary(
    recipeCount: Int,
    selected: List<String>,
    onClearClick: () -> Unit,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text =
                pluralResource(R.plurals.keywords_recipe_count, recipeCount, recipeCount) +
                    " · " + selected.joinToString(separator = " + "),
            modifier =
                Modifier
                    .weight(1f)
                    .padding(start = 4.dp)
                    .semantics { liveRegion = LiveRegionMode.Polite },
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        TextButton(onClick = onClearClick) {
            Text(text = stringResource(id = R.string.keywords_clear))
        }
    }
}

@Composable
private fun Message(text: String) {
    Text(
        text = text,
        modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

/** The category, then the keywords: "Main · Quick · Vegetarian". */
private fun recipeLine(recipe: RecipePreview): String =
    (listOf(recipe.category) + recipe.keywords)
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .joinToString(separator = " · ")

@PreviewLightDark
@Composable
private fun KeywordsScreenPreview() {
    val recipe =
        RecipePreview(
            id = "1",
            name = "Fondue de poireaux",
            keywords = setOf("Rapide", "Végétarien"),
            category = "Plat",
            imageUrl = "",
            createdAt = "",
            modifiedAt = "",
        )
    NextcloudCookbookTheme {
        KeywordsScreen(
            uiState =
                KeywordsScreenState.Loaded(
                    keywords =
                        listOf(
                            KeywordCount("Rapide", 5),
                            KeywordCount("Végétarien", 5),
                            KeywordCount("Four", 2),
                            KeywordCount("Été", 1),
                        ),
                    selected = listOf("Rapide", "Végétarien"),
                    recipes = List(3) { recipe.copy(id = "r$it") },
                    hasKeywords = true,
                ),
            filter = "",
            onFilterChange = {},
            onKeywordClick = {},
            onClearClick = {},
            onRecipeClick = {},
        )
    }
}
