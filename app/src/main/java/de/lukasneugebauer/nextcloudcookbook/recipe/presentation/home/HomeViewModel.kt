package de.lukasneugebauer.nextcloudcookbook.recipe.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import de.lukasneugebauer.nextcloudcookbook.core.data.AccountSession
import de.lukasneugebauer.nextcloudcookbook.core.data.LocalRecipeLists
import de.lukasneugebauer.nextcloudcookbook.core.util.DataResult
import de.lukasneugebauer.nextcloudcookbook.recipe.domain.model.HomeCategory
import de.lukasneugebauer.nextcloudcookbook.recipe.domain.model.HomeNewRecipe
import de.lukasneugebauer.nextcloudcookbook.recipe.domain.model.HomeScreenData
import de.lukasneugebauer.nextcloudcookbook.recipe.domain.model.RecipePreview
import de.lukasneugebauer.nextcloudcookbook.recipe.domain.repository.RecipeRepository
import de.lukasneugebauer.nextcloudcookbook.recipe.domain.state.HomeScreenState
import de.lukasneugebauer.nextcloudcookbook.recipe.util.RecipeConstants.UNCATEGORIZED_RECIPE
import de.lukasneugebauer.nextcloudcookbook.recipe.util.parseRecipeDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import java.time.Duration
import java.time.Instant
import javax.inject.Inject
import kotlin.random.Random

@HiltViewModel
class HomeViewModel
    @Inject
    constructor(
        recipeRepository: RecipeRepository,
        localRecipeLists: LocalRecipeLists,
        private val session: AccountSession,
    ) : ViewModel() {
        private val _uiState = MutableStateFlow<HomeScreenState>(HomeScreenState.Initial)
        val uiState: StateFlow<HomeScreenState> = _uiState.asStateFlow()

        /** The server no longer accepts the account: the user has to sign in again. */
        val isAccountRefused: StateFlow<Boolean> =
            session.isRefused.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

        /** Mixes the recipes in a new order each time the app starts. */
        private val shuffleSeed = Random.nextLong()

        /** Moves to the next recipe of the mixed order when "Another one" is touched. */
        private val ideaIndex = MutableStateFlow(0)

        init {
            combine(
                recipeRepository.getRecipePreviewsFlow(),
                localRecipeLists.favoritesFlow,
                localRecipeLists.recentsFlow,
                ideaIndex,
            ) { result, favoriteIds, recentIds, index ->
                when (result) {
                    // Keep what is shown while the list refreshes.
                    is DataResult.Loading -> _uiState.value.takeIf { it is HomeScreenState.Loaded } ?: HomeScreenState.Initial
                    is DataResult.Success -> HomeScreenState.Loaded(buildData(result.data, favoriteIds, recentIds, index))
                    is DataResult.Error -> HomeScreenState.Error(result.message)
                }
            }.onEach { state -> _uiState.update { state } }
                .launchIn(viewModelScope)
        }

        fun signInAgain() {
            session.signInAgain()
        }

        fun showAnotherIdea() {
            ideaIndex.update { it + 1 }
        }

        private fun buildData(
            recipes: List<RecipePreview>,
            favoriteIds: List<String>,
            recentIds: List<String>,
            ideaIndex: Int,
        ): HomeScreenData {
            val recipesById = recipes.associateBy { it.id }
            val now = Instant.now()
            val newest =
                recipes
                    .mapNotNull { recipe -> parseRecipeDate(recipe.createdAt)?.let { recipe to it } }
                    .sortedByDescending { it.second }
                    .take(NEWEST_COUNT)
                    .map { (recipe, createdAt) ->
                        HomeNewRecipe(
                            recipe = recipe,
                            daysAgo = Duration.between(createdAt, now).toDays().coerceAtLeast(0),
                        )
                    }
            val shuffled = recipes.sortedBy { it.id }.shuffled(Random(shuffleSeed))

            return HomeScreenData(
                recipeCount = recipes.size,
                categories =
                    recipes
                        .groupingBy { it.category.ifBlank { UNCATEGORIZED_RECIPE } }
                        .eachCount()
                        .map { (name, count) -> HomeCategory(name = name, recipeCount = count) }
                        // Recipes without a category last, the others from the biggest.
                        .sortedWith(
                            compareBy<HomeCategory> { it.name == UNCATEGORIZED_RECIPE }
                                .thenByDescending { it.recipeCount }
                                .thenBy { it.name.lowercase() },
                        ),
                favorites = favoriteIds.mapNotNull { recipesById[it] },
                favoriteIds = favoriteIds.toSet(),
                recents = recentIds.mapNotNull { recipesById[it] }.take(RECENTS_COUNT),
                newest = newest,
                randomIdea = shuffled.getOrNull(ideaIndex.mod(shuffled.size.coerceAtLeast(1))),
            )
        }

        private companion object {
            const val NEWEST_COUNT = 3
            const val RECENTS_COUNT = 10
        }
    }
