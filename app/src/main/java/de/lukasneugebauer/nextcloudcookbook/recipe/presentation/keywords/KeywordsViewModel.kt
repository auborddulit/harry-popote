package de.lukasneugebauer.nextcloudcookbook.recipe.presentation.keywords

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import de.lukasneugebauer.nextcloudcookbook.core.util.DataResult
import de.lukasneugebauer.nextcloudcookbook.core.util.SearchText
import de.lukasneugebauer.nextcloudcookbook.core.util.UiText
import de.lukasneugebauer.nextcloudcookbook.recipe.domain.model.RecipePreview
import de.lukasneugebauer.nextcloudcookbook.recipe.domain.repository.RecipeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import javax.inject.Inject

data class KeywordCount(
    val keyword: String,
    /** Recipes that have this keyword and all the selected ones. */
    val recipeCount: Int,
)

sealed interface KeywordsScreenState {
    object Initial : KeywordsScreenState

    data class Loaded(
        /** The selected keywords first, then the others that still give recipes, the most used first. */
        val keywords: List<KeywordCount>,
        val selected: List<String>,
        /** Recipes that have every selected keyword, empty while none is selected. */
        val recipes: List<RecipePreview>,
        /** Whether the recipes have any keyword at all. */
        val hasKeywords: Boolean,
    ) : KeywordsScreenState

    data class Error(
        val uiText: UiText,
    ) : KeywordsScreenState
}

/** Keywords tab: touch several keywords to see the recipes that have all of them. */
@HiltViewModel
class KeywordsViewModel
    @Inject
    constructor(
        recipeRepository: RecipeRepository,
    ) : ViewModel() {
        private val _uiState = MutableStateFlow<KeywordsScreenState>(KeywordsScreenState.Initial)
        val uiState: StateFlow<KeywordsScreenState> = _uiState.asStateFlow()

        private val _filter = MutableStateFlow("")
        val filter: StateFlow<String> = _filter.asStateFlow()

        private val selected = MutableStateFlow(emptyList<String>())

        init {
            combine(recipeRepository.getRecipePreviewsFlow(), _filter, selected) { result, filter, selected ->
                when (result) {
                    is DataResult.Loading -> _uiState.value.takeIf { it is KeywordsScreenState.Loaded } ?: KeywordsScreenState.Initial
                    is DataResult.Success -> buildState(result.data, filter, selected)
                    is DataResult.Error -> KeywordsScreenState.Error(result.message)
                }
            }.onEach { state -> _uiState.update { state } }
                .launchIn(viewModelScope)
        }

        fun updateFilter(filter: String) {
            _filter.update { filter }
        }

        fun toggleKeyword(keyword: String) {
            selected.update { if (it.contains(keyword)) it - keyword else it + keyword }
            // A chosen keyword is found: the filter has done its job.
            _filter.update { "" }
        }

        fun clearSelection() {
            selected.update { emptyList() }
        }

        private fun buildState(
            recipes: List<RecipePreview>,
            filter: String,
            selected: List<String>,
        ): KeywordsScreenState.Loaded {
            val keywordsByRecipe = recipes.associate { it.id to it.cleanKeywords() }
            val matching = recipes.filter { recipe -> keywordsByRecipe[recipe.id].orEmpty().containsAll(selected) }
            val counts =
                matching
                    .flatMap { keywordsByRecipe[it.id].orEmpty() }
                    .groupingBy { it }
                    .eachCount()
            val filterWords = SearchText.words(filter)
            val others =
                counts
                    .filterKeys { keyword ->
                        keyword !in selected &&
                            filterWords.all { word -> SearchText.contains(keyword, word) }
                    }.map { (keyword, count) -> KeywordCount(keyword, count) }
                    .sortedWith(compareByDescending<KeywordCount> { it.recipeCount }.thenBy { it.keyword.lowercase() })

            return KeywordsScreenState.Loaded(
                keywords = selected.map { KeywordCount(it, matching.size) } + others,
                selected = selected,
                recipes = if (selected.isEmpty()) emptyList() else matching.sortedBy { it.name.lowercase() },
                hasKeywords = keywordsByRecipe.values.any { it.isNotEmpty() },
            )
        }

        private fun RecipePreview.cleanKeywords(): Set<String> =
            keywords
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .toSet()
    }
