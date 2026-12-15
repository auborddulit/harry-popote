package de.lukasneugebauer.nextcloudcookbook.recipe.presentation.list

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import de.lukasneugebauer.nextcloudcookbook.core.data.LocalRecipeLists
import de.lukasneugebauer.nextcloudcookbook.core.util.DataResult
import de.lukasneugebauer.nextcloudcookbook.core.util.SearchText
import de.lukasneugebauer.nextcloudcookbook.recipe.data.RecipeIngredientsIndex
import de.lukasneugebauer.nextcloudcookbook.recipe.domain.model.RecipeListScreenFlowData
import de.lukasneugebauer.nextcloudcookbook.recipe.domain.model.RecipeListScreenOrder
import de.lukasneugebauer.nextcloudcookbook.recipe.domain.model.RecipePreview
import de.lukasneugebauer.nextcloudcookbook.recipe.domain.repository.RecipeRepository
import de.lukasneugebauer.nextcloudcookbook.recipe.domain.state.RecipeListScreenState
import de.lukasneugebauer.nextcloudcookbook.recipe.domain.state.SearchAppBarState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeFormatterBuilder
import java.time.format.DateTimeParseException
import javax.inject.Inject

@HiltViewModel
class RecipeListViewModel
    @Inject
    constructor(
        private val recipeRepository: RecipeRepository,
        private val refreshAllRecipesUseCase: de.lukasneugebauer.nextcloudcookbook.core.domain.usecase.RefreshAllRecipesUseCase,
        private val localRecipeLists: LocalRecipeLists,
        private val recipeIngredientsIndex: RecipeIngredientsIndex,
        savedStateHandle: SavedStateHandle,
    ) : ViewModel() {
        @Suppress("ktlint:standard:backing-property-naming")
        private val _uiState = MutableStateFlow<RecipeListScreenState>(RecipeListScreenState.Initial)
        val state: StateFlow<RecipeListScreenState>
            get() = _uiState.asStateFlow()

        private val _searchAppBarState = mutableStateOf(SearchAppBarState.CLOSED)
        val searchAppBarState: State<SearchAppBarState> = _searchAppBarState

        private val _searchQueryState = MutableStateFlow("")
        val searchQueryState = _searchQueryState.asStateFlow()

        private val _selectedKeywordsState = MutableStateFlow(emptyList<String>())
        val selectedKeywordsState = _selectedKeywordsState.asStateFlow()

        @Suppress("ktlint:standard:property-naming")
        private val _orderState = MutableStateFlow(RecipeListScreenOrder.ALPHABETICAL_ASC)
        val orderState = _orderState.asStateFlow()

        private val categoryName: String? = savedStateHandle["categoryName"]

        /** Only the favorites ("See all" of the favorites on the home screen). */
        private val favoritesOnly: Boolean = savedStateHandle.get<Boolean>("favoritesOnly") == true

        init {
            if (savedStateHandle.get<Boolean>("newestFirst") == true) {
                _orderState.update { RecipeListScreenOrder.CREATED_DESC }
            }
            val keyword: String? = savedStateHandle["keyword"]
            if (!keyword.isNullOrBlank()) {
                _selectedKeywordsState.update { listOf(keyword) }
            }
            if (savedStateHandle.get<Boolean>("openSearch") == true) {
                _searchAppBarState.value = SearchAppBarState.OPEN
            }
            getRecipePreviews()
        }

        fun toggleSearchAppBarVisibility() {
            when (_searchAppBarState.value) {
                SearchAppBarState.OPEN -> _searchAppBarState.value = SearchAppBarState.CLOSED
                SearchAppBarState.CLOSED -> _searchAppBarState.value = SearchAppBarState.OPEN
            }
        }

        fun updateSearchQuery(query: String) {
            _searchQueryState.update { query }
        }

        fun toggleKeyword(keyword: String) {
            _selectedKeywordsState.update {
                val keywords = it.toMutableList()

                if (it.contains(keyword)) {
                    keywords.remove(keyword)
                } else {
                    keywords.add(keyword)
                }

                keywords
            }
        }

        fun updateOrder(order: RecipeListScreenOrder) {
            _orderState.update { order }
        }

        private fun getRecipePreviews() {
            val recipePreviewsFlow =
                if (categoryName == null) {
                    recipeRepository.getRecipePreviewsFlow()
                } else {
                    recipeRepository.getRecipePreviewsByCategory(categoryName)
                }

            val favoriteIdsFlow =
                if (favoritesOnly) localRecipeLists.favoritesFlow.map { it.toSet() } else flowOf(null)
            val previewsWithIngredientsFlow =
                combine(
                    recipePreviewsFlow,
                    favoriteIdsFlow,
                    recipeIngredientsIndex.ingredientsFlow.onStart { emit(emptyMap()) },
                ) { result, favoriteIds, ingredients ->
                    val filtered =
                        if (favoriteIds != null && result is DataResult.Success) {
                            DataResult.Success(result.data.filter { favoriteIds.contains(it.id) })
                        } else {
                            result
                        }
                    filtered to ingredients
                }

            combine(
                previewsWithIngredientsFlow,
                _searchQueryState,
                _selectedKeywordsState,
                _orderState,
            ) { (recipePreviewsResult, ingredients), query, selectedKeywords, order ->
                RecipeListScreenFlowData(recipePreviewsResult, ingredients, query, selectedKeywords, order)
            }.onEach { (recipePreviewsResult, ingredients, query, selectedKeywords, order) ->
                val searchWords = SearchText.words(query)
                val matchedIngredients = mutableMapOf<String, String>()
                when (recipePreviewsResult) {
                    is DataResult.Loading -> _uiState.update { RecipeListScreenState.Initial }
                    is DataResult.Success ->
                        _uiState.update {
                            val recipePreviews =
                                recipePreviewsResult.data
                                    .filter {
                                        val inFilter =
                                            selectedKeywords.isEmpty() ||
                                                selectedKeywords.any { keyword ->
                                                    it.keywords.contains(keyword)
                                                }
                                        val inQuery =
                                            searchWords.isEmpty() ||
                                                matchesSearch(
                                                    recipe = it,
                                                    words = searchWords,
                                                    ingredients = ingredients[it.id].orEmpty(),
                                                    matchedIngredients = matchedIngredients,
                                                )

                                        inFilter && inQuery
                                    }

                            val allKeywords =
                                recipePreviewsResult.data
                                    .flatMap { it.keywords }
                                    .distinct()
                                    .sorted()
                            // While searching, the keywords that match come first.
                            val keywords: Set<String> =
                                if (searchWords.isEmpty()) {
                                    allKeywords.toSet()
                                } else {
                                    val (matching, others) =
                                        allKeywords.partition { keyword ->
                                            searchWords.any { word -> SearchText.contains(keyword, word) }
                                        }
                                    (matching + others).toSet()
                                }

                            val sortedRecipePreviews =
                                when (order) {
                                    RecipeListScreenOrder.ALPHABETICAL_ASC -> recipePreviews
                                    RecipeListScreenOrder.ALPHABETICAL_DESC -> recipePreviews.asReversed()
                                    RecipeListScreenOrder.CREATED_ASC -> {
                                        recipePreviews.sortedBy {
                                            try {
                                                val parsed =
                                                    ZonedDateTime.parse(
                                                        it.createdAt,
                                                        DATE_TIME_FORMATTER,
                                                    )
                                                parsed.toEpochSecond()
                                            } catch (e: DateTimeParseException) {
                                                Timber.e(e)
                                                0L
                                            }
                                        }
                                    }

                                    RecipeListScreenOrder.CREATED_DESC -> {
                                        recipePreviews.sortedByDescending {
                                            try {
                                                val parsed =
                                                    ZonedDateTime.parse(
                                                        it.createdAt,
                                                        DATE_TIME_FORMATTER,
                                                    )
                                                parsed.toEpochSecond()
                                            } catch (e: DateTimeParseException) {
                                                Timber.e(e)
                                                0L
                                            }
                                        }
                                    }

                                    RecipeListScreenOrder.MODIFIED_ASC -> {
                                        recipePreviews.sortedBy {
                                            try {
                                                val parsed =
                                                    ZonedDateTime.parse(
                                                        it.modifiedAt,
                                                        DATE_TIME_FORMATTER,
                                                    )
                                                parsed.toEpochSecond()
                                            } catch (e: DateTimeParseException) {
                                                Timber.e(e)
                                                0L
                                            }
                                        }
                                    }

                                    RecipeListScreenOrder.MODIFIED_DESC -> {
                                        recipePreviews.sortedByDescending {
                                            try {
                                                val parsed =
                                                    ZonedDateTime.parse(
                                                        it.modifiedAt,
                                                        DATE_TIME_FORMATTER,
                                                    )
                                                parsed.toEpochSecond()
                                            } catch (e: DateTimeParseException) {
                                                Timber.e(e)
                                                0L
                                            }
                                        }
                                    }
                                }

                            RecipeListScreenState.Loaded(
                                recipePreviews = sortedRecipePreviews,
                                keywords = keywords,
                                searchWords = searchWords,
                                matchedIngredients = matchedIngredients.toMap(),
                                isFiltered = searchWords.isNotEmpty() || selectedKeywords.isNotEmpty(),
                            )
                        }

                    is DataResult.Error -> _uiState.update { RecipeListScreenState.Error(recipePreviewsResult.message) }
                }
            }.launchIn(viewModelScope)
        }

        /**
         * Whether every word of the search is in the recipe's name, keywords, category or
         * ingredients. When a word is only in the ingredients, the ingredient that has it goes
         * into [matchedIngredients], to show it under the name.
         */
        private fun matchesSearch(
            recipe: RecipePreview,
            words: List<String>,
            ingredients: List<String>,
            matchedIngredients: MutableMap<String, String>,
        ): Boolean {
            val name = SearchText.normalize(recipe.name)
            val others = SearchText.normalize((recipe.keywords + recipe.category).joinToString(" "))
            var ingredientShown: String? = null
            val allFound =
                words.all { word ->
                    if (name.contains(word) || others.contains(word)) {
                        true
                    } else {
                        val ingredient = ingredients.firstOrNull { SearchText.contains(it, word) }
                        if (ingredient != null && ingredientShown == null) ingredientShown = ingredient
                        ingredient != null
                    }
                }
            if (allFound) {
                ingredientShown?.let { matchedIngredients[recipe.id] = it.trim() }
            }
            return allFound
        }

        fun refreshRecipes() {
            viewModelScope.launch {
                try {
                    refreshAllRecipesUseCase.invoke()
                } catch (e: Exception) {
                    Timber.e(e)
                }
            }
        }

        companion object {
            val DATE_TIME_FORMATTER: DateTimeFormatter =
                DateTimeFormatterBuilder()
                    .appendPattern("yyyy-MM-dd'T'HH:mm:ss")
                    .optionalStart()
                    .appendPattern("X")
                    .optionalEnd()
                    .toFormatter()
        }
    }
