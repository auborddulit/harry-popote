package de.lukasneugebauer.nextcloudcookbook.settings.presentation.settings

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Report
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.generated.destinations.AboutScreenDestination
import com.ramcosta.composedestinations.generated.destinations.RecipeImageUploadFolderScreenDestination
import com.ramcosta.composedestinations.generated.destinations.StartScreenDestination
import com.ramcosta.composedestinations.generated.navgraphs.MainNavGraph
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import de.lukasneugebauer.nextcloudcookbook.BuildConfig
import de.lukasneugebauer.nextcloudcookbook.R
import de.lukasneugebauer.nextcloudcookbook.core.presentation.MainGraph
import de.lukasneugebauer.nextcloudcookbook.core.presentation.components.Loader
import de.lukasneugebauer.nextcloudcookbook.core.presentation.ui.theme.NextcloudCookbookTheme
import de.lukasneugebauer.nextcloudcookbook.settings.domain.state.SettingsScreenState
import io.github.auborddulit.kit.Accent
import io.github.auborddulit.kit.BoiteDeconnexion
import io.github.auborddulit.kit.EnTeteSecondaire
import io.github.auborddulit.kit.ModeTheme
import io.github.auborddulit.kit.PiedDeVersion
import io.github.auborddulit.kit.SectionApparence
import io.github.auborddulit.kit.SectionCompte
import io.github.auborddulit.kit.SectionLangue
import io.github.auborddulit.kit.nextcloud.Adresse
import io.github.auborddulit.kit.base.R as KitR

@Destination<MainGraph>
@Composable
fun AnimatedVisibilityScope.SettingsScreen(
    navigator: DestinationsNavigator,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    Scaffold(
        topBar = { SettingsTopBar(onNavIconClick = { navigator.navigateUp() }) },
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) { innerPadding ->
        val uiState by viewModel.uiState.collectAsState()

        when (uiState) {
            is SettingsScreenState.Initial -> {
                Loader(modifier = Modifier.padding(innerPadding))
            }
            is SettingsScreenState.Loaded -> {
                val currentState = uiState as SettingsScreenState.Loaded
                SettingsLayout(
                    modifier = Modifier.padding(innerPadding),
                    serverUrl = currentState.serverUrl,
                    username = currentState.username,
                    accent = currentState.accent,
                    onAccentChange = viewModel::setAccent,
                    modeTheme = currentState.modeTheme,
                    onModeThemeChange = viewModel::setModeTheme,
                    isStayAwake = currentState.isStayAwake,
                    onStayAwakeChange = { isStayAwake ->
                        viewModel.setStayAwake(isStayAwake)
                    },
                    isShowRecipeSyntaxIndicator = currentState.isShowRecipeSyntaxIndicator,
                    onShowRecipeSyntaxIndicatorChange = { isShowRecipeSyntaxIndicator ->
                        viewModel.setShowRecipeSyntaxIndicator(isShowRecipeSyntaxIndicator)
                    },
                    recipeImageUploadFolder = currentState.recipeImageUploadFolder,
                    onRecipeImageUploadFolderClick = {
                        navigator.navigate(RecipeImageUploadFolderScreenDestination)
                    },
                    onLogoutClick = {
                        viewModel.logout {
                            navigator.navigate(StartScreenDestination()) {
                                popUpTo(MainNavGraph)
                            }
                        }
                    },
                    onAboutClick = {
                        navigator.navigate(AboutScreenDestination)
                    },
                )
            }
        }
    }
}

@Composable
fun SettingsTopBar(onNavIconClick: () -> Unit) {
    EnTeteSecondaire(
        titre = stringResource(id = KitR.string.kit_reglages),
        onRetour = onNavIconClick,
    )
}

@Composable
fun SettingsLayout(
    modifier: Modifier = Modifier,
    serverUrl: String,
    username: String,
    accent: Accent,
    onAccentChange: (Accent) -> Unit,
    modeTheme: ModeTheme,
    onModeThemeChange: (ModeTheme) -> Unit,
    isStayAwake: Boolean,
    onStayAwakeChange: (Boolean) -> Unit,
    isShowRecipeSyntaxIndicator: Boolean,
    onShowRecipeSyntaxIndicatorChange: (Boolean) -> Unit,
    recipeImageUploadFolder: String,
    onRecipeImageUploadFolderClick: () -> Unit,
    onLogoutClick: () -> Unit,
    onAboutClick: () -> Unit,
) {
    var isSigningOut by rememberSaveable { mutableStateOf(false) }
    if (isSigningOut) {
        BoiteDeconnexion(
            texte = stringResource(R.string.settings_logout_text),
            onDeconnecter = {
                isSigningOut = false
                onLogoutClick()
            },
            onAnnuler = { isSigningOut = false },
        )
    }

    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .verticalScroll(state = rememberScrollState())
                .then(modifier),
    ) {
        SectionCompte(
            serveur = Adresse.nomAffiche(serverUrl),
            utilisateur = username,
            onDeconnecter = { isSigningOut = true },
            modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.padding_m)),
        )
        // Same "Appearance" section in all the apps, from the graphics kit; changes apply at once.
        SectionApparence(
            mode = modeTheme,
            onMode = onModeThemeChange,
            accent = accent,
            onAccent = onAccentChange,
            modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.padding_m)),
        )
        SectionLangue(modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.padding_m)))
        SettingsGroupDivider()
        SettingsGroupGeneral(
            isStayAwake = isStayAwake,
            onStayAwakeChange = onStayAwakeChange,
            isShowRecipeSyntaxIndicator = isShowRecipeSyntaxIndicator,
            onShowRecipeSyntaxIndicatorChange = onShowRecipeSyntaxIndicatorChange,
            recipeImageUploadFolder = recipeImageUploadFolder,
            onRecipeImageUploadFolderClick = onRecipeImageUploadFolderClick,
        )
        SettingsGroupDivider()
        SettingsGroupApp(onAboutClick = onAboutClick)
    }
}

