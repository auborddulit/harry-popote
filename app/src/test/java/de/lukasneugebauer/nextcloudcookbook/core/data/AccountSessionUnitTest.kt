package de.lukasneugebauer.nextcloudcookbook.core.data

import de.lukasneugebauer.nextcloudcookbook.core.domain.model.NcAccount
import io.github.auborddulit.kit.ErreurConnexion
import io.github.auborddulit.kit.EtatConnexion
import io.github.auborddulit.kit.code.Chiffre
import io.github.auborddulit.kit.code.Rangement
import io.github.auborddulit.kit.nextcloud.Coffre
import io.github.auborddulit.kit.nextcloud.Http
import io.github.auborddulit.kit.nextcloud.Reponse
import io.github.auborddulit.kit.nextcloud.Requete
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Signing in with the graphics kit, and moving the account of older versions into its safe. */
@OptIn(ExperimentalCoroutinesApi::class)
class AccountSessionUnitTest {
    private val drawer = FakeDrawer()
    private val server = FakeServer()
    private val legacy = FakeLegacyAccount()
    private var erasures = 0

    @Test
    fun legacyAccount_isMovedAndUserStaysSignedIn() =
        runTest {
            legacy.account = OLD_ACCOUNT

            assertEquals(OLD_ACCOUNT, openApp().accountFlow.first())
            // Nothing is asked to the server, nothing is erased.
            assertEquals(emptyList<String>(), server.requests)
            assertEquals(0, erasures)
            // The old copy waits until the safe was read again.
            assertNotNull(legacy.account)
        }

    @Test
    fun legacyAccount_isForgottenTheNextTime() =
        runTest {
            legacy.account = OLD_ACCOUNT
            openApp().accountFlow.first()

            assertEquals(OLD_ACCOUNT, openApp().accountFlow.first())
            assertNull(legacy.account)
            assertEquals(OLD_ACCOUNT, openApp().accountFlow.first())
        }

    @Test
    fun legacyAccount_isKeptWhenThePhoneCannotEncrypt() =
        runTest {
            legacy.account = OLD_ACCOUNT
            drawer.canEncrypt = false

            assertEquals(OLD_ACCOUNT, openApp().accountFlow.first())
            assertEquals(OLD_ACCOUNT, openApp().accountFlow.first())
            assertTrue(drawer.values.isEmpty())
        }

    @Test
    fun noAccount_isSignedOut() =
        runTest {
            assertNull(openApp().accountFlow.first())
        }

    @Test
    fun signIn_withCookbookOnTheServer_keepsTheAccount() =
        runTest {
            val session = openApp()
            signIn(session)

            assertEquals(NEW_ACCOUNT, session.accountFlow.first())
            assertEquals(1, erasures)
        }

    @Test
    fun signIn_withOlderCookbook_isAccepted() =
        runTest {
            server.capabilities = "{}"
            val session = openApp()
            signIn(session)

            assertEquals(NEW_ACCOUNT, session.accountFlow.first())
            assertTrue(server.requests.any { it.endsWith("/index.php/apps/cookbook/api/version") })
        }

    @Test
    fun signIn_withoutCookbook_isRefused() =
        runTest {
            server.capabilities = "{}"
            server.versionCode = 404
            val session = openApp()
            signIn(session)

            assertNull(session.accountFlow.first())
            assertEquals(
                EtatConnexion.Saisie(ErreurConnexion.APP_ABSENTE),
                session.connector.value
                    ?.etat
                    ?.value,
            )
            assertEquals(0, erasures)
        }

    @Test
    fun refusedAccount_isToldUntilTheServerAcceptsIt() =
        runTest {
            legacy.account = OLD_ACCOUNT
            val session = openApp()
            assertFalse(session.isRefused.first())

            // An answer to an account that is no longer the current one does not count.
            session.onServerAnswer(NEW_ACCOUNT, isRefused = true)
            assertFalse(session.isRefused.first())

            session.onServerAnswer(OLD_ACCOUNT, isRefused = true)
            assertTrue(session.isRefused.first())

            session.onServerAnswer(OLD_ACCOUNT, isRefused = false)
            assertFalse(session.isRefused.first())
        }

