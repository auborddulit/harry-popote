package de.lukasneugebauer.nextcloudcookbook.recipe.presentation.home

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.generated.destinations.RecipeDetailScreenDestination
import com.ramcosta.composedestinations.generated.destinations.RecipeListWithArgumentsScreenDestination
import com.ramcosta.composedestinations.generated.destinations.SettingsScreenDestination
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import de.lukasneugebauer.nextcloudcookbook.R
import de.lukasneugebauer.nextcloudcookbook.core.domain.state.LocalAppState
import de.lukasneugebauer.nextcloudcookbook.core.presentation.MainGraph
import de.lukasneugebauer.nextcloudcookbook.core.presentation.components.Loader
import de.lukasneugebauer.nextcloudcookbook.core.presentation.components.RecipeRow
import de.lukasneugebauer.nextcloudcookbook.core.presentation.components.pluralResource
import de.lukasneugebauer.nextcloudcookbook.core.presentation.error.NotFoundScreen
import de.lukasneugebauer.nextcloudcookbook.core.presentation.error.UnknownErrorScreen
import de.lukasneugebauer.nextcloudcookbook.core.presentation.ui.theme.NextcloudCookbookTheme
import de.lukasneugebauer.nextcloudcookbook.recipe.domain.model.HomeScreenDataResult
import de.lukasneugebauer.nextcloudcookbook.recipe.domain.model.Recipe
import de.lukasneugebauer.nextcloudcookbook.recipe.domain.model.RecipePreview
import de.lukasneugebauer.nextcloudcookbook.recipe.domain.state.HomeScreenState
import de.lukasneugebauer.nextcloudcookbook.recipe.util.RecipeConstants.HOME_SCREEN_RECIPES_PER_CATEGORY
import de.lukasneugebauer.nextcloudcookbook.recipe.util.RecipeConstants.UNCATEGORIZED_RECIPE
import de.lukasneugebauer.nextcloudcookbook.recipe.util.emptyRecipe
import kotlinx.coroutines.launch
import java.time.Duration

@Destination<MainGraph>
@Composable
fun AnimatedVisibilityScope.HomeScreen(
    navigator: DestinationsNavigator,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    HomeScreen(
        uiState = uiState,
        onSettingsIconClick = { navigator.navigate(SettingsScreenDestination()) },
        onSearchClick = {
            navigator.navigate(
                RecipeListWithArgumentsScreenDestination(
                    categoryName = null,
                    keyword = null,
                    openSearch = true,
                ),
            )
        },
        onHeadlineClick = { categoryName ->
            navigator.navigate(
                RecipeListWithArgumentsScreenDestination(
                    categoryName = categoryName,
                    keyword = null,
                ),
            )
        },
        onRecipeClick = { recipeId ->
            navigator.navigate(
                RecipeDetailScreenDestination(
                    recipeId = recipeId,
                ),
            )
        },
    )
}

@Composable
fun TopBar(onSettingsIconClick: () -> Unit) {
    TopAppBar(
        title = {
            Text(
                text = stringResource(id = R.string.app_name),
            )
        },
        actions = {
            IconButton(onClick = onSettingsIconClick) {
                Icon(
                    imageVector = Icons.Outlined.Settings,
                    contentDescription = stringResource(id = R.string.common_settings),
                )
            }
        },
        colors =
            TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.background,
                scrolledContainerColor = MaterialTheme.colorScheme.background,
            ),
    )
}

