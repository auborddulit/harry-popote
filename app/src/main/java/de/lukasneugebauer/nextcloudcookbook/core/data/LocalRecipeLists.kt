package de.lukasneugebauer.nextcloudcookbook.core.data

import android.content.Context
import androidx.core.content.edit
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Lists of recipes kept only on this phone: the favorites and the recipes opened lately.
 * Nextcloud Cookbook has no such lists, so they are not shared with other devices.
 *
 * Stored in their own file, which a logout does not clear: coming back to the same account
 * finds them again. Recipes that no longer exist are simply not shown.
 */
@Singleton
class LocalRecipeLists
    @Inject
    constructor(
        @ApplicationContext context: Context,
    ) {
        private val sharedPreferences = context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)

        private val favoritesState = MutableStateFlow(read(FAVORITES_KEY))

        /** Ids of the favorite recipes, the last added first. */
        val favoritesFlow: StateFlow<List<String>> = favoritesState.asStateFlow()

        private val recentsState = MutableStateFlow(read(RECENTS_KEY))

        /** Ids of the recipes opened lately, the last opened first. */
        val recentsFlow: StateFlow<List<String>> = recentsState.asStateFlow()

        fun setFavorite(
            id: String,
            isFavorite: Boolean,
        ) {
            val others = favoritesState.value.filter { it != id }
            val favorites = if (isFavorite) listOf(id) + others else others
            write(FAVORITES_KEY, favorites)
            favoritesState.value = favorites
        }

        fun addRecent(id: String) {
            val recents = (listOf(id) + recentsState.value.filter { it != id }).take(MAX_RECENTS)
            write(RECENTS_KEY, recents)
            recentsState.value = recents
        }

        private fun read(key: String): List<String> =
            sharedPreferences
                .getString(key, null)
                ?.split(SEPARATOR)
                ?.filter { it.isNotBlank() }
                .orEmpty()

        private fun write(
            key: String,
            ids: List<String>,
        ) {
            sharedPreferences.edit { putString(key, ids.joinToString(SEPARATOR)) }
        }

        private companion object {
            const val FILE_NAME = "local_recipe_lists"
            const val FAVORITES_KEY = "favorites"
            const val RECENTS_KEY = "recents"
            const val SEPARATOR = ","
            const val MAX_RECENTS = 12
        }
    }
