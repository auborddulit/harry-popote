package de.lukasneugebauer.nextcloudcookbook.core.presentation

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.navigation.NavBackStackEntry
import androidx.navigation.compose.rememberNavController
import com.ramcosta.composedestinations.DestinationsNavHost
import com.ramcosta.composedestinations.animations.NavHostAnimatedDestinationStyle
import com.ramcosta.composedestinations.annotation.NavHostGraph
import com.ramcosta.composedestinations.generated.destinations.DownloadRecipeScreenDestination
import com.ramcosta.composedestinations.generated.destinations.RecipeDetailScreenDestination
import com.ramcosta.composedestinations.generated.destinations.SplashScreenDestination
import com.ramcosta.composedestinations.generated.navgraphs.MainNavGraph
import com.ramcosta.composedestinations.manualcomposablecalls.composable
import com.ramcosta.composedestinations.utils.currentDestinationAsState
import com.ramcosta.composedestinations.utils.rememberDestinationsNavigator
import dagger.hilt.android.AndroidEntryPoint
import de.lukasneugebauer.nextcloudcookbook.auth.presentation.splash.SplashScreen
import de.lukasneugebauer.nextcloudcookbook.core.data.PreferencesManager
import de.lukasneugebauer.nextcloudcookbook.core.domain.model.Credentials
import de.lukasneugebauer.nextcloudcookbook.core.domain.model.LocalCredentials
import de.lukasneugebauer.nextcloudcookbook.core.domain.state.AppState
import de.lukasneugebauer.nextcloudcookbook.core.domain.state.AuthState
import de.lukasneugebauer.nextcloudcookbook.core.domain.state.LocalAppState
import de.lukasneugebauer.nextcloudcookbook.core.domain.state.SplashState
import de.lukasneugebauer.nextcloudcookbook.core.presentation.components.BottomBar
import de.lukasneugebauer.nextcloudcookbook.core.presentation.ui.theme.NextcloudCookbookTheme
import io.github.auborddulit.kit.Accent
import io.github.auborddulit.kit.LangueAppli
import io.github.auborddulit.kit.ModeTheme
import timber.log.Timber
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    @Inject
    lateinit var preferencesManager: PreferencesManager

    /** The language chosen in the settings, before Android 13; the phone does it by itself afterwards. */
    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LangueAppli.habiller(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()

        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        // Only on a fresh start. On a process-death restore the system re-delivers the original
        // share intent, which would otherwise be imported a second time.
        if (savedInstanceState == null) {
            handleIntent(intent)
        }

        setContent {
            val appState = remember { AppState() }
            val authState by viewModel.authState.collectAsState()
            val intent by viewModel.intentState.collectAsState()
            val sharedText by viewModel.sharedTextState.collectAsState()
            val splashState by viewModel.splashState.collectAsState()
            val accent by preferencesManager.accentFlow.collectAsState()
            val modeTheme by preferencesManager.modeThemeFlow.collectAsState()
            val darkTheme =
                when (modeTheme) {
                    ModeTheme.SYSTEME -> isSystemInDarkTheme()
                    ModeTheme.CLAIR -> false
                    ModeTheme.SOMBRE -> true
                }

            // Keep the status bar and navigation bar icons readable when the theme is forced.
            DisposableEffect(darkTheme) {
                enableEdgeToEdge(
                    statusBarStyle =
                        SystemBarStyle.auto(
                            android.graphics.Color.TRANSPARENT,
                            android.graphics.Color.TRANSPARENT,
                        ) { darkTheme },
                    navigationBarStyle =
                        SystemBarStyle.auto(LIGHT_NAVIGATION_BAR_SCRIM, DARK_NAVIGATION_BAR_SCRIM) { darkTheme },
                )
                onDispose {}
            }
            val credentials: Credentials? by remember {
                derivedStateOf {
                    when (authState) {
                        is AuthState.Unauthorized -> null
                        is AuthState.Authorized -> (authState as AuthState.Authorized).credentials
                    }
                }
            }
            val keepOnScreen by remember {
                derivedStateOf {
                    when (splashState) {
                        SplashState.Initial -> true
                        SplashState.Loaded -> false
                    }
                }
            }

            SideEffect {
                splashScreen.setKeepOnScreenCondition { keepOnScreen }
            }

            CompositionLocalProvider(
                LocalAppState provides appState,
                LocalCredentials provides credentials,
            ) {
                NextcloudCookbookApp(
                    accent = accent,
                    modeTheme = modeTheme,
                    intent = intent,
                    sharedText = sharedText,
                    onSharedTextHandled = viewModel::onSharedTextHandled,
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent) {
        viewModel.setIntent(intent)
    }

    private companion object {
        // Same translucent scrims as the default enableEdgeToEdge() navigation bar.
        val LIGHT_NAVIGATION_BAR_SCRIM = android.graphics.Color.argb(0xe6, 0xFF, 0xFF, 0xFF)
        val DARK_NAVIGATION_BAR_SCRIM = android.graphics.Color.argb(0x80, 0x1b, 0x1b, 0x1b)
    }
}

@Composable
fun NextcloudCookbookApp(
    accent: Accent,
    modeTheme: ModeTheme,
    intent: Intent?,
    sharedText: String?,
    onSharedTextHandled: () -> Unit,
) {
    NextcloudCookbookTheme(mode = modeTheme, accent = accent) {
        val navController = rememberNavController()
        val configuration = LocalConfiguration.current
        val appState = LocalAppState.current
        val appNavigator = navController.rememberDestinationsNavigator()
        val currentDestination by navController.currentDestinationAsState()
        val credentials = LocalCredentials.current

        val viewModelStoreOwner =
            checkNotNull(LocalViewModelStoreOwner.current) {
                "No ViewModelStoreOwner was provided via LocalViewModelStoreOwner"
            }

        val wasHiddenByScroll = rememberSaveable { mutableStateOf(false) }

        val isPhone = configuration.smallestScreenWidthDp < 600
        val isLandscape = configuration.orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE
        val shouldUseScrollBehavior = isPhone && isLandscape

        val nestedScrollConnection =
            remember(shouldUseScrollBehavior, appState) {
                object : NestedScrollConnection {
                    override fun onPreScroll(
                        available: Offset,
                        source: NestedScrollSource,
                    ): Offset {
                        if (!shouldUseScrollBehavior) return Offset.Zero

                        if (!appState.isBottomBarVisible && !wasHiddenByScroll.value) {
                            return Offset.Zero
                        }

                        val delta = available.y
                        if (delta < -10f && appState.isBottomBarVisible) {
                            appState.isBottomBarVisible = false
                            wasHiddenByScroll.value = true
                        } else if (delta > 10f && !appState.isBottomBarVisible && wasHiddenByScroll.value) {
                            appState.isBottomBarVisible = true
                            wasHiddenByScroll.value = false
                        }
                        return Offset.Zero
                    }
                }
            }

        DisposableEffect(configuration, shouldUseScrollBehavior) {
            if (!shouldUseScrollBehavior) {
                if (wasHiddenByScroll.value) {
                    appState.isBottomBarVisible = true
                    wasHiddenByScroll.value = false
                }
            }
            onDispose { }
        }

        LaunchedEffect(intent) {
            Timber.d("currentBackStackEntry: ${navController.currentBackStackEntry}")
            if (intent?.data != null && intent.action != Intent.ACTION_MAIN) {
                try {
                    navController.handleDeepLink(intent)
                } catch (e: Exception) {
                    Timber.w(e, "Failed to handle deep link: ${intent.data}")
                }
            }
        }

        LaunchedEffect(sharedText, currentDestination, credentials) {
            if (sharedText == null || credentials == null) return@LaunchedEffect
            // currentDestination is null until the first back stack entry arrives. Navigating
            // during that first frame would push the import screen underneath the splash screen,
            // which then pops it again.
            if (currentDestination == null || currentDestination == SplashScreenDestination) {
                return@LaunchedEffect
            }

            appNavigator.navigate(DownloadRecipeScreenDestination(sharedText = sharedText)) {
                popUpTo(DownloadRecipeScreenDestination) { inclusive = true }
            }
            onSharedTextHandled()
        }

        val layoutDirection = LocalLayoutDirection.current
        // Material 3 Navigation Bar standard height matches NavigationBarTokens.ContainerHeight (80dp)
        // Since NavigationBarTokens is internal, we use the standard value directly
        val bottomBarHeight = 80.dp

        Scaffold(
            modifier = Modifier.nestedScroll(nestedScrollConnection),
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                BottomBar(navController = navController)
            },
        ) { innerPadding ->
            val density = LocalDensity.current
            val safeDrawingBottom =
                with(density) {
                    WindowInsets.safeDrawing.getBottom(density).toDp()
                }
            val animatedBottomPadding by animateDpAsState(
                targetValue =
                    if (appState.isBottomBarVisible) {
                        safeDrawingBottom + bottomBarHeight
                    } else {
                        safeDrawingBottom
                    },
                label = "bottomPadding",
            )
            // The recipe screen draws its picture behind the status bar and handles that space itself.
            val isFullBleedDestination = currentDestination == RecipeDetailScreenDestination
            val animatedTopPadding by animateDpAsState(
                targetValue = if (isFullBleedDestination) 0.dp else innerPadding.calculateTopPadding(),
                label = "topPadding",
            )

            DestinationsNavHost(
                navGraph = MainNavGraph,
                modifier =
                    Modifier
                        .fillMaxSize()
                        .padding(
                            top = animatedTopPadding,
                            start = innerPadding.calculateLeftPadding(layoutDirection),
                            end = innerPadding.calculateRightPadding(layoutDirection),
                            bottom = animatedBottomPadding,
                        ).consumeWindowInsets(
                            if (isFullBleedDestination) {
                                WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom)
                            } else {
                                WindowInsets.safeDrawing
                            },
                        ),
                navController = navController,
            ) {
                composable(SplashScreenDestination) {
                    CompositionLocalProvider(
                        LocalViewModelStoreOwner provides viewModelStoreOwner,
                    ) {
                        SplashScreen(navigator = destinationsNavigator)
                    }
                }
            }
        }
    }
}

object DefaultTransitions : NavHostAnimatedDestinationStyle() {
    override val enterTransition: AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition = {
        slideIntoContainer(towards = AnimatedContentTransitionScope.SlideDirection.Up)
    }

    override val exitTransition: AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition = {
        slideOutOfContainer(towards = AnimatedContentTransitionScope.SlideDirection.Down)
    }

    override val popEnterTransition: AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition = {
        fadeIn(animationSpec = tween(500))
    }

    override val popExitTransition: AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition = {
        fadeOut(animationSpec = tween(500))
    }
}

@NavHostGraph(
    defaultTransitions = DefaultTransitions::class,
)
annotation class MainGraph
