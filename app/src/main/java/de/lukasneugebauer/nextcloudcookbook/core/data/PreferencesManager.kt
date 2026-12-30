package de.lukasneugebauer.nextcloudcookbook.core.data

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import androidx.datastore.core.DataMigration
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import de.lukasneugebauer.nextcloudcookbook.core.domain.model.NcAccount
import de.lukasneugebauer.nextcloudcookbook.core.domain.model.RecipeOfTheDay
import de.lukasneugebauer.nextcloudcookbook.core.util.Constants.DEFAULT_RECIPE_IMAGE_UPLOAD_FOLDER
import de.lukasneugebauer.nextcloudcookbook.core.util.Constants.DEFAULT_RECIPE_OF_THE_DAY_ID
import de.lukasneugebauer.nextcloudcookbook.core.util.Constants.IS_SHOW_INGREDIENT_SYNTAX_INDICATOR_DEFAULT
import de.lukasneugebauer.nextcloudcookbook.settings.util.AppearanceMigration
import de.lukasneugebauer.nextcloudcookbook.settings.util.SettingsConstants.ACCENT_COLOR_KEY
import de.lukasneugebauer.nextcloudcookbook.settings.util.SettingsConstants.STAY_AWAKE_DEFAULT
import de.lukasneugebauer.nextcloudcookbook.settings.util.SettingsConstants.STAY_AWAKE_KEY
import de.lukasneugebauer.nextcloudcookbook.settings.util.SettingsConstants.THEME_MODE_KEY
import io.github.auborddulit.kit.Accent
import io.github.auborddulit.kit.ModeTheme
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import timber.log.Timber
import java.io.IOException
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneOffset
import javax.inject.Inject
import javax.inject.Singleton

@Deprecated(
    message = "Old datastore",
    replaceWith = ReplaceWith("context.dataStore54"),
)
val Context.dataStore by preferencesDataStore(name = "app")
val Context.dataStore54 by preferencesDataStore(
    name = "app_54",
    produceMigrations = { context ->
        listOf(
            object : DataMigration<Preferences> {
                override suspend fun cleanUp() {
                    context.dataStore.edit { it.clear() }
                }

                override suspend fun migrate(currentData: Preferences): Preferences {
                    val oldData =
                        context.dataStore.data
                            .first()
                            .asMap()
                    val currentMutablePrefs = currentData.toMutablePreferences()

                    oldData.forEach { (key, value) ->
                        when (value) {
                            is String -> currentMutablePrefs[stringPreferencesKey(key.name)] = value
                            is Int -> {
                                if (key.name == "recipe_of_the_day_id") {
                                    currentMutablePrefs[stringPreferencesKey(key.name)] = value.toString()
                                } else {
                                    currentMutablePrefs[intPreferencesKey(key.name)] = value
                                }
                            }
                            is Long -> currentMutablePrefs[longPreferencesKey(key.name)] = value
                        }
                    }

                    return currentMutablePrefs.toPreferences()
                }

                override suspend fun shouldMigrate(currentData: Preferences) = true
            },
        )
    },
)

