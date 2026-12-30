package de.lukasneugebauer.nextcloudcookbook.core.domain.usecase

import de.lukasneugebauer.nextcloudcookbook.auth.data.remote.AppPasswordRevoker
import de.lukasneugebauer.nextcloudcookbook.core.data.PreferencesManager
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Signs out: asks the server to delete the app password (best effort: without a network it stays
 * on the server, where the user can remove it in Settings → Security), then forgets the account.
 */
@Singleton
class ClearPreferencesUseCase
    @Inject
    constructor(
        private val preferencesManager: PreferencesManager,
        private val appPasswordRevoker: AppPasswordRevoker,
    ) {
        suspend operator fun invoke() {
            val account =
                preferencesManager.preferencesFlow
                    .first()
                    .ncAccount
            if (account.url.isNotBlank() && account.username.isNotBlank() && account.token.isNotBlank()) {
                appPasswordRevoker.revoke(account)
            }
            preferencesManager.clearPreferences()
        }
    }
