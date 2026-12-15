package de.lukasneugebauer.nextcloudcookbook.recipe.domain.model

import de.lukasneugebauer.nextcloudcookbook.core.util.DataResult

data class RecipeListScreenFlowData(
    val recipePreviewsResult: DataResult<List<RecipePreview>>,
    /** Ingredients of the recipes kept on the phone, by recipe id. */
    val ingredients: Map<String, List<String>>,
    val query: String,
    val selectedKeyword: List<String>,
    val order: RecipeListScreenOrder,
)
