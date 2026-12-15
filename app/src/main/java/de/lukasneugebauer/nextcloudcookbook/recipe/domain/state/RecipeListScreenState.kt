package de.lukasneugebauer.nextcloudcookbook.recipe.domain.state

import de.lukasneugebauer.nextcloudcookbook.core.util.UiText
import de.lukasneugebauer.nextcloudcookbook.recipe.domain.model.RecipePreview

sealed interface RecipeListScreenState {
    object Initial : RecipeListScreenState

    data class Loaded(
        val recipePreviews: List<RecipePreview>,
        val keywords: Set<String>,
        /** The words searched for, without capitals and accents. */
        val searchWords: List<String> = emptyList(),
        /** For recipes found by an ingredient: that ingredient, by recipe id. */
        val matchedIngredients: Map<String, String> = emptyMap(),
        /** Whether a search or a keyword narrows the list. */
        val isFiltered: Boolean = false,
    ) : RecipeListScreenState

    data class Error(
        val uiText: UiText,
    ) : RecipeListScreenState
}
