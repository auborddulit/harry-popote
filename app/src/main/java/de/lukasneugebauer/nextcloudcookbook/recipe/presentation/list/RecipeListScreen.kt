package de.lukasneugebauer.nextcloudcookbook.recipe.presentation.list

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.generated.destinations.DownloadRecipeScreenDestination
import com.ramcosta.composedestinations.generated.destinations.RecipeCreateScreenDestination
import com.ramcosta.composedestinations.generated.destinations.RecipeDetailScreenDestination
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import com.ramcosta.composedestinations.result.NavResult
import com.ramcosta.composedestinations.result.ResultRecipient
import de.lukasneugebauer.nextcloudcookbook.R
import de.lukasneugebauer.nextcloudcookbook.core.domain.state.LocalAppState
import de.lukasneugebauer.nextcloudcookbook.core.presentation.MainGraph
import de.lukasneugebauer.nextcloudcookbook.core.presentation.components.Loader
import de.lukasneugebauer.nextcloudcookbook.core.presentation.components.RecipeRow
import de.lukasneugebauer.nextcloudcookbook.core.presentation.error.AbstractErrorScreen
import de.lukasneugebauer.nextcloudcookbook.core.presentation.error.NotFoundScreen
import de.lukasneugebauer.nextcloudcookbook.core.presentation.ui.theme.NextcloudCookbookTheme
import de.lukasneugebauer.nextcloudcookbook.recipe.domain.model.RecipePreview
import de.lukasneugebauer.nextcloudcookbook.recipe.domain.state.RecipeListScreenState
import de.lukasneugebauer.nextcloudcookbook.recipe.domain.state.SearchAppBarState
import kotlinx.coroutines.launch
import kotlin.random.Random.Default.nextBoolean
import kotlin.random.Random.Default.nextInt

@Destination<MainGraph>
@Composable
fun AnimatedVisibilityScope.RecipeListScreen(
    navigator: DestinationsNavigator,
    resultRecipient: ResultRecipient<RecipeCreateScreenDestination, String>,
    viewModel: RecipeListViewModel = hiltViewModel(),
) {
    RecipeListScreenWrapper(
        navigator = navigator,
        categoryName = null,
        resultRecipient = resultRecipient,
        viewModel = viewModel,
    )
}

@Composable
fun RecipeListScreenWrapper(
    navigator: DestinationsNavigator,
    categoryName: String?,
    resultRecipient: ResultRecipient<RecipeCreateScreenDestination, String>,
    viewModel: RecipeListViewModel,
) {
    val uiState by viewModel.state.collectAsState()
    val searchAppBarState by viewModel.searchAppBarState
    val searchQueryState by viewModel.searchQueryState.collectAsState()
    val selectedKeywordsState by viewModel.selectedKeywordsState.collectAsState()
    val orderState by viewModel.orderState.collectAsState()
    val lazyListState = rememberLazyListState()
    // The button shows its text at the top of the list and when scrolling back up.
    val isFabExpanded by remember {
        derivedStateOf { !lazyListState.canScrollBackward || lazyListState.lastScrolledBackward }
    }

    Scaffold(
        topBar = {
            when (searchAppBarState) {
                SearchAppBarState.OPEN -> {
                    RecipeListSearchAppBar(
                        query = searchQueryState,
                        onQueryChange = { viewModel.updateSearchQuery(it.text) },
                        onCloseClicked = { viewModel.toggleSearchAppBarVisibility() },
                    )
                }

                SearchAppBarState.CLOSED -> {
                    RecipeListTopAppBar(
                        categoryName =
                            if (categoryName == "*") {
                                stringResource(R.string.recipe_uncategorised)
                            } else {
                                categoryName
                            },
                        orderState = orderState,
                        onBackClick = { navigator.navigateUp() },
                        onImportClick = { navigator.navigate(DownloadRecipeScreenDestination(sharedText = null)) },
                        onReorder = { viewModel.updateOrder(it) },
                        onSearchClick = { viewModel.toggleSearchAppBarVisibility() },
                        onForceRefresh = { viewModel.refreshRecipes() },
                    )
                }
            }
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                text = { Text(text = stringResource(id = R.string.recipe_new)) },
                icon = {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                    )
                },
                onClick = {
                    navigator.navigate(RecipeCreateScreenDestination)
                },
                expanded = isFabExpanded,
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        val modifierWithInnerPadding = Modifier.padding(innerPadding)
        when (uiState) {
            is RecipeListScreenState.Initial -> {
                Loader(modifier = modifierWithInnerPadding)
            }

            is RecipeListScreenState.Loaded -> {
                val recipePreviews = (uiState as RecipeListScreenState.Loaded).recipePreviews
                val keywords = (uiState as RecipeListScreenState.Loaded).keywords
                RecipeListLayout(
                    recipePreviews = recipePreviews,
                    keywords = keywords,
                    isKeywordSelected = { keyword -> selectedKeywordsState.contains(keyword) },
                    lazyListState = lazyListState,
                    modifier = modifierWithInnerPadding,
                    onClick = { id ->
                        navigator.navigate(RecipeDetailScreenDestination(recipeId = id))
                    },
                    onKeywordClick = { keyword -> viewModel.toggleKeyword(keyword) },
                )
            }

            is RecipeListScreenState.Error -> {
                val message = (uiState as RecipeListScreenState.Error).uiText
                AbstractErrorScreen(uiText = message, modifier = modifierWithInnerPadding)
            }
        }
    }

    resultRecipient.onNavResult { result ->
        when (result) {
            is NavResult.Canceled -> Unit
            is NavResult.Value -> {
                val recipeId = result.value
                navigator.navigate(RecipeDetailScreenDestination(recipeId))
            }
        }
    }
}

