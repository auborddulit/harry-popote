package de.lukasneugebauer.nextcloudcookbook.recipe.presentation.home

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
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
import com.ramcosta.composedestinations.generated.destinations.StartScreenDestination
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import de.lukasneugebauer.nextcloudcookbook.R
import de.lukasneugebauer.nextcloudcookbook.core.domain.state.LocalAppState
import de.lukasneugebauer.nextcloudcookbook.core.presentation.MainGraph
import de.lukasneugebauer.nextcloudcookbook.core.presentation.components.AuthorizedImage
import de.lukasneugebauer.nextcloudcookbook.core.presentation.components.Loader
import de.lukasneugebauer.nextcloudcookbook.core.presentation.components.RecipeRow
import de.lukasneugebauer.nextcloudcookbook.core.presentation.components.pluralResource
import de.lukasneugebauer.nextcloudcookbook.core.presentation.error.NotFoundScreen
import de.lukasneugebauer.nextcloudcookbook.core.presentation.error.UnknownErrorScreen
import de.lukasneugebauer.nextcloudcookbook.core.presentation.ui.theme.NextcloudCookbookTheme
import de.lukasneugebauer.nextcloudcookbook.recipe.domain.model.HomeCategory
import de.lukasneugebauer.nextcloudcookbook.recipe.domain.model.HomeNewRecipe
import de.lukasneugebauer.nextcloudcookbook.recipe.domain.model.HomeScreenData
import de.lukasneugebauer.nextcloudcookbook.recipe.domain.model.RecipePreview
import de.lukasneugebauer.nextcloudcookbook.recipe.domain.state.HomeScreenState
import de.lukasneugebauer.nextcloudcookbook.recipe.util.RecipeConstants.UNCATEGORIZED_RECIPE
import io.github.auborddulit.kit.CarteReconnexion
import io.github.auborddulit.kit.EnTeteAccueil
import kotlinx.coroutines.launch

