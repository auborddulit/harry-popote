package de.lukasneugebauer.nextcloudcookbook.settings.presentation.about

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.mikepenz.aboutlibraries.ui.compose.android.produceLibraries
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.generated.destinations.LibrariesScreenDestination
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import de.lukasneugebauer.nextcloudcookbook.BuildConfig
import de.lukasneugebauer.nextcloudcookbook.R
import de.lukasneugebauer.nextcloudcookbook.core.presentation.MainGraph
import de.lukasneugebauer.nextcloudcookbook.core.presentation.components.HideBottomNavigation
import de.lukasneugebauer.nextcloudcookbook.core.presentation.ui.theme.NextcloudCookbookTheme
import de.lukasneugebauer.nextcloudcookbook.core.util.openInBrowser
import de.lukasneugebauer.nextcloudcookbook.settings.util.SettingsConstants.GITHUB_ISSUES_URL
import de.lukasneugebauer.nextcloudcookbook.settings.util.SettingsConstants.GITHUB_RELEASES_URL
import de.lukasneugebauer.nextcloudcookbook.settings.util.SettingsConstants.GITHUB_SPONSOR_URL
import de.lukasneugebauer.nextcloudcookbook.settings.util.SettingsConstants.GITHUB_URL
import de.lukasneugebauer.nextcloudcookbook.settings.util.SettingsConstants.LICENSE_URL
import de.lukasneugebauer.nextcloudcookbook.settings.util.SettingsConstants.PRIVACY_URL
import io.github.auborddulit.kit.Carte
import io.github.auborddulit.kit.EnTeteSecondaire
import io.github.auborddulit.kit.Kit
import io.github.auborddulit.kit.LigneReglage
import io.github.auborddulit.kit.Outfit
import io.github.auborddulit.kit.Separateur
import io.github.auborddulit.kit.TitreSection
import io.github.auborddulit.kit.base.R as KitR

/**
 * The "About" screen of the graphics kit (style guide § 8): icon, name and signature, version,
 * what the app sends over the Internet, licence, source code, author, libraries, then the original app.
 * Opened from the settings and, before signing in, from the start screen.
 */
