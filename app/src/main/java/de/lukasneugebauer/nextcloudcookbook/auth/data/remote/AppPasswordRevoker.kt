package de.lukasneugebauer.nextcloudcookbook.auth.data.remote

import de.lukasneugebauer.nextcloudcookbook.core.domain.model.NcAccount
import de.lukasneugebauer.nextcloudcookbook.core.util.IoDispatcher
import de.lukasneugebauer.nextcloudcookbook.core.util.OkHttpClientProvider
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import okhttp3.Credentials
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.Request
import java.io.IOException
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.text.Charsets.UTF_8

/**
 * Asks the Nextcloud server to delete the app password the sign-in page created for this app.
 *
 * Without it, signing out only forgets the password on the phone: it stays valid on the server,
 * in Settings → Security → Devices & sessions.
 */
@Singleton
class AppPasswordRevoker
    @Inject
    constructor(
        private val clientProvider: OkHttpClientProvider,
        @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
    ) {
        /** Best effort: returns false without a network, and never throws. */
        suspend fun revoke(account: NcAccount): Boolean =
            withContext(ioDispatcher) {
                val url = revocationUrl(account.url)?.toHttpUrlOrNull() ?: return@withContext false
                val request =
                    Request
                        .Builder()
                        .url(url)
                        .header("Authorization", Credentials.basic(account.username, account.token, UTF_8))
                        .header("OCS-APIRequest", "true")
                        .delete()
                        .build()
                val client =
                    clientProvider
                        .getCurrentClient()
                        .newBuilder()
                        .callTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
                        .build()
                try {
                    client.newCall(request).execute().use { it.isSuccessful }
                } catch (e: IOException) {
                    false
                }
            }

        companion object {
            private const val TIMEOUT_SECONDS = 10L
            private const val PATH = "ocs/v2.php/core/apppassword"

            /** Where the app password is deleted, or null when [serverUrl] is not an https address. */
            fun revocationUrl(serverUrl: String): String? {
                val base = serverUrl.trim().trimEnd('/')
                if (!base.startsWith("https://", ignoreCase = true) || base.length <= "https://".length) return null
                return "$base/$PATH"
            }
        }
    }
