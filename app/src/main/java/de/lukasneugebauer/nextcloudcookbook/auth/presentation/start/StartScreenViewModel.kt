package de.lukasneugebauer.nextcloudcookbook.auth.presentation.start

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import de.lukasneugebauer.nextcloudcookbook.core.data.AccountSession
import de.lukasneugebauer.nextcloudcookbook.core.data.api.NcCookbookApiProvider
import io.github.auborddulit.kit.EtatConnexion
import io.github.auborddulit.kit.nextcloud.PiloteConnexion
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

@HiltViewModel
class StartScreenViewModel
    @Inject
    constructor(
        private val session: AccountSession,
        private val apiProvider: NcCookbookApiProvider,
    ) : ViewModel() {
        val connector: StateFlow<PiloteConnexion?> = session.connector

        private val signInState: Flow<EtatConnexion> =
            flow {
                emitAll(
                    session.connector
                        .filterNotNull()
                        .first()
                        .etat,
                )
            }

        /** Waits until the user is signed in and the recipes can be asked for. */
        suspend fun awaitSignedIn() {
            combine(session.accountFlow, apiProvider.apiFlow) { account, api ->
                account != null && api != null
            }.first { it }
        }

        /** Waits until the server accepts the account again, with no sign-in under way. */
        suspend fun awaitSignedInAgain() {
            combine(session.isRefused, signInState) { isRefused, state ->
                !isRefused && state == EtatConnexion.Saisie()
            }.first { it }
        }
    }
