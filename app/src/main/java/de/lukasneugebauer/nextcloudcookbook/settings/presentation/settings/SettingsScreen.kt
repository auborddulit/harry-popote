package de.lukasneugebauer.nextcloudcookbook.settings.presentation.settings

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.BugReport
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Gavel
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Report
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import androidx.core.net.toUri
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.generated.destinations.LibrariesScreenDestination
import com.ramcosta.composedestinations.generated.destinations.RecipeImageUploadFolderScreenDestination
import com.ramcosta.composedestinations.generated.destinations.SplashScreenDestination
import com.ramcosta.composedestinations.generated.destinations.StartScreenDestination
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import de.lukasneugebauer.nextcloudcookbook.BuildConfig
import de.lukasneugebauer.nextcloudcookbook.R
import de.lukasneugebauer.nextcloudcookbook.core.domain.model.AccentColor
import de.lukasneugebauer.nextcloudcookbook.core.domain.model.ThemeMode
import de.lukasneugebauer.nextcloudcookbook.core.presentation.MainGraph
import de.lukasneugebauer.nextcloudcookbook.core.presentation.components.Loader
import de.lukasneugebauer.nextcloudcookbook.core.presentation.ui.theme.NextcloudCookbookTheme
import de.lukasneugebauer.nextcloudcookbook.core.util.openInBrowser
import de.lukasneugebauer.nextcloudcookbook.settings.domain.state.SettingsScreenState
import de.lukasneugebauer.nextcloudcookbook.settings.util.SettingsConstants.GITHUB_ISSUES_URL
import de.lukasneugebauer.nextcloudcookbook.settings.util.SettingsConstants.GITHUB_SPONSOR_URL
import de.lukasneugebauer.nextcloudcookbook.settings.util.SettingsConstants.GITHUB_URL
import de.lukasneugebauer.nextcloudcookbook.settings.util.SettingsConstants.LICENSE_URL
import de.lukasneugebauer.nextcloudcookbook.settings.util.SettingsConstants.PRIVACY_URL

@Destination<MainGraph>
@Composable
fun AnimatedVisibilityScope.SettingsScreen(
    navigator: DestinationsNavigator,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val context = LocalContext.current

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
                    accentColor = currentState.accentColor,
                    onAccentColorChange = { accentColor ->
                        viewModel.setAccentColor(accentColor)
                    },
                    themeMode = currentState.themeMode,
                    onThemeModeChange = { themeMode ->
                        viewModel.setThemeMode(themeMode)
                    },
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
                            navigator.navigate(StartScreenDestination) {
                                popUpTo(SplashScreenDestination) {
                                    inclusive = true
                                }
                            }
                        }
                    },
                    onPrivacyClick = {
                        PRIVACY_URL.toUri().openInBrowser(context)
                    },
                    onLicenseClick = {
                        LICENSE_URL.toUri().openInBrowser(context)
                    },
                    onLibrariesClick = {
                        navigator.navigate(LibrariesScreenDestination)
                    },
                    onSourceCodeClick = {
                        GITHUB_URL.toUri().openInBrowser(context)
                    },
                    onIssuesClick = {
                        GITHUB_ISSUES_URL.toUri().openInBrowser(context)
                    },
                    onGitHubClick = {
                        GITHUB_SPONSOR_URL.toUri().openInBrowser(context)
                    },
                )
            }
        }
    }
}

@Composable
fun SettingsTopBar(onNavIconClick: () -> Unit) {
    TopAppBar(
        title = { Text(text = stringResource(id = R.string.common_settings)) },
        navigationIcon = {
            IconButton(onClick = onNavIconClick) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(id = R.string.common_back),
                )
            }
        },
    )
}