    @Test
    fun signInAgain_toTheSameAccount_erasesNothing() =
        runTest {
            legacy.account = NEW_ACCOUNT.copy(token = "removed on the server")
            val session = openApp()
            session.onServerAnswer(session.accountFlow.first()!!, isRefused = true)

            session.signInAgain()
            letTimePass()

            assertEquals(NEW_ACCOUNT, session.accountFlow.first())
            assertFalse(session.isRefused.first())
            assertEquals(0, erasures)
        }

    @Test
    fun signOut_forgetsTheAccountAndRevokesItsPassword() =
        runTest {
            legacy.account = OLD_ACCOUNT
            val session = openApp()
            session.signOut()
            letTimePass()

            assertNull(session.accountFlow.first())
            assertTrue(server.requests.contains("DELETE https://cloud.example.tld/nc/ocs/v2.php/core/apppassword"))
        }

    private fun TestScope.openApp(): AccountSession {
        val dispatcher = StandardTestDispatcher(testScheduler)
        val session =
            AccountSession(
                safe = Coffre(drawer, FakeCipher(drawer)),
                http = server,
                legacyAccount = legacy,
                eraser = { erasures++ },
                scope = backgroundScope,
                ioDispatcher = dispatcher,
            )
        testScheduler.runCurrent()
        return session
    }

    private fun TestScope.signIn(session: AccountSession) {
        session.connector.value!!.demarrer("cloud.example.org")
        letTimePass()
    }

    /** The session lives in the background scope, which "advanceUntilIdle" does not wait for. */
    private fun TestScope.letTimePass() {
        repeat(10) {
            testScheduler.advanceTimeBy(3_000)
            testScheduler.runCurrent()
        }
    }

    private class FakeDrawer : Rangement {
        val values = mutableMapOf<String, String>()
        var canEncrypt = true

        override fun lire(cle: String): String? = values[cle]

        override fun ecrire(
            cle: String,
            valeur: String?,
        ) {
            if (valeur == null) values.remove(cle) else values[cle] = valeur
        }
    }

    private class FakeCipher(
        private val drawer: FakeDrawer,
    ) : Chiffre {
        override fun chiffrer(
            clair: String,
            nom: String,
        ): String? = if (drawer.canEncrypt) clair.reversed() else null

        override fun dechiffrer(
            chiffre: String,
            nom: String,
        ): String = chiffre.reversed()
    }

    private class FakeLegacyAccount : LegacyAccount {
        var account: NcAccount? = null

        override suspend fun read(): NcAccount? = account

        override suspend fun forget() {
            account = null
        }
    }

    private class FakeServer : Http {
        val requests = mutableListOf<String>()
        var capabilities = """{"cookbook":{"version":[0,11,5]}}"""
        var versionCode = 200

        override fun executer(requete: Requete): Reponse {
            requests += "${requete.methode} ${requete.url}"
            val path = requete.url
            return when {
                path.endsWith("/index.php/login/v2") ->
                    answer("""{"poll":{"token":"t","endpoint":"$SERVER/login/v2/poll"},"login":"$SERVER/login/v2/flow/x"}""")
                path.endsWith("/login/v2/poll") ->
                    answer("""{"server":"$SERVER","loginName":"harry","appPassword":"new"}""")
                path.contains("/cloud/capabilities") ->
                    answer("""{"ocs":{"data":{"capabilities":$capabilities}}}""")
                path.endsWith("/apps/cookbook/api/version") -> Reponse(versionCode, emptyMap(), "{}")
                else -> answer("{}")
            }
        }

        private fun answer(body: String) = Reponse(200, emptyMap(), body)
    }

    private companion object {
        const val SERVER = "https://cloud.example.org"
        val OLD_ACCOUNT = NcAccount(name = "", username = "ron", token = "old", url = "https://cloud.example.tld/nc/")
        val NEW_ACCOUNT = NcAccount(name = "", username = "harry", token = "new", url = "$SERVER/")
    }
}
