package de.lukasneugebauer.nextcloudcookbook.settings.presentation.about

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.mikepenz.aboutlibraries.ui.compose.android.produceLibraries
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.generated.destinations.WhatsNewScreenDestination
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import de.lukasneugebauer.nextcloudcookbook.BuildConfig
import de.lukasneugebauer.nextcloudcookbook.R
import de.lukasneugebauer.nextcloudcookbook.core.presentation.MainGraph
import de.lukasneugebauer.nextcloudcookbook.core.presentation.components.HideBottomNavigation
import de.lukasneugebauer.nextcloudcookbook.core.presentation.ui.theme.NextcloudCookbookTheme
import de.lukasneugebauer.nextcloudcookbook.settings.util.SettingsConstants.GITHUB_ISSUES_URL
import de.lukasneugebauer.nextcloudcookbook.settings.util.SettingsConstants.GITHUB_SPONSOR_URL
import de.lukasneugebauer.nextcloudcookbook.settings.util.SettingsConstants.GITHUB_URL
import de.lukasneugebauer.nextcloudcookbook.settings.util.SettingsConstants.LICENSE_URL
import de.lukasneugebauer.nextcloudcookbook.settings.util.SettingsConstants.ORIGINAL_APP_URL
import de.lukasneugebauer.nextcloudcookbook.settings.util.SettingsConstants.PRIVACY_URL
import io.github.auborddulit.kit.Bibliotheque
import io.github.auborddulit.kit.Credit
import io.github.auborddulit.kit.EcranAPropos
import io.github.auborddulit.kit.EnvoiInternet
import io.github.auborddulit.kit.FicheAPropos

/**
 * The "About" screen of the graphics kit (style guide § 8). This file only gives the texts of the app.
 * Opened from the settings and, before signing in, from the start screen.
 */
@Destination<MainGraph>
@Composable
fun AnimatedVisibilityScope.AboutScreen(
    navigator: DestinationsNavigator,
    viewModel: AboutViewModel = hiltViewModel(),
) {
    val serverHost by viewModel.serverHost.collectAsState()
    val collected by produceLibraries(R.raw.aboutlibraries)
    val libraries =
        remember(collected) {
            collected
                ?.libraries
                .orEmpty()
                .map { library ->
                    Bibliotheque(
                        nom = library.name,
                        licence = library.licenses.joinToString { it.name },
                        adresse = library.website?.takeIf { it.startsWith("http") },
                    )
                }.distinctBy { it.nom }
                .sortedBy { it.nom.lowercase() }
        }

    HideBottomNavigation()

    AboutLayout(
        serverHost = serverHost,
        libraries = libraries,
        onBackClick = { navigator.navigateUp() },
        onWhatsNewClick = { navigator.navigate(WhatsNewScreenDestination) },
    )
}

@Composable
private fun AboutLayout(
    serverHost: String?,
    libraries: List<Bibliotheque>,
    onBackClick: () -> Unit,
    onWhatsNewClick: () -> Unit,
) {
    KitScreen {
        EcranAPropos(
            icone = painterResource(id = R.drawable.ic_app_logo),
            debutNom = stringResource(id = R.string.app_name_start),
            finNom = stringResource(id = R.string.app_name_end),
            signature = stringResource(id = R.string.app_signature),
            fiche =
                FicheAPropos(
                    version = BuildConfig.VERSION_NAME,
                    licence = stringResource(id = R.string.about_license_value),
                    codeSource = GITHUB_URL,
                    envois =
                        listOf(
                            EnvoiInternet(
                                vers = stringResource(id = R.string.about_server_title),
                                pourquoi =
                                    stringResource(
                                        id = R.string.about_server_text,
                                        serverHost ?: stringResource(id = R.string.about_server_not_signed_in),
                                    ),
                            ),
                            EnvoiInternet(
                                vers = stringResource(id = R.string.about_image_site_title),
                                pourquoi = stringResource(id = R.string.about_image_site_text),
                            ),
                        ),
                    bibliotheques = libraries,
                    credits = credits(),
                    adresseLicence = LICENSE_URL,
                    confidentialite = PRIVACY_URL,
                    signaler = GITHUB_ISSUES_URL,
                ),
            onRetour = onBackClick,
            onQuoiDeNeuf = onWhatsNewClick,
        )
    }
}

/** The original app, and how to support its author (a link that Google Play does not allow). */
@Composable
private fun credits(): List<Credit> {
    val originalApp =
        Credit(
            nom = stringResource(id = R.string.about_original_app_name),
            detail = stringResource(id = R.string.about_original_app_text),
            adresse = ORIGINAL_APP_URL,
        )
    val support =
        Credit(
            nom = stringResource(id = R.string.about_support_original_author),
            adresse = GITHUB_SPONSOR_URL,
        )
    @Suppress("SimplifyBooleanWithConstants", "KotlinConstantConditions")
    return if (BuildConfig.FLAVOR == "full") listOf(originalApp, support) else listOf(originalApp)
}

@PreviewLightDark
@Composable
private fun AboutLayoutPreview() {
    NextcloudCookbookTheme {
        AboutLayout(
            serverHost = "cuisine.exemple.fr",
            libraries = listOf(Bibliotheque("OkHttp", "Apache 2.0")),
            onBackClick = {},
            onWhatsNewClick = {},
        )
    }
}
