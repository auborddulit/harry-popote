package de.lukasneugebauer.nextcloudcookbook.recipe.data

import com.google.gson.JsonParser
import de.lukasneugebauer.nextcloudcookbook.core.util.IoDispatcher
import de.lukasneugebauer.nextcloudcookbook.recipe.domain.dao.RecipeDao
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

/**
 * The ingredients of the recipes kept on the phone, by recipe id, so the search finds a recipe
 * by what is in it without asking the server. The list of recipes only gives names, so a recipe
 * never opened nor synchronized is not found this way.
 */
@Singleton
class RecipeIngredientsIndex
    @Inject
    constructor(
        private val recipeDao: RecipeDao,
        @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
    ) {
        val ingredientsFlow: Flow<Map<String, List<String>>> =
            recipeDao
                .getAllJson()
                .map { rows -> rows.associate { it.id to ingredientsOf(it.json) } }
                .flowOn(ioDispatcher)

        private fun ingredientsOf(json: String): List<String> =
            try {
                JsonParser
                    .parseString(json)
                    .asJsonObject
                    .get(INGREDIENTS_FIELD)
                    ?.takeIf { it.isJsonArray }
                    ?.asJsonArray
                    ?.mapNotNull { element -> element.takeIf { it.isJsonPrimitive }?.asString }
                    .orEmpty()
            } catch (e: Exception) {
                Timber.w(e, "Unreadable stored recipe")
                emptyList()
            }

        private companion object {
            const val INGREDIENTS_FIELD = "recipeIngredient"
        }
    }