@Singleton
class PreferencesManager
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
        private val sharedPreferences: SharedPreferences,
        private val secretCipher: SecretCipher,
    ) {
        private object PreferencesKeys {
            val NC_NAME = stringPreferencesKey("nc_name")
            val NC_USERNAME = stringPreferencesKey("nc_username")

            /** The app password in clear, as older versions kept it. Only read, to encrypt it once. */
            val NC_TOKEN = stringPreferencesKey("nc_token")

            /** The app password, encrypted by [secretCipher]. */
            val NC_TOKEN_ENCRYPTED = stringPreferencesKey("nc_token_encrypted")
            val NC_URL = stringPreferencesKey("nc_url")
            val RECIPE_IMAGE_UPLOAD_FOLDER = stringPreferencesKey("recipe_image_upload_folder")
            val RECIPE_OF_THE_DAY_ID = stringPreferencesKey("recipe_of_the_day_id")
            val RECIPE_OF_THE_DAY_UPDATED_AT = longPreferencesKey("recipe_of_the_day_updated_at")
            val IS_SHOW_INGREDIENT_SYNTAX_INDICATOR = booleanPreferencesKey("is_show_ingredient_syntax_indicator")
        }

        /**
         * The app password when the phone could not encrypt it (very rare): it is then written
         * nowhere, and the user signs in again the next time the app opens.
         */
        private val tokenInMemory = MutableStateFlow<String?>(null)

        /** The last encrypted text read and what it holds, so that it is not decrypted again and again. */
        @Volatile
        private var lastDecrypted: Pair<String, String?>? = null

        private fun decrypt(stored: String): String? {
            lastDecrypted?.let { (text, plain) -> if (text == stored) return plain }
            return secretCipher.decrypt(stored).also { lastDecrypted = stored to it }
        }

        /** An unreadable app password (lost key) gives an empty one: the user has to sign in again. */
        private fun readToken(
            preferences: Preferences,
            inMemory: String?,
        ): String {
            val encrypted = preferences[PreferencesKeys.NC_TOKEN_ENCRYPTED]
            return when {
                inMemory != null -> inMemory
                encrypted != null -> decrypt(encrypted) ?: ""
                else -> preferences[PreferencesKeys.NC_TOKEN] ?: ""
            }
        }

        val preferencesFlow =
            context.dataStore54.data
                .catch { exception ->
                    if (exception is IOException) {
                        Timber.e(exception)
                        emit(emptyPreferences())
                    } else {
                        throw exception
                    }
                }.combine(tokenInMemory) { preferences, inMemory ->
                    val isShowIngredientSyntaxIndicator =
                        preferences[PreferencesKeys.IS_SHOW_INGREDIENT_SYNTAX_INDICATOR]
                            ?: IS_SHOW_INGREDIENT_SYNTAX_INDICATOR_DEFAULT
                    val ncName = preferences[PreferencesKeys.NC_NAME] ?: ""
                    val ncUsername = preferences[PreferencesKeys.NC_USERNAME] ?: ""
                    val ncToken = readToken(preferences, inMemory)
                    val ncUrl = preferences[PreferencesKeys.NC_URL] ?: ""
                    val recipeOfTheDayId = preferences[PreferencesKeys.RECIPE_OF_THE_DAY_ID] ?: DEFAULT_RECIPE_OF_THE_DAY_ID
                    val recipeOfTheDayUpdatedAt =
                        preferences[PreferencesKeys.RECIPE_OF_THE_DAY_UPDATED_AT] ?: 0
                    val recipeImageUploadFolder =
                        preferences[PreferencesKeys.RECIPE_IMAGE_UPLOAD_FOLDER]
                            ?: DEFAULT_RECIPE_IMAGE_UPLOAD_FOLDER

                    de.lukasneugebauer.nextcloudcookbook.core.domain.model.Preferences(
                        isShowIngredientSyntaxIndicator = isShowIngredientSyntaxIndicator,
                        ncAccount =
                            NcAccount(
                                name = ncName,
                                username = ncUsername,
                                token = ncToken,
                                url = ncUrl,
                            ),
                        recipeOfTheDay =
                            RecipeOfTheDay(
                                id = recipeOfTheDayId,
                                updatedAt =
                                    LocalDateTime.ofInstant(
                                        Instant.ofEpochSecond(
                                            recipeOfTheDayUpdatedAt,
                                        ),
                                        ZoneOffset.UTC,
                                    ),
                            ),
                        recipeImageUploadFolder = recipeImageUploadFolder,
                    )
                }

        // Kept in SharedPreferences (not DataStore) so that the choice survives a logout.
        // Old values (before the graphics kit) are turned into the kit's choices and saved again.
        private val accentState = MutableStateFlow(readAndMigrate(ACCENT_COLOR_KEY, AppearanceMigration::accent) { it.cle })
        val accentFlow: StateFlow<Accent> = accentState.asStateFlow()

        fun setAccent(accent: Accent) {
            sharedPreferences.edit { putString(ACCENT_COLOR_KEY, accent.cle) }
            accentState.value = accent
        }

        private val modeThemeState = MutableStateFlow(readAndMigrate(THEME_MODE_KEY, AppearanceMigration::mode) { it.cle })
        val modeThemeFlow: StateFlow<ModeTheme> = modeThemeState.asStateFlow()

        fun setModeTheme(modeTheme: ModeTheme) {
            sharedPreferences.edit { putString(THEME_MODE_KEY, modeTheme.cle) }
            modeThemeState.value = modeTheme
        }

        private fun <T> readAndMigrate(
            key: String,
            convert: (String?) -> T,
            keyOf: (T) -> String,
        ): T {
            val saved = sharedPreferences.getString(key, null)
            val value = convert(saved)
            if (saved != null && saved != keyOf(value)) {
                sharedPreferences.edit { putString(key, keyOf(value)) }
            }
            return value
        }

        fun getStayAwake(): Boolean = sharedPreferences.getBoolean(STAY_AWAKE_KEY, STAY_AWAKE_DEFAULT)

        fun setStayAwake(isStayAwake: Boolean) {
            sharedPreferences.edit { putBoolean(STAY_AWAKE_KEY, isStayAwake) }
        }

        suspend fun updateShowIngredientSyntaxIndicator(isShowRecipeSyntaxIndicator: Boolean) {
            context.dataStore54.edit { preferences ->
                preferences[PreferencesKeys.IS_SHOW_INGREDIENT_SYNTAX_INDICATOR] = isShowRecipeSyntaxIndicator
            }
        }

        /** The app password is only ever written encrypted. */
        suspend fun updateNextcloudAccount(ncAccount: NcAccount) {
            val encrypted = secretCipher.encrypt(ncAccount.token)
            tokenInMemory.value = ncAccount.token
            context.dataStore54.edit { preferences ->
                preferences[PreferencesKeys.NC_NAME] = ncAccount.name
                preferences[PreferencesKeys.NC_USERNAME] = ncAccount.username
                preferences[PreferencesKeys.NC_URL] = ncAccount.url
                preferences.remove(PreferencesKeys.NC_TOKEN)
                if (encrypted != null) {
                    preferences[PreferencesKeys.NC_TOKEN_ENCRYPTED] = encrypted
                } else {
                    preferences.remove(PreferencesKeys.NC_TOKEN_ENCRYPTED)
                }
            }
            if (encrypted != null) tokenInMemory.value = null
        }

        /**
         * Encrypts the app password that an older version of the app kept in clear, once, when the
         * app opens. The user stays signed in.
         */
        suspend fun encryptStoredToken() {
            context.dataStore54.edit { preferences ->
                val plain = preferences[PreferencesKeys.NC_TOKEN] ?: return@edit
                val encrypted = if (plain.isEmpty()) null else secretCipher.encrypt(plain)
                if (encrypted != null) {
                    preferences[PreferencesKeys.NC_TOKEN_ENCRYPTED] = encrypted
                } else if (plain.isNotEmpty()) {
                    tokenInMemory.value = plain
                }
                preferences.remove(PreferencesKeys.NC_TOKEN)
            }
        }

        suspend fun updateRecipeOfTheDay(recipeOfTheDay: RecipeOfTheDay) =
            context.dataStore54.edit { preferences ->
                preferences[PreferencesKeys.RECIPE_OF_THE_DAY_ID] = recipeOfTheDay.id
                preferences[PreferencesKeys.RECIPE_OF_THE_DAY_UPDATED_AT] =
                    recipeOfTheDay.updatedAt.toEpochSecond(ZoneOffset.UTC)
            }

        suspend fun updateRecipeImageUploadFolder(recipeImageUploadFolder: String) =
            context.dataStore54.edit { preferences ->
                preferences[PreferencesKeys.RECIPE_IMAGE_UPLOAD_FOLDER] = recipeImageUploadFolder
            }

        suspend fun clearPreferences() {
            tokenInMemory.value = null
            lastDecrypted = null
            context.dataStore54.edit { it.clear() }
            sharedPreferences.edit { clear() }
        }
    }