@Destination<MainGraph>
@Composable
fun AnimatedVisibilityScope.HomeScreen(
    navigator: DestinationsNavigator,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    val isAccountRefused by viewModel.isAccountRefused.collectAsState()
    HomeScreen(
        uiState = uiState,
        isAccountRefused = isAccountRefused,
        onSignInAgainClick = {
            viewModel.signInAgain()
            navigator.navigate(StartScreenDestination(isSigningInAgain = true))
        },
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
        onCategoryClick = { categoryName ->
            navigator.navigate(
                RecipeListWithArgumentsScreenDestination(
                    categoryName = categoryName,
                    keyword = null,
                ),
            )
        },
        onAllFavoritesClick = {
            navigator.navigate(
                RecipeListWithArgumentsScreenDestination(
                    categoryName = null,
                    keyword = null,
                    favoritesOnly = true,
                ),
            )
        },
        onAllNewestClick = {
            navigator.navigate(
                RecipeListWithArgumentsScreenDestination(
                    categoryName = null,
                    keyword = null,
                    newestFirst = true,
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
        onAnotherIdeaClick = { viewModel.showAnotherIdea() },
    )
}

@Composable
fun TopBar(onSettingsIconClick: () -> Unit) {
    // The icon takes the text color: black in light mode, white in dark mode.
    EnTeteAccueil(
        icone = painterResource(id = R.drawable.ic_app_logo),
        debutNom = stringResource(id = R.string.app_name_start),
        finNom = stringResource(id = R.string.app_name_end),
        onReglages = onSettingsIconClick,
    )
}

@Composable
fun HomeScreen(
    uiState: HomeScreenState,
    onSettingsIconClick: () -> Unit,
    onSearchClick: () -> Unit,
    onCategoryClick: (categoryName: String) -> Unit,
    onAllFavoritesClick: () -> Unit,
    onAllNewestClick: () -> Unit,
    onRecipeClick: (recipeId: String) -> Unit,
    onAnotherIdeaClick: () -> Unit,
    isAccountRefused: Boolean = false,
    onSignInAgainClick: () -> Unit = {},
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
        Column(modifier = Modifier.padding(innerPadding)) {
            if (isAccountRefused) {
                CarteReconnexion(
                    onReconnecter = onSignInAgainClick,
                    modifier =
                        Modifier.padding(
                            horizontal = dimensionResource(id = R.dimen.padding_m),
                            vertical = dimensionResource(id = R.dimen.padding_s),
                        ),
                    sousTitre = stringResource(id = R.string.home_account_refused),
                )
            }
            when (uiState) {
                HomeScreenState.Initial -> Loader()
                is HomeScreenState.Loaded -> {
                    val data = uiState.data
                    if (data.recipeCount == 0) {
                        NotFoundScreen()
                    } else {
                        LazyColumn(
                            state = lazyListState,
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding =
                                PaddingValues(
                                    top = dimensionResource(id = R.dimen.padding_s),
                                    bottom = dimensionResource(id = R.dimen.padding_l),
                                ),
                        ) {
                            item(key = "search", contentType = "search") {
                                HomeSearchBar(onClick = onSearchClick)
                            }
                            homeContent(
                                data = data,
                                onCategoryClick = onCategoryClick,
                                onAllFavoritesClick = onAllFavoritesClick,
                                onAllNewestClick = onAllNewestClick,
                                onRecipeClick = onRecipeClick,
                                onAnotherIdeaClick = onAnotherIdeaClick,
                            )
                        }
                    }
                }
                is HomeScreenState.Error -> UnknownErrorScreen()
            }
        }
    }
}

private fun LazyListScope.homeContent(
    data: HomeScreenData,
    onCategoryClick: (categoryName: String) -> Unit,
    onAllFavoritesClick: () -> Unit,
    onAllNewestClick: () -> Unit,
    onRecipeClick: (recipeId: String) -> Unit,
    onAnotherIdeaClick: () -> Unit,
) {
    if (data.categories.isNotEmpty()) {
        item(key = "categories", contentType = "categories") {
            CategoryChips(categories = data.categories, onClick = onCategoryClick)
        }
    }

    item(key = "favorites-header", contentType = "header") {
        SectionHeader(
            title = stringResource(id = R.string.home_favorites),
            seeAllCount = data.favorites.size.takeIf { it > 0 },
            onSeeAllClick = onAllFavoritesClick,
        )
    }
    item(key = "favorites", contentType = "cards") {
        if (data.favorites.isEmpty()) {
            FavoritesHint()
        } else {
            RecipeCards(
                recipes = data.favorites,
                favoriteIds = data.favoriteIds,
                onClick = onRecipeClick,
            )
        }
    }

    if (data.recents.isNotEmpty()) {
        item(key = "recents-header", contentType = "header") {
            SectionHeader(title = stringResource(id = R.string.home_recently_viewed))
        }
        item(key = "recents", contentType = "cards") {
            RecipeCards(
                recipes = data.recents,
                favoriteIds = data.favoriteIds,
                onClick = onRecipeClick,
            )
        }
    }

    if (data.newest.isNotEmpty()) {
        item(key = "newest-header", contentType = "header") {
            SectionHeader(
                title = stringResource(id = R.string.home_recently_added),
                seeAllCount = data.recipeCount,
                onSeeAllClick = onAllNewestClick,
            )
        }
        items(
            items = data.newest,
            key = { "newest-${it.recipe.id}" },
            contentType = { "recipe" },
        ) { newRecipe ->
            NewRecipeRow(newRecipe = newRecipe, onClick = { onRecipeClick(newRecipe.recipe.id) })
        }
    }

    data.randomIdea?.let { idea ->
        item(key = "idea-header", contentType = "header") {
            SectionHeader(title = stringResource(id = R.string.home_random_idea))
        }
        item(key = "idea", contentType = "recipe") {
            val line = categoryLine(idea)
            RecipeRow(
                name = idea.name,
                imageUrl = idea.imageUrl,
                onClick = { onRecipeClick(idea.id) },
                modifier = Modifier.padding(horizontal = dimensionResource(id = R.dimen.padding_m)),
                supportingContent =
                    if (line != null) {
                        { OneLine(text = line) }
                    } else {
                        null
                    },
                trailingContent =
                    if (data.recipeCount > 1) {
                        {
                            TextButton(onClick = onAnotherIdeaClick) {
                                Icon(
                                    imageVector = Icons.Outlined.Refresh,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = stringResource(id = R.string.home_random_idea_other),
                                    modifier = Modifier.padding(start = 4.dp),
                                )
                            }
                        }
                    } else {
                        null
                    },
            )
        }
    }
}

@Composable
private fun HomeSearchBar(onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(horizontal = dimensionResource(id = R.dimen.padding_m))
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

/** One chip per category with its number of recipes, the whole row scrolls sideways. */
@Composable
private fun CategoryChips(
    categories: List<HomeCategory>,
    onClick: (categoryName: String) -> Unit,
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = dimensionResource(id = R.dimen.padding_m)),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(items = categories, key = { it.name }) { category ->
            val name =
                if (category.name == UNCATEGORIZED_RECIPE) {
                    stringResource(id = R.string.home_no_category)
                } else {
                    category.name
                }
            AssistChip(
                onClick = { onClick(category.name) },
                label = { Text(text = stringResource(id = R.string.home_category_chip, name, category.recipeCount)) },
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
                .padding(top = 16.dp, bottom = 4.dp)
                .padding(horizontal = dimensionResource(id = R.dimen.padding_m))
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

/** Recipes as small cards in a row that scrolls sideways. */
@Composable
private fun RecipeCards(
    recipes: List<RecipePreview>,
    favoriteIds: Set<String>,
    onClick: (recipeId: String) -> Unit,
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = dimensionResource(id = R.dimen.padding_m)),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(items = recipes, key = { it.id }) { recipe ->
            RecipeCard(
                recipe = recipe,
                isFavorite = favoriteIds.contains(recipe.id),
                onClick = { onClick(recipe.id) },
            )
        }
    }
}

@Composable
private fun RecipeCard(
    recipe: RecipePreview,
    isFavorite: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.width(RECIPE_CARD_WIDTH),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.background,
    ) {
        Column {
            Box {
                AuthorizedImage(
                    imageUrl = recipe.imageUrl,
                    // The name below already tells what the picture shows.
                    contentDescription = null,
                    modifier =
                        Modifier
                            .size(width = RECIPE_CARD_WIDTH, height = 96.dp)
                            .clip(MaterialTheme.shapes.medium),
                )
                if (isFavorite) {
                    Surface(
                        modifier =
                            Modifier
                                .align(Alignment.TopEnd)
                                .padding(6.dp)
                                .size(26.dp),
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.background.copy(alpha = 0.92f),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Favorite,
                            contentDescription = stringResource(id = R.string.home_favorite_badge),
                            modifier = Modifier.padding(5.dp),
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
            Text(
                text = recipe.name,
                modifier = Modifier.padding(top = 8.dp, bottom = 4.dp),
                style = MaterialTheme.typography.titleSmall,
                maxLines = 2,
                minLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** Shown in place of the favorites as long as there are none. */
@Composable
private fun FavoritesHint() {
    Surface(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(horizontal = dimensionResource(id = R.dimen.padding_m)),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainer,
        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Outlined.FavoriteBorder,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = stringResource(id = R.string.home_favorites_hint),
                modifier = Modifier.padding(start = 16.dp),
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

@Composable
private fun NewRecipeRow(
    newRecipe: HomeNewRecipe,
    onClick: () -> Unit,
) {
    val recipe = newRecipe.recipe
    val parts =
        listOfNotNull(
            newRecipe.daysAgo?.let { addedAgo(daysAgo = it) },
            categoryLine(recipe),
        )
    RecipeRow(
        name = recipe.name,
        imageUrl = recipe.imageUrl,
        onClick = onClick,
        modifier =
            Modifier
                .padding(horizontal = dimensionResource(id = R.dimen.padding_m))
                .padding(bottom = 8.dp),
        supportingContent =
            if (parts.isNotEmpty()) {
                { OneLine(text = parts.joinToString(separator = " · ")) }
            } else {
                null
            },
    )
}

@Composable
private fun OneLine(text: String) {
    Text(
        text = text,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

private fun categoryLine(recipe: RecipePreview): String? = recipe.category.trim().ifEmpty { null }

/** "Today", "Yesterday", "3 days ago", "2 weeks ago", "5 months ago" or "2 years ago". */
@Composable
private fun addedAgo(daysAgo: Long): String {
    val days = daysAgo.toInt()
    return when {
        days < 1 -> stringResource(id = R.string.home_added_today)
        days < 2 -> stringResource(id = R.string.home_added_yesterday)
        days < 7 -> pluralResource(R.plurals.home_added_days_ago, days, days)
        days < 31 -> (days / 7).let { pluralResource(R.plurals.home_added_weeks_ago, it, it) }
        days < 365 -> (days / 30).coerceAtLeast(1).let { pluralResource(R.plurals.home_added_months_ago, it, it) }
        else -> (days / 365).let { pluralResource(R.plurals.home_added_years_ago, it, it) }
    }
}

private val RECIPE_CARD_WIDTH = 120.dp

private val previewRecipe =
    RecipePreview(
        id = "1",
        name = "Tarte aux poireaux",
        keywords = setOf("Végétarien", "Four"),
        category = "Plat",
        imageUrl = "",
        createdAt = "",
        modifiedAt = "",
    )

@PreviewLightDark
@Composable
private fun HomeLayoutPreview() {
    NextcloudCookbookTheme {
        val favorites = List(4) { previewRecipe.copy(id = "f$it", name = "Crêpes de la Chandeleur") }
        val uiState =
            HomeScreenState.Loaded(
                data =
                    HomeScreenData(
                        recipeCount = 33,
                        categories =
                            listOf(
                                HomeCategory(name = "Plat", recipeCount = 14),
                                HomeCategory(name = "Dessert", recipeCount = 9),
                                HomeCategory(name = "Soupe", recipeCount = 6),
                            ),
                        favorites = favorites,
                        favoriteIds = favorites.map { it.id }.toSet(),
                        recents = List(3) { previewRecipe.copy(id = "r$it") },
                        newest =
                            listOf(
                                HomeNewRecipe(previewRecipe.copy(id = "n1", name = "Clafoutis aux cerises"), 2),
                                HomeNewRecipe(previewRecipe.copy(id = "n2", name = "Croque-monsieur"), 9),
                            ),
                        randomIdea = previewRecipe.copy(id = "i", name = "Curry de lentilles"),
                    ),
            )
        HomeScreen(
            uiState = uiState,
            onSettingsIconClick = {},
            onSearchClick = {},
            onCategoryClick = {},
            onAllFavoritesClick = {},
            onAllNewestClick = {},
            onRecipeClick = {},
            onAnotherIdeaClick = {},
        )
    }
}

@Preview
@Composable
private fun NoFavoritesHomeLayoutPreview() {
    NextcloudCookbookTheme {
        val uiState =
            HomeScreenState.Loaded(
                data =
                    HomeScreenData(
                        recipeCount = 1,
                        categories = listOf(HomeCategory(name = UNCATEGORIZED_RECIPE, recipeCount = 1)),
                        favorites = emptyList(),
                        favoriteIds = emptySet(),
                        recents = emptyList(),
                        newest = emptyList(),
                        randomIdea = previewRecipe,
                    ),
            )
        HomeScreen(
            uiState = uiState,
            onSettingsIconClick = {},
            onSearchClick = {},
            onCategoryClick = {},
            onAllFavoritesClick = {},
            onAllNewestClick = {},
            onRecipeClick = {},
            onAnotherIdeaClick = {},
        )
    }
}
