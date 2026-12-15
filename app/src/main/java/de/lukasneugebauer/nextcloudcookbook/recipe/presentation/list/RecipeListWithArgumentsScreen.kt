package de.lukasneugebauer.nextcloudcookbook.recipe.presentation.list

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.generated.destinations.RecipeCreateScreenDestination
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import com.ramcosta.composedestinations.result.ResultRecipient
import de.lukasneugebauer.nextcloudcookbook.R
import de.lukasneugebauer.nextcloudcookbook.core.presentation.MainGraph
import de.lukasneugebauer.nextcloudcookbook.recipe.util.RecipeConstants.UNCATEGORIZED_RECIPE

@Destination<MainGraph>
@Composable
fun AnimatedVisibilityScope.RecipeListWithArgumentsScreen(
    navigator: DestinationsNavigator,
    categoryName: String?,
    @Suppress("UNUSED_PARAMETER") keyword: String?,
    // Read by RecipeListViewModel: opens the search field right away (search bar of the home screen).
    @Suppress("UNUSED_PARAMETER") openSearch: Boolean = false,
    // Read by RecipeListViewModel: only the favorites ("See all" of the favorites on the home screen).
    favoritesOnly: Boolean = false,
    // Read by RecipeListViewModel: the newest recipes first ("See all" of "Recently added").
    newestFirst: Boolean = false,
    resultRecipient: ResultRecipient<RecipeCreateScreenDestination, String>,
    viewModel: RecipeListViewModel = hiltViewModel(),
) {
    val title =
        when {
            favoritesOnly -> stringResource(id = R.string.home_favorites)
            newestFirst -> stringResource(id = R.string.home_recently_added)
            categoryName == UNCATEGORIZED_RECIPE -> stringResource(id = R.string.recipe_uncategorised)
            else -> categoryName
        }
    RecipeListScreenWrapper(
        navigator = navigator,
        title = title,
        resultRecipient = resultRecipient,
        viewModel = viewModel,
    )
}