@Composable
fun SettingsLayout(
    modifier: Modifier = Modifier,
    accentColor: AccentColor,
    onAccentColorChange: (AccentColor) -> Unit,
    themeMode: ThemeMode,
    onThemeModeChange: (ThemeMode) -> Unit,
    isStayAwake: Boolean,
    onStayAwakeChange: (Boolean) -> Unit,
    isShowRecipeSyntaxIndicator: Boolean,
    onShowRecipeSyntaxIndicatorChange: (Boolean) -> Unit,
    recipeImageUploadFolder: String,
    onRecipeImageUploadFolderClick: () -> Unit,
    onLogoutClick: () -> Unit,
    onPrivacyClick: () -> Unit,
    onLicenseClick: () -> Unit,
    onLibrariesClick: () -> Unit,
    onSourceCodeClick: () -> Unit,
    onIssuesClick: () -> Unit,
    onGitHubClick: () -> Unit,
) {
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .verticalScroll(state = rememberScrollState())
                .then(modifier),
    ) {
        SettingsGroupAppearance(
            themeMode = themeMode,
            onThemeModeChange = onThemeModeChange,
            accentColor = accentColor,
            onAccentColorChange = onAccentColorChange,
        )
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
        SettingsGroupAccount(onLogoutClick = onLogoutClick)
        SettingsGroupDivider()
        SettingsGroupAbout(
            onPrivacyClick = onPrivacyClick,
            onLicenseClick = onLicenseClick,
            onLibrariesClick = onLibrariesClick,
            onSourceCodeClick = onSourceCodeClick,
            onIssuesClick = onIssuesClick,
            onGitHubClick = onGitHubClick,
        )
        Spacer(modifier = Modifier.size(size = dimensionResource(R.dimen.padding_m)))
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

@Composable
fun ColumnScope.SettingsGroupAccount(onLogoutClick: () -> Unit) {
    SettingsGroupTitle(text = stringResource(R.string.settings_account))
    ListItem(
        headlineContent = {
            Text(text = stringResource(R.string.settings_logout))
        },
        modifier = Modifier.clickable(onClick = onLogoutClick),
        leadingContent = {
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.Logout,
                contentDescription = null,
            )
        },
    )
}

/** Version, privacy, licences, source code, problems and support for the original author. */
@Composable
fun ColumnScope.SettingsGroupAbout(
    onPrivacyClick: () -> Unit,
    onLicenseClick: () -> Unit,
    onLibrariesClick: () -> Unit,
    onSourceCodeClick: () -> Unit,
    onIssuesClick: () -> Unit,
    onGitHubClick: () -> Unit,
) {
    SettingsGroupTitle(text = stringResource(R.string.common_about))
    ListItem(
        headlineContent = {
            Text(text = stringResource(R.string.settings_version))
        },
        supportingContent = {
            Text(
                text =
                    stringResource(
                        R.string.settings_version_number,
                        BuildConfig.VERSION_NAME,
                        BuildConfig.VERSION_CODE,
                    ),
            )
        },
        leadingContent = {
            Icon(
                imageVector = Icons.Outlined.Info,
                contentDescription = null,
            )
        },
    )
    SettingsLinkItem(
        title = stringResource(R.string.settings_privacy),
        icon = Icons.Outlined.Lock,
        onClick = onPrivacyClick,
    )
    SettingsLinkItem(
        title = stringResource(R.string.settings_license),
        subtitle = stringResource(R.string.settings_mit_license),
        icon = Icons.Outlined.Description,
        onClick = onLicenseClick,
    )
    SettingsLinkItem(
        title = stringResource(R.string.settings_oss_licenses),
        icon = Icons.Outlined.Gavel,
        onClick = onLibrariesClick,
    )
    SettingsLinkItem(
        title = stringResource(R.string.settings_source_code),
        subtitle = stringResource(R.string.settings_hosted_on_github),
        icon = Icons.Outlined.Code,
        onClick = onSourceCodeClick,
    )
    SettingsLinkItem(
        title = stringResource(R.string.settings_issues),
        subtitle = stringResource(R.string.settings_where_to_report_issues),
        icon = Icons.Outlined.BugReport,
        onClick = onIssuesClick,
    )
    @Suppress("SimplifyBooleanWithConstants", "KotlinConstantConditions")
    if (BuildConfig.FLAVOR == "full") {
        SettingsLinkItem(
            title = stringResource(R.string.settings_original_author),
            subtitle = stringResource(R.string.settings_support_original_author),
            icon = Icons.Outlined.FavoriteBorder,
            onClick = onGitHubClick,
        )
    }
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
            accentColor = AccentColor.TerraCotta,
            onAccentColorChange = {},
            themeMode = ThemeMode.System,
            onThemeModeChange = {},
            isStayAwake = false,
            onStayAwakeChange = {},
            isShowRecipeSyntaxIndicator = true,
            onShowRecipeSyntaxIndicatorChange = {},
            recipeImageUploadFolder = ".sudosandwich",
            onRecipeImageUploadFolderClick = {},
            onLogoutClick = {},
            onPrivacyClick = {},
            onLicenseClick = {},
            onLibrariesClick = {},
            onSourceCodeClick = {},
            onIssuesClick = {},
            onGitHubClick = {},
        )
    }
}