@Composable
private fun RecipeListLayout(
    recipePreviews: List<RecipePreview>,
    keywords: Set<String>,
    isKeywordSelected: (keyword: String) -> Boolean,
    lazyListState: LazyListState,
    modifier: Modifier = Modifier,
    onClick: (String) -> Unit,
    onKeywordClick: (keyword: String) -> Unit,
) {
    if (recipePreviews.isEmpty()) {
        NotFoundScreen()
    } else {
        val appState = LocalAppState.current
        val coroutineScope = rememberCoroutineScope()

        LaunchedEffect(appState.scrollToTopEvent) {
            if (appState.scrollToTopEvent > 0L) {
                coroutineScope.launch {
                    lazyListState.animateScrollToItem(0)
                }
            }
        }

        Column(modifier = modifier) {
            if (keywords.isNotEmpty()) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = dimensionResource(id = R.dimen.padding_m)),
                    horizontalArrangement = Arrangement.spacedBy(space = dimensionResource(id = R.dimen.padding_s)),
                ) {
                    keywords.forEach {
                        item {
                            val selected = isKeywordSelected(it)
                            FilterChip(
                                selected = selected,
                                onClick = { onKeywordClick.invoke(it) },
                                label = {
                                    Text(text = it)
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
            LazyColumn(
                state = lazyListState,
                contentPadding =
                    PaddingValues(
                        start = dimensionResource(id = R.dimen.padding_m),
                        end = dimensionResource(id = R.dimen.padding_m),
                        top = dimensionResource(id = R.dimen.padding_s),
                        bottom = dimensionResource(id = R.dimen.fab_offset) + dimensionResource(id = R.dimen.padding_m),
                    ),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(recipePreviews) { recipePreview ->
                    val keywordsLine =
                        recipePreview.keywords
                            .map { it.trim() }
                            .filter { it.isNotEmpty() }
                            .joinToString(separator = " · ")
                    RecipeRow(
                        name = recipePreview.name,
                        imageUrl = recipePreview.imageUrl,
                        onClick = { onClick(recipePreview.id) },
                        supportingContent =
                            if (keywordsLine.isNotEmpty()) {
                                {
                                    Text(
                                        text = keywordsLine,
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
    }
}

@PreviewScreenSizes
@Composable
private fun RecipeListPreview() {
    val recipePreviews =
        List(10) { id ->
            RecipePreview(
                id = "r_$id",
                name = "Recipe $id",
                keywords = List(nextInt(0, 5)) { "Keyword $it" }.toSet(),
                category = "",
                imageUrl = "",
                createdAt = "",
                modifiedAt = "",
            )
        }
    val allKeywords = setOf("Keyword 1", "Keyword 2", "Keyword 3")
    NextcloudCookbookTheme {
        RecipeListLayout(
            recipePreviews = recipePreviews,
            keywords = allKeywords,
            isKeywordSelected = { nextBoolean() },
            lazyListState = rememberLazyListState(),
            onClick = {},
            onKeywordClick = {},
        )
    }
}