@Composable
fun ColumnScope.SettingsGroupGeneral(
    isStayAwake: Boolean,
    onStayAwakeChange: (Boolean) -> Unit,
    isShowRecipeSyntaxIndicator: Boolean,
    onShowRecipeSyntaxIndicatorChange: (Boolean) -> Unit,
    recipeImageUploadFolder: String,
    onRecipeImageUploadFolderClick: () -> Unit,
) {
    SettingsGroupTitle(text = stringResource(R.string.settings_general))
    // The whole line can be touched to flip the switch.
    ListItem(
        headlineContent = {
            Text(text = stringResource(R.string.settings_stay_awake))
        },
        modifier =
            Modifier.toggleable(
                value = isStayAwake,
                role = Role.Switch,
                onValueChange = onStayAwakeChange,
            ),
        supportingContent = {
            Text(text = stringResource(R.string.settings_stay_awake_on_recipe_screen))
        },
        leadingContent = {
            Icon(
                imageVector = Icons.Outlined.LightMode,
                contentDescription = null,
            )
        },
        trailingContent = {
            Switch(
                checked = isStayAwake,
                onCheckedChange = null,
            )
        },
    )
    ListItem(
        headlineContent = {
            Text(text = stringResource(R.string.settings_ingredient_syntax_indicator))
        },
        modifier =
            Modifier.toggleable(
                value = isShowRecipeSyntaxIndicator,
                role = Role.Switch,
                onValueChange = onShowRecipeSyntaxIndicatorChange,
            ),
        supportingContent = {
            Text(text = stringResource(R.string.settings_show_indicator_if_recipe_syntax_is_invalid))
        },
        leadingContent = {
            Icon(
                imageVector = Icons.Outlined.Report,
                contentDescription = null,
            )
        },
        trailingContent = {
            Switch(
                checked = isShowRecipeSyntaxIndicator,
                onCheckedChange = null,
            )
        },
    )
    SettingsLinkItem(
        title = stringResource(R.string.settings_recipe_image_upload_folder),
        subtitle = recipeImageUploadFolder,
        icon = Icons.Outlined.Folder,
        onClick = onRecipeImageUploadFolderClick,
    )
}

/** "The app": the line that opens the About screen, then the version and licence in small grey text. */
@Composable
fun ColumnScope.SettingsGroupApp(onAboutClick: () -> Unit) {
    SettingsGroupTitle(text = stringResource(KitR.string.kit_section_l_appli))
    SettingsLinkItem(
        title = stringResource(KitR.string.kit_a_propos),
        icon = Icons.Outlined.Info,
        onClick = onAboutClick,
    )
    PiedDeVersion(
        texte =
            stringResource(
                R.string.settings_version_footer,
                stringResource(R.string.app_name),
                BuildConfig.VERSION_NAME,
            ),
    )
}

/** A line that opens something when touched, with a small arrow at the end. */
@Composable
private fun SettingsLinkItem(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit,
    subtitle: String? = null,
) {
    ListItem(
        headlineContent = {
            Text(text = title)
        },
        modifier = Modifier.clickable(onClick = onClick),
        supportingContent =
            if (subtitle == null) {
                null
            } else {
                { Text(text = subtitle) }
            },
        leadingContent = {
            Icon(
                imageVector = icon,
                contentDescription = null,
            )
        },
        trailingContent = {
            SettingsChevron()
        },
    )
}

@PreviewScreenSizes
@Composable
private fun SettingsContentPreview() {
    NextcloudCookbookTheme {
        SettingsLayout(
            serverUrl = "https://cloud.example.org",
            username = "harry",
            accent = Accent.ABRICOT,
            onAccentChange = {},
            modeTheme = ModeTheme.SYSTEME,
            onModeThemeChange = {},
            isStayAwake = false,
            onStayAwakeChange = {},
            isShowRecipeSyntaxIndicator = true,
            onShowRecipeSyntaxIndicatorChange = {},
            recipeImageUploadFolder = ".harrypopote",
            onRecipeImageUploadFolderClick = {},
            onLogoutClick = {},
            onAboutClick = {},
        )
    }
}