@Composable
fun HomeScreen(
    uiState: HomeScreenState,
    onSettingsIconClick: () -> Unit,
    onSearchClick: () -> Unit,
    onHeadlineClick: (categoryName: String) -> Unit,
    onRecipeClick: (recipeId: String) -> Unit,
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

    Scaffold(
        topBar = {
            TopBar(onSettingsIconClick = onSettingsIconClick)
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        when (uiState) {
            HomeScreenState.Initial -> Loader()
            is HomeScreenState.Loaded -> {
                val homeScreenData = uiState.data
                if (homeScreenData.isEmpty()) {
                    NotFoundScreen()
                } else {
                    LazyColumn(
                        state = lazyListState,
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .padding(innerPadding),
                        contentPadding =
                            PaddingValues(
                                start = dimensionResource(id = R.dimen.padding_m),
                                end = dimensionResource(id = R.dimen.padding_m),
                                top = dimensionResource(id = R.dimen.padding_s),
                                bottom = dimensionResource(id = R.dimen.padding_l),
                            ),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        item(key = "search", contentType = "search") {
                            HomeSearchBar(onClick = onSearchClick)
                        }
                        homeScreenData.forEach { item ->
                            when (item) {
                                is HomeScreenDataResult.Single ->
                                    recipeOfTheDay(
                                        title = item.headline,
                                        recipe = item.recipe,
                                        onRecipeClick = onRecipeClick,
                                    )

                                is HomeScreenDataResult.Row ->
                                    categorySection(
                                        item = item,
                                        onHeadlineClick = onHeadlineClick,
                                        onRecipeClick = onRecipeClick,
                                    )
                            }
                        }
                    }
                }
            }
            is HomeScreenState.Error -> UnknownErrorScreen()
        }
    }
}

private fun LazyListScope.recipeOfTheDay(
    title: Int,
    recipe: Recipe,
    onRecipeClick: (recipeId: String) -> Unit,
) {
    item(contentType = "header") {
        SectionHeader(title = stringResource(id = title))
    }
    item(contentType = "recipe") {
        RecipeRow(
            name = recipe.name,
            imageUrl = recipe.imageUrl,
            onClick = { onRecipeClick(recipe.id) },
            supportingContent = { RecipeOfTheDayDetails(recipe = recipe) },
        )
    }
}

private fun LazyListScope.categorySection(
    item: HomeScreenDataResult.Row,
    onHeadlineClick: (categoryName: String) -> Unit,
    onRecipeClick: (recipeId: String) -> Unit,
) {
    val total = item.recipes.size
    item(contentType = "header") {
        SectionHeader(
            title =
                if (item.headline == UNCATEGORIZED_RECIPE) {
                    stringResource(R.string.recipe_uncategorised)
                } else {
                    item.headline
                },
            seeAllCount = total.takeIf { it > HOME_SCREEN_RECIPES_PER_CATEGORY },
            onSeeAllClick = { onHeadlineClick(item.headline) },
        )
    }
    items(
        items = item.recipes.take(HOME_SCREEN_RECIPES_PER_CATEGORY),
        contentType = { "recipe" },
    ) { recipe ->
        val keywordsLine = recipe.keywordsLine()
        RecipeRow(
            name = recipe.name,
            imageUrl = recipe.imageUrl,
            onClick = { onRecipeClick(recipe.id) },
            supportingContent =
                if (keywordsLine != null) {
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

private fun RecipePreview.keywordsLine(): String? =
    keywords
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .take(3)
        .joinToString(separator = " · ")
        .ifEmpty { null }

@Composable
private fun HomeSearchBar(onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp)
                .heightIn(min = 52.dp),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainer,
        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Outlined.Search,
                contentDescription = null,
            )
            Text(
                text = stringResource(id = R.string.home_search_hint),
                modifier = Modifier.padding(start = 16.dp),
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    seeAllCount: Int? = null,
    onSeeAllClick: () -> Unit = {},
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(top = 12.dp)
                .heightIn(min = 48.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            modifier =
                Modifier
                    .weight(1f)
                    .semantics { heading() },
            style = MaterialTheme.typography.titleLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (seeAllCount != null) {
            TextButton(onClick = onSeeAllClick) {
                Text(text = stringResource(id = R.string.home_see_all, seeAllCount))
            }
        }
    }
}

@Composable
private fun RecipeOfTheDayDetails(recipe: Recipe) {
    val duration =
        recipe.totalTime?.takeIf { !it.isZero && !it.isNegative }
            ?: listOfNotNull(recipe.prepTime, recipe.cookTime)
                .fold(Duration.ZERO) { sum, part -> sum.plus(part) }
                .takeIf { !it.isZero && !it.isNegative }
    val servings = recipe.yield.takeIf { it > 0 }

    if (duration == null && servings == null) return

    Row(
        modifier = Modifier.padding(top = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (duration != null) {
            Icon(
                imageVector = Icons.Outlined.Schedule,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = formatDuration(duration),
                modifier = Modifier.padding(start = 4.dp, end = 16.dp),
                maxLines = 1,
            )
        }
        if (servings != null) {
            Icon(
                imageVector = Icons.Outlined.Group,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = pluralResource(resId = R.plurals.recipe_servings, quantity = servings, servings),
                modifier = Modifier.padding(start = 4.dp),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun formatDuration(duration: Duration): String {
    val totalMinutes = duration.toMinutes().toInt()
    val hours = totalMinutes / 60
    val minutes = totalMinutes % 60
    return when {
        hours == 0 -> stringResource(id = R.string.recipe_duration, minutes)
        minutes == 0 -> stringResource(id = R.string.duration_hours, hours)
        else -> stringResource(id = R.string.duration_hours_minutes, hours, minutes)
    }
}

@PreviewLightDark
@Composable
private fun HomeLayoutPreview() {
    NextcloudCookbookTheme {
        val recipePreview =
            RecipePreview(
                id = "1",
                name = "Tarte aux poireaux",
                keywords = setOf("Végétarien", "Four"),
                category = "Dîner",
                imageUrl = "",
                createdAt = "",
                modifiedAt = "",
            )
        val uiState =
            HomeScreenState.Loaded(
                data =
                    listOf(
                        HomeScreenDataResult.Single(
                            headline = R.string.home_recommendation,
                            recipe =
                                emptyRecipe().copy(
                                    name = "Gratin dauphinois",
                                    yield = 6,
                                    totalTime = Duration.ofMinutes(75),
                                ),
                        ),
                        HomeScreenDataResult.Row(
                            headline = "Dîner",
                            recipes = List(5) { recipePreview.copy(id = "d$it") },
                        ),
                        HomeScreenDataResult.Row(
                            headline = "Desserts",
                            recipes = List(2) { recipePreview.copy(id = "s$it", name = "Crêpes", keywords = emptySet()) },
                        ),
                    ),
            )
        HomeScreen(
            uiState = uiState,
            onSettingsIconClick = {},
            onSearchClick = {},
            onHeadlineClick = {},
            onRecipeClick = {},
        )
    }
}

@Preview
@Composable
private fun EmptyHomeLayoutPreview() {
    NextcloudCookbookTheme {
        val uiState = HomeScreenState.Loaded(data = emptyList())
        HomeScreen(
            uiState = uiState,
            onSettingsIconClick = {},
            onSearchClick = {},
            onHeadlineClick = {},
            onRecipeClick = {},
        )
    }
}
