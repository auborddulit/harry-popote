package de.lukasneugebauer.nextcloudcookbook.core.data

import de.lukasneugebauer.nextcloudcookbook.core.domain.model.NcAccount
import de.lukasneugebauer.nextcloudcookbook.core.util.Constants.API_ENDPOINT
import de.lukasneugebauer.nextcloudcookbook.core.util.IoDispatcher
import io.github.auborddulit.kit.ErreurConnexion
import io.github.auborddulit.kit.nextcloud.Adresse
import io.github.auborddulit.kit.nextcloud.Coffre
import io.github.auborddulit.kit.nextcloud.EchecConnexion
import io.github.auborddulit.kit.nextcloud.FluxConnexion
import io.github.auborddulit.kit.nextcloud.Http
import io.github.auborddulit.kit.nextcloud.Identifiants
import io.github.auborddulit.kit.nextcloud.PiloteConnexion
import io.github.auborddulit.kit.nextcloud.Requete
import io.github.auborddulit.kit.nextcloud.authBasic
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

/** Erases what the phone keeps of the previous account, before another one comes in. */
fun interface AccountDataEraser {
    suspend fun erase()
}

/**
 * The signed-in account, for as long as the app lives. Signing in is the job of the graphics kit
 * ([connector]): the account is kept encrypted in its safe ([Coffre]). This class only adds what
 * belongs to the recipes: the check that Cookbook is on the server, the account of older versions
 * of the app, and the server refusing the account.
 */
@Singleton
class AccountSession
    @Inject
    constructor(
        private val safe: Coffre,
        private val http: Http,
        private val legacyAccount: LegacyAccount,
        private val eraser: AccountDataEraser,
        private val scope: CoroutineScope,
        @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
    ) {
        private val connectorState = MutableStateFlow<PiloteConnexion?>(null)

        /** The sign-in of the kit; null for an instant when the app opens, while the account is read. */
        val connector: StateFlow<PiloteConnexion?> = connectorState.asStateFlow()

        /** The account, or null when nobody is signed in. Says nothing until the account is read. */
        val accountFlow: Flow<NcAccount?> =
            flow {
                emitAll(connector.filterNotNull().first().comptes)
            }.map { accounts -> accounts.firstOrNull()?.toNcAccount() }

        private val refusedAccount = MutableStateFlow<NcAccount?>(null)

        /** True when the server no longer accepts the account: the app password was removed there. */
        val isRefused: Flow<Boolean> =
            combine(accountFlow, refusedAccount) { account, refused ->
                account != null && account == refused
            }.distinctUntilChanged()

        init {
            scope.launch {
                connectorState.value =
                    withContext(ioDispatcher) {
                        importLegacyAccount()
                        createConnector()
                    }
            }
        }

        /**
         * Moves the account of an older version into the safe, once: the user stays signed in. The
         * old copy is only erased the next time the app opens, when the safe was read again.
         */
        private suspend fun importLegacyAccount() {
            if (safe.compte() != null) {
                legacyAccount.forget()
                return
            }
            val account = legacyAccount.read() ?: return
            val server = Adresse.normaliser(account.url) ?: return
            safe.garderCompte(Identifiants(server, account.username, account.token), seul = true)
        }

        private fun createConnector() =
            PiloteConnexion(
                coffre = safe,
                http = http,
                portee = scope,
                unSeulCompte = true,
                verifier = ::checkCookbook,
                avantDeGarder = { _, isKnown -> if (!isKnown) eraser.erase() },
                io = ioDispatcher,
            )

        /**
         * Refuses a server without the Cookbook app. Cookbook only announces itself since the end
         * of 2025: an older one is asked for its version.
         */
        private fun checkCookbook(
            connection: FluxConnexion,
            account: Identifiants,
        ) {
            if (connection.capacites(account).has("cookbook")) return
            val request =
                Requete(
                    methode = "GET",
                    url = "${account.serveur}/$API_ENDPOINT/version",
                    entetes =
                        mapOf(
                            "Accept" to "application/json",
                            "Authorization" to authBasic(account.utilisateur, account.motDePasse),
                        ),
                )
            val code =
                try {
                    http.executer(request).code
                } catch (e: IOException) {
                    throw EchecConnexion(ErreurConnexion.INTROUVABLE, e)
                }
            if (code != HTTP_OK) throw EchecConnexion(ErreurConnexion.APP_ABSENTE)
        }

        /** What the server answered to a request made with [account]. */
        fun onServerAnswer(
            account: NcAccount,
            isRefused: Boolean,
        ) {
            if (isRefused) {
                refusedAccount.value = account
            } else {
                refusedAccount.compareAndSet(account, null)
            }
        }

        /** Signs in again to the same account, after the server refused it. Nothing is erased. */
        fun signInAgain() {
            val connector = connector.value ?: return
            connector.compte?.let { connector.demarrer(it.serveur) }
        }

        /** Forgets the account at once; the kit then asks the server to delete the app password. */
        fun signOut() {
            val connector = connector.value ?: return
            connector.annuler()
            connector.compte?.let { connector.deconnecter(it) }
        }

        private companion object {
            const val HTTP_OK = 200
        }
    }

/** The rest of the app expects the address to end with a slash. */
private fun Identifiants.toNcAccount() = NcAccount(name = "", username = utilisateur, token = motDePasse, url = "$serveur/")
