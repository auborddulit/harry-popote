package de.lukasneugebauer.nextcloudcookbook.core.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import de.lukasneugebauer.nextcloudcookbook.core.domain.model.NcAccount
import io.github.auborddulit.kit.code.Chiffre
import kotlinx.coroutines.flow.first
import timber.log.Timber
import java.io.IOException

/** The account as the app kept it before the sign-in of the graphics kit. */
interface LegacyAccount {
    /** The old account, or null when there is none or when it can no longer be read. */
    suspend fun read(): NcAccount?

    suspend fun forget()
}

/** The old account in the preferences, its app password encrypted by [cipher]. */
class DataStoreLegacyAccount(
    private val context: Context,
    private val cipher: Chiffre,
) : LegacyAccount {
    override suspend fun read(): NcAccount? =
        try {
            val preferences = context.dataStore54.data.first()
            val token =
                preferences[TOKEN_ENCRYPTED]?.let { cipher.dechiffrer(it) }
                    // Even older versions kept it in clear.
                    ?: preferences[TOKEN]
            NcAccount(
                name = "",
                username = preferences[USERNAME].orEmpty(),
                token = token.orEmpty(),
                url = preferences[URL].orEmpty(),
            ).takeIf { it.username.isNotBlank() && it.token.isNotBlank() && it.url.isNotBlank() }
        } catch (e: IOException) {
            Timber.e(e)
            null
        }

    override suspend fun forget() {
        try {
            context.dataStore54.edit { preferences ->
                KEYS.forEach { preferences.remove(it) }
            }
        } catch (e: IOException) {
            // Tried again the next time the app opens.
            Timber.e(e)
        }
    }

    private companion object {
        val NAME = stringPreferencesKey("nc_name")
        val USERNAME = stringPreferencesKey("nc_username")
        val TOKEN = stringPreferencesKey("nc_token")
        val TOKEN_ENCRYPTED = stringPreferencesKey("nc_token_encrypted")
        val URL = stringPreferencesKey("nc_url")
        val KEYS = listOf(NAME, USERNAME, TOKEN, TOKEN_ENCRYPTED, URL)
    }
}
