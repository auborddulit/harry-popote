package de.lukasneugebauer.nextcloudcookbook.recipe.domain.model

/** Everything the home screen shows, worked out from the recipe list and the lists kept on the phone. */
data class HomeScreenData(
    val recipeCount: Int,
    /** Categories with their number of recipes, the biggest first. */
    val categories: List<HomeCategory>,
    /** Favorite recipes, the last added first. */
    val favorites: List<RecipePreview>,
    val favoriteIds: Set<String>,
    /** Recipes opened lately, the last opened first. */
    val recents: List<RecipePreview>,
    /** Recipes added lately, the newest first. */
    val newest: List<HomeNewRecipe>,
    /** A recipe picked at random, to give an idea. */
    val randomIdea: RecipePreview?,
)

data class HomeCategory(
    /** The name the server uses, `*` for recipes without a category. */
    val name: String,
    val recipeCount: Int,
)

data class HomeNewRecipe(
    val recipe: RecipePreview,
    /** Number of days since the recipe was added, or `null` when the server gave no date. */
    val daysAgo: Long?,
)
