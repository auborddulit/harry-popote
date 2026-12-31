package de.lukasneugebauer.nextcloudcookbook.auth.presentation.start

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.generated.destinations.AboutScreenDestination
import com.ramcosta.composedestinations.generated.destinations.HomeScreenDestination
import com.ramcosta.composedestinations.generated.navgraphs.MainNavGraph
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import de.lukasneugebauer.nextcloudcookbook.R
import de.lukasneugebauer.nextcloudcookbook.core.presentation.MainGraph
import de.lukasneugebauer.nextcloudcookbook.core.presentation.components.HideBottomNavigation
import de.lukasneugebauer.nextcloudcookbook.core.presentation.components.Loader
import io.github.auborddulit.kit.nextcloud.EcranConnexionNextcloud
import io.github.auborddulit.kit.base.R as KitR

/**
 * The sign-in screen of the graphics kit: the address of the Nextcloud server, then its own
 * sign-in page in the browser.
 *
 * @param isSigningInAgain true when the server refused the account: "Cancel" then goes back to the recipes.
 */
@Destination<MainGraph>
@Composable
fun AnimatedVisibilityScope.StartScreen(
    navigator: DestinationsNavigator,
    isSigningInAgain: Boolean = false,
    viewModel: StartScreenViewModel = hiltViewModel(),
) {
    val connector by viewModel.connector.collectAsState()

    HideBottomNavigation()

    // A single long-lived coroutine: it goes on while the browser is in front of the app.
    LaunchedEffect(Unit) {
        if (isSigningInAgain) viewModel.awaitSignedInAgain() else viewModel.awaitSignedIn()
        navigator.navigate(HomeScreenDestination) {
            popUpTo(MainNavGraph)
        }
    }

    Scaffold(containerColor = MaterialTheme.colorScheme.background) { innerPadding ->
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
        ) {
            connector?.let { signIn ->
                val leave: () -> Unit = { navigator.navigateUp() }
                BackHandler(enabled = isSigningInAgain) {
                    signIn.annuler()
                    leave()
                }
                EcranConnexionNextcloud(
                    pilote = signIn,
                    icone = painterResource(R.drawable.ic_app_logo),
                    debutNom = stringResource(R.string.app_name_start),
                    finNom = stringResource(R.string.app_name_end),
                    phrase = stringResource(R.string.login_intro),
                    appServeur = SERVER_APP,
                    signature = stringResource(R.string.app_signature),
                    adresseDeDepart = signIn.compte?.serveur.orEmpty(),
                    onFermer = if (isSigningInAgain) leave else null,
                )
            } ?: Loader()

            if (!isSigningInAgain) {
                IconButton(
                    onClick = { navigator.navigate(AboutScreenDestination) },
                    modifier = Modifier.align(Alignment.TopEnd),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = stringResource(KitR.string.kit_a_propos),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

/** The name of the app expected on the server, the same in every language. */
private const val SERVER_APP = "Cookbook"
