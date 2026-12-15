package de.lukasneugebauer.nextcloudcookbook.shopping.data

import android.content.Context
import androidx.core.content.edit
import com.google.gson.Gson
import com.google.gson.JsonSyntaxException
import com.google.gson.annotations.SerializedName
import dagger.hilt.android.qualifiers.ApplicationContext
import de.lukasneugebauer.nextcloudcookbook.shopping.domain.ShoppingRecipe
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

/** What is in the shopping list: the recipes with their servings, and the lines already ticked. */
data class ShoppingListContent(
    val recipes: List<ShoppingRecipe> = emptyList(),
    /** Keys of the lines in the basket, see [de.lukasneugebauer.nextcloudcookbook.shopping.domain.ShoppingItem.key]. */
    val checkedKeys: Set<String> = emptySet(),
)

/**
 * The shopping list, kept only on this phone, in its own file that a logout does not clear.
 */
@Singleton
class ShoppingListStore
    @Inject
    constructor(
        @ApplicationContext context: Context,
    ) {
        private val sharedPreferences = context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)
        private val gson = Gson()

        private val state = MutableStateFlow(read())
        val contentFlow: StateFlow<ShoppingListContent> = state.asStateFlow()

        fun contains(recipeId: String): Boolean = state.value.recipes.any { it.id == recipeId }

        /** Adds the recipe, or updates it (servings, ingredients) when it is already there. */
        fun putRecipe(recipe: ShoppingRecipe) =
            change { content ->
                val index = content.recipes.indexOfFirst { it.id == recipe.id }
                val recipes =
                    if (index < 0) {
                        content.recipes + recipe
                    } else {
                        content.recipes.toMutableList().also { it[index] = recipe }
                    }
                content.copy(recipes = recipes)
            }

        fun removeRecipe(recipeId: String) = change { content -> content.copy(recipes = content.recipes.filter { it.id != recipeId }) }

        fun setYield(
            recipeId: String,
            chosenYield: Int,
        ) = change { content ->
            content.copy(
                recipes = content.recipes.map { if (it.id == recipeId) it.copy(chosenYield = chosenYield.coerceAtLeast(1)) else it },
            )
        }

        fun setChecked(
            key: String,
            checked: Boolean,
        ) = change { content ->
            content.copy(checkedKeys = if (checked) content.checkedKeys + key else content.checkedKeys - key)
        }

        fun clear() = change { ShoppingListContent() }

        private fun change(transform: (ShoppingListContent) -> ShoppingListContent) {
            state.update(transform)
            sharedPreferences.edit { putString(CONTENT_KEY, gson.toJson(StoredContent.from(state.value))) }
        }

        private fun read(): ShoppingListContent =
            try {
                sharedPreferences
                    .getString(CONTENT_KEY, null)
                    ?.let { gson.fromJson(it, StoredContent::class.java) }
                    ?.toContent()
                    ?: ShoppingListContent()
            } catch (e: JsonSyntaxException) {
                Timber.w(e, "Unreadable shopping list")
                ShoppingListContent()
            }

        /** Saved shape; Gson may leave fields null when the file is older or damaged. */
        private data class StoredContent(
            @SerializedName("recipes") val recipes: List<StoredRecipe>?,
            @SerializedName("checkedKeys") val checkedKeys: List<String>?,
        ) {
            fun toContent() =
                ShoppingListContent(
                    recipes =
                        recipes.orEmpty().mapNotNull { stored ->
                            ShoppingRecipe(
                                id = stored.id ?: return@mapNotNull null,
                                name = stored.name.orEmpty(),
                                originalYield = stored.originalYield ?: 0,
                                chosenYield = stored.chosenYield ?: 0,
                                ingredients = stored.ingredients.orEmpty(),
                            )
                        },
                    checkedKeys = checkedKeys.orEmpty().toSet(),
                )

            companion object {
                fun from(content: ShoppingListContent) =
                    StoredContent(
                        recipes =
                            content.recipes.map {
                                StoredRecipe(it.id, it.name, it.originalYield, it.chosenYield, it.ingredients)
                            },
                        checkedKeys = content.checkedKeys.toList(),
                    )
            }
        }

        // Named explicitly: the release build renames fields, and the saved list must stay readable.
        private data class StoredRecipe(
            @SerializedName("id") val id: String?,
            @SerializedName("name") val name: String?,
            @SerializedName("originalYield") val originalYield: Int?,
            @SerializedName("chosenYield") val chosenYield: Int?,
            @SerializedName("ingredients") val ingredients: List<String>?,
        )

        private companion object {
            const val FILE_NAME = "shopping_list"
            const val CONTENT_KEY = "content"
        }
    }