@Destination<MainGraph>
@Composable
fun AnimatedVisibilityScope.AboutScreen(
    navigator: DestinationsNavigator,
    viewModel: AboutViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val serverHost by viewModel.serverHost.collectAsState()
    val libraries by produceLibraries(R.raw.aboutlibraries)

    HideBottomNavigation()

    Scaffold(
        topBar = {
            EnTeteSecondaire(
                titre = stringResource(id = KitR.string.kit_a_propos),
                onRetour = { navigator.navigateUp() },
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        AboutLayout(
            serverHost = serverHost,
            librariesCount = libraries?.libraries?.size,
            modifier = Modifier.padding(innerPadding),
            onOpenUrl = { url -> url.toUri().openInBrowser(context) },
            onLibrariesClick = { navigator.navigate(LibrariesScreenDestination) },
        )
    }
}

@Composable
private fun AboutLayout(
    serverHost: String?,
    librariesCount: Int?,
    onOpenUrl: (url: String) -> Unit,
    onLibrariesClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier =
            modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
    ) {
        AboutHeader()

        Carte(interieur = NO_PADDING, espacement = 0.dp) {
            LigneReglage(
                titre = stringResource(id = R.string.about_version),
                valeur = BuildConfig.VERSION_NAME,
            )
            Separateur()
            LigneReglage(
                titre = stringResource(id = R.string.about_whats_new),
                onClick = { onOpenUrl(GITHUB_RELEASES_URL) },
            )
        }

        TitreSection(texte = stringResource(id = R.string.about_internet_title))
        Carte(interieur = NO_PADDING, espacement = 0.dp) {
            LigneReglage(
                titre = stringResource(id = R.string.about_server_title),
                sousTitre =
                    stringResource(
                        id = R.string.about_server_text,
                        serverHost ?: stringResource(id = R.string.about_server_not_signed_in),
                    ),
            )
            Separateur()
            LigneReglage(
                titre = stringResource(id = R.string.about_image_site_title),
                sousTitre = stringResource(id = R.string.about_image_site_text),
            )
            Separateur()
            LigneReglage(
                titre = stringResource(id = R.string.about_privacy),
                onClick = { onOpenUrl(PRIVACY_URL) },
            )
        }

        Spacer(modifier = Modifier.height(20.dp))
        Carte(interieur = NO_PADDING, espacement = 0.dp) {
            LigneReglage(
                titre = stringResource(id = R.string.about_license),
                valeur = stringResource(id = R.string.about_license_value),
                onClick = { onOpenUrl(LICENSE_URL) },
            )
            Separateur()
            LigneReglage(
                titre = stringResource(id = R.string.about_source_code),
                valeur = stringResource(id = R.string.about_github),
                onClick = { onOpenUrl(GITHUB_URL) },
            )
            Separateur()
            LigneReglage(
                titre = stringResource(id = R.string.about_report_problem),
                onClick = { onOpenUrl(GITHUB_ISSUES_URL) },
            )
            Separateur()
            LigneReglage(
                titre = stringResource(id = R.string.about_author),
                valeur = stringResource(id = R.string.about_author_name),
            )
            Separateur()
            LigneReglage(
                titre = stringResource(id = R.string.about_libraries),
                valeur = librariesCount?.toString(),
                onClick = onLibrariesClick,
            )
        }

        TitreSection(texte = stringResource(id = R.string.about_original_app))
        Carte(interieur = NO_PADDING, espacement = 0.dp) {
            LigneReglage(
                titre = stringResource(id = R.string.about_original_app_name),
                sousTitre = stringResource(id = R.string.about_original_app_text),
            )
            @Suppress("SimplifyBooleanWithConstants", "KotlinConstantConditions")
            if (BuildConfig.FLAVOR == "full") {
                Separateur()
                LigneReglage(
                    titre = stringResource(id = R.string.about_support_original_author),
                    valeur = stringResource(id = R.string.about_github),
                    onClick = { onOpenUrl(GITHUB_SPONSOR_URL) },
                )
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
    }
}

/** The line-drawn slice of bread, "Sudo Sandwich" in Outfit (thin grey + bold accent) and the signature. */
@Composable
private fun AboutHeader() {
    val c = Kit.couleurs
    val start = stringResource(id = R.string.app_name_start)
    val end = stringResource(id = R.string.app_name_end)
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(top = 8.dp, bottom = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // Takes the text color: black in light mode, white in dark mode.
        Icon(
            painter = painterResource(id = R.drawable.ic_app_logo),
            contentDescription = null,
            tint = c.texte,
            modifier = Modifier.size(64.dp),
        )
        Text(
            text =
                buildAnnotatedString {
                    withStyle(SpanStyle(fontFamily = Outfit, fontWeight = FontWeight.Light, color = c.texteSecondaire)) {
                        append(start)
                    }
                    withStyle(SpanStyle(fontFamily = Outfit, fontWeight = FontWeight.Bold, color = c.accent)) {
                        append(end)
                    }
                },
            fontSize = 28.sp,
            textAlign = TextAlign.Center,
            modifier =
                Modifier.semantics {
                    contentDescription = start + end
                    heading()
                },
        )
        Text(
            text = stringResource(id = R.string.app_signature),
            style = MaterialTheme.typography.bodyLarge,
            fontStyle = FontStyle.Italic,
            color = c.texteSecondaire,
            textAlign = TextAlign.Center,
        )
    }
}

private val NO_PADDING = PaddingValues(0.dp)

@PreviewLightDark
@Composable
private fun AboutLayoutPreview() {
    NextcloudCookbookTheme {
        AboutLayout(
            serverHost = "cuisine.exemple.fr",
            librariesCount = 68,
            onOpenUrl = {},
            onLibrariesClick = {},
        )
    }
}
