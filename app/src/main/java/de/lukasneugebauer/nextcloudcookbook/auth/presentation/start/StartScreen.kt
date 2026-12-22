package de.lukasneugebauer.nextcloudcookbook.auth.presentation.start

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.generated.destinations.AboutScreenDestination
import com.ramcosta.composedestinations.generated.destinations.BrowserLoginScreenDestination
import com.ramcosta.composedestinations.generated.destinations.ManualLoginScreenDestination
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import de.lukasneugebauer.nextcloudcookbook.R
import de.lukasneugebauer.nextcloudcookbook.auth.domain.state.StartScreenSignInEvent
import de.lukasneugebauer.nextcloudcookbook.auth.domain.state.StartScreenState
import de.lukasneugebauer.nextcloudcookbook.core.presentation.MainGraph
import de.lukasneugebauer.nextcloudcookbook.core.presentation.components.DefaultButton
import de.lukasneugebauer.nextcloudcookbook.core.presentation.components.DefaultOutlinedTextField
import de.lukasneugebauer.nextcloudcookbook.core.presentation.components.DefaultTextButton
import de.lukasneugebauer.nextcloudcookbook.core.presentation.components.Gap
import de.lukasneugebauer.nextcloudcookbook.core.presentation.components.HideBottomNavigation
import de.lukasneugebauer.nextcloudcookbook.core.presentation.error.AbstractErrorScreen
import de.lukasneugebauer.nextcloudcookbook.core.presentation.ui.theme.NextcloudCookbookTheme
import de.lukasneugebauer.nextcloudcookbook.core.util.UiText
import io.github.auborddulit.kit.base.R as KitR

@Destination<MainGraph>
@Composable
fun AnimatedVisibilityScope.StartScreen(
    navigator: DestinationsNavigator,
    viewModel: StartScreenViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()

    HideBottomNavigation()

    LaunchedEffect(uiState) {
        if (uiState is StartScreenState.Loaded) {
            val data = uiState as StartScreenState.Loaded

            when (data.event) {
                StartScreenSignInEvent.SignIn -> {
                    viewModel.onNavigate()
                    navigator.navigate(BrowserLoginScreenDestination(url = data.url))
                }
                StartScreenSignInEvent.Manual -> {
                    viewModel.onNavigate()
                    navigator.navigate(
                        ManualLoginScreenDestination(url = data.url),
                    )
                }
                null -> Unit
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(onClick = { navigator.navigate(AboutScreenDestination) })
        },
    ) { innerPadding ->
        when (uiState) {
            is StartScreenState.Loaded -> {
                val data = uiState as StartScreenState.Loaded
                StartLayout(
                    url = data.url,
                    modifier = Modifier.padding(innerPadding),
                    urlError = data.urlError,
                    onUrlChange = { newUrl -> viewModel.onUrlChange(newUrl) },
                    onSignInClick = { viewModel.onLoginClick(event = StartScreenSignInEvent.SignIn) },
                    onManualLoginClick = { viewModel.onLoginClick(event = StartScreenSignInEvent.Manual) },
                )
            }
            is StartScreenState.Error -> {
                val message = (uiState as StartScreenState.Error).uiText
                AbstractErrorScreen(uiText = message, modifier = Modifier.padding(innerPadding))
            }
        }
    }
}

@Composable
fun StartLayout(
    url: String,
    modifier: Modifier = Modifier,
    urlError: UiText? = null,
    onUrlChange: (String) -> Unit,
    onSignInClick: () -> Unit,
    onManualLoginClick: () -> Unit,
) {
    Column(
        modifier =
            modifier
                .background(MaterialTheme.colorScheme.background)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = dimensionResource(id = R.dimen.padding_m)),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_nextcloud_logo_symbol),
            contentDescription = stringResource(R.string.login_nextcloud_logo),
            modifier = Modifier.padding(bottom = dimensionResource(R.dimen.padding_m)),
            alignment = Alignment.Center,
            colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onBackground),
        )
        Text(
            text = stringResource(R.string.app_name),
            modifier = Modifier.padding(bottom = 40.dp),
            style = MaterialTheme.typography.titleLarge,
        )
        DefaultOutlinedTextField(
            value = url,
            onValueChange = onUrlChange,
            modifier = Modifier.fillMaxWidth(),
            label = {
                Text(
                    text = stringResource(R.string.login_root_address),
                )
            },
            placeholder = {
                Text(
                    text = stringResource(R.string.login_example_url),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            },
            errorText = urlError?.asString(),
            keyboardOptions =
                KeyboardOptions.Default.copy(
                    keyboardType = KeyboardType.Uri,
                    imeAction = ImeAction.Done,
                ),
            keyboardActions =
                KeyboardActions(
                    onDone = { onSignInClick.invoke() },
                ),
            singleLine = true,
        )
        Text(
            text = stringResource(R.string.login_root_address_hint),
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = dimensionResource(id = R.dimen.padding_m))
                    .padding(top = dimensionResource(id = R.dimen.padding_xs), bottom = dimensionResource(id = R.dimen.padding_m)),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodySmall,
        )
        DefaultButton(
            onClick = onSignInClick,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
        ) {
            Text(text = stringResource(R.string.login))
        }
        Gap(size = dimensionResource(id = R.dimen.padding_s))
        DefaultTextButton(onClick = onManualLoginClick) {
            Text(
                text = stringResource(R.string.login_manual),
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun TopAppBar(onClick: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.background,
    ) {
        Box(contentAlignment = Alignment.TopEnd) {
            IconButton(onClick = onClick) {
                Icon(
                    imageVector = Icons.Outlined.Info,
                    contentDescription = stringResource(KitR.string.kit_a_propos),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Preview
@Composable
private fun TopAppBarPreview() {
    NextcloudCookbookTheme {
        TopAppBar(onClick = {})
    }
}

@Preview
@Composable
private fun StartLayoutPreview() {
    NextcloudCookbookTheme {
        StartLayout(
            url = "",
            onUrlChange = {},
            onSignInClick = {},
            onManualLoginClick = {},
        )
    }
}
