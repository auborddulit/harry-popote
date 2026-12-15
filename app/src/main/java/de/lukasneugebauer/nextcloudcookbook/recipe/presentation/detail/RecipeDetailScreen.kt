package de.lukasneugebauer.nextcloudcookbook.recipe.presentation.detail

import android.app.Activity
import android.content.res.Configuration
import android.view.WindowManager
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.movableContentOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.annotation.parameters.DeepLink
import com.ramcosta.composedestinations.generated.destinations.RecipeEditScreenDestination
import com.ramcosta.composedestinations.generated.destinations.RecipeListWithArgumentsScreenDestination
import com.ramcosta.composedestinations.generated.destinations.ShoppingListScreenDestination
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import de.lukasneugebauer.nextcloudcookbook.R
import de.lukasneugebauer.nextcloudcookbook.core.presentation.MainGraph
import de.lukasneugebauer.nextcloudcookbook.core.presentation.components.Gap
import de.lukasneugebauer.nextcloudcookbook.core.presentation.components.HideBottomNavigation
import de.lukasneugebauer.nextcloudcookbook.core.presentation.components.Loader
import de.lukasneugebauer.nextcloudcookbook.core.presentation.ui.theme.NextcloudCookbookTheme
import de.lukasneugebauer.nextcloudcookbook.core.util.UiText
import de.lukasneugebauer.nextcloudcookbook.core.util.getActivity
import de.lukasneugebauer.nextcloudcookbook.core.util.notZero
import de.lukasneugebauer.nextcloudcookbook.recipe.domain.model.CalculatedIngredient
import de.lukasneugebauer.nextcloudcookbook.recipe.domain.model.Ingredient
import de.lukasneugebauer.nextcloudcookbook.recipe.domain.model.Instruction
import de.lukasneugebauer.nextcloudcookbook.recipe.domain.model.Nutrition
import de.lukasneugebauer.nextcloudcookbook.recipe.domain.model.Recipe
import de.lukasneugebauer.nextcloudcookbook.recipe.domain.model.Tool
import de.lukasneugebauer.nextcloudcookbook.recipe.domain.state.RecipeDetailState
import de.lukasneugebauer.nextcloudcookbook.recipe.util.emptyRecipe
import kotlinx.coroutines.launch
import java.time.Duration

@Destination<MainGraph>(
    deepLinks = [
//        DeepLink(uriPattern = "https://lneugebauer.github.io/recipe/{recipeId}"),
        DeepLink(uriPattern = "nccookbook://lneugebauer.github.io/recipe/{recipeId}"),
    ],
)
@Composable
fun AnimatedVisibilityScope.RecipeDetailScreen(
    navigator: DestinationsNavigator,
    @Suppress("UNUSED_PARAMETER") recipeId: String,
    viewModel: RecipeDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsState()
    val recipe by remember { derivedStateOf { state.data ?: emptyRecipe() } }
    val errorMessage by remember { derivedStateOf { state.error } }
    val isFavorite by viewModel.isFavorite.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val favoriteAddedText = stringResource(id = R.string.recipe_favorite_added)
    val favoriteRemovedText = stringResource(id = R.string.recipe_favorite_removed)
    val undoText = stringResource(id = R.string.common_undo)
    val viewText = stringResource(id = R.string.shopping_view)
    val context = LocalContext.current

    if (viewModel.stayAwake) {
        KeepScreenOn()
    }

    HideBottomNavigation()

    if (state.deleted) {
        LaunchedEffect(state) {
            navigator.popBackStack()
        }
    }

    if (state.showFullScreenImage) {
        FullScreenImageViewer(
            imageUrl = recipe.imageUrl,
            contentDescription = recipe.name,
            onDismiss = { viewModel.hideFullScreenImage() },
        )
    }

    var isCookingMode by rememberSaveable { mutableStateOf(false) }
    // Keeps the place in the recipe while the cooking mode is shown.
    val saveableStateHolder = rememberSaveableStateHolder()
    val startTimer = rememberTimerStarter(snackbarHostState = snackbarHostState, recipeName = recipe.name)

    if (isCookingMode && recipe.instructions.isNotEmpty()) {
        CookingMode(
            recipeName = recipe.name,
            instructions = recipe.instructions,
            ingredients =
                state.calculatedIngredients
                    .map { it.ingredient }
                    .ifEmpty { recipe.ingredients.map { it.value } }
                    .map { it.replace(MARKDOWN_SIGNS, "").trim() },
            currentYield = state.currentYield,
            snackbarHostState = snackbarHostState,
            onTimerClick = startTimer,
            onClose = { isCookingMode = false },
        )
        return
    }

    saveableStateHolder.SaveableStateProvider(key = "recipe") {
        RecipeDetailScreenContent(
            recipe = recipe,
            state = state,
            errorMessage = errorMessage,
            isFavorite = isFavorite,
            snackbarHostState = snackbarHostState,
            onCookingModeClick = { isCookingMode = true },
            onTimerClick = startTimer,
            onFavoriteClick = {
                val isFavoriteNow = viewModel.toggleFavorite()
                scope.launch {
                    snackbarHostState.currentSnackbarData?.dismiss()
                    val result =
                        snackbarHostState.showSnackbar(
                            message = if (isFavoriteNow) favoriteAddedText else favoriteRemovedText,
                            actionLabel = undoText,
                            duration = SnackbarDuration.Short,
                        )
                    if (result == SnackbarResult.ActionPerformed) {
                        viewModel.toggleFavorite()
                    }
                }
            },
            onAddToShoppingListClick = {
                val count = viewModel.addToShoppingList()
                if (count > 0) {
                    scope.launch {
                        snackbarHostState.currentSnackbarData?.dismiss()
                        val result =
                            snackbarHostState.showSnackbar(
                                message = context.resources.getQuantityString(R.plurals.shopping_added, count, count),
                                actionLabel = viewText,
                                duration = SnackbarDuration.Short,
                            )
                        if (result == SnackbarResult.ActionPerformed) {
                            navigator.navigate(ShoppingListScreenDestination) {
                                launchSingleTop = true
                            }
                        }
                    }
                }
            },
            navigator = navigator,
            viewModel = viewModel,
        )
    }
}

/** Signs that format the text (bold, links...), left out where the text is shown plainly. */
private val MARKDOWN_SIGNS = Regex("[*_~`#\\[\\]]")

@Composable
private fun RecipeDetailScreenContent(
    recipe: Recipe,
    state: RecipeDetailState,
    errorMessage: UiText?,
    isFavorite: Boolean,
    snackbarHostState: SnackbarHostState,
    onCookingModeClick: () -> Unit,
    onTimerClick: (minutes: Int) -> Unit,
    onFavoriteClick: () -> Unit,
    onAddToShoppingListClick: () -> Unit,
    navigator: DestinationsNavigator,
    viewModel: RecipeDetailViewModel,
) {
    val context = LocalContext.current
    RecipeDetailLayout(
        recipe = recipe,
        calculatedIngredients = state.calculatedIngredients,
        currentYield = state.currentYield,
        onDecreaseYield = {
            viewModel.decreaseYield()
        },
        onIncreaseYield = {
            viewModel.increaseYield()
        },
        onNavIconClick = {
            if (!navigator.popBackStack()) {
                (context as? Activity)?.finish()
            }
        },
        onDetailImageClick = {
            viewModel.showFullScreenImage()
        },
        onEditClick = {
            if (recipe.isNotEmpty()) {
                navigator.navigate(RecipeEditScreenDestination(recipe.id))
            }
        },
        onDeleteClick = {
            if (recipe.isNotEmpty()) {
                viewModel.deleteRecipe(recipe.id)
            }
        },
        shareText = viewModel.getShareText(),
        loading = state.loading,
        errorMessage = errorMessage,
        error = state.error,
        onKeywordClick = {
            navigator.navigate(
                RecipeListWithArgumentsScreenDestination(
                    categoryName = null,
                    keyword = it,
                ),
            )
        },
        onResetYield = {
            viewModel.resetYield()
        },
        isShowIngredientSyntaxIndicator = state.isShowIngredientSyntaxIndicator,
        getIngredientAt = viewModel::getIngredientAt,
        onCookingModeClick = if (recipe.instructions.isNotEmpty()) onCookingModeClick else null,
        onTimerClick = onTimerClick,
        isFavorite = isFavorite,
        onFavoriteClick = onFavoriteClick,
        snackbarHostState = snackbarHostState,
        onAddToShoppingListClick = onAddToShoppingListClick,
    )
}

@Composable
internal fun KeepScreenOn() {
    val context = LocalContext.current
    val activity = context.getActivity()
    val window = activity?.window
    DisposableEffect(Unit) {
        window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }
}

@Composable
fun RecipeDetailLayout(
    recipe: Recipe,
    calculatedIngredients: List<CalculatedIngredient>,
    currentYield: Int,
    onDecreaseYield: () -> Unit,
    onIncreaseYield: () -> Unit,
    onNavIconClick: () -> Unit,
    onDetailImageClick: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    shareText: String,
    loading: Boolean,
    errorMessage: UiText?,
    error: UiText?,
    onKeywordClick: (keyword: String) -> Unit,
    onResetYield: () -> Unit,
    isShowIngredientSyntaxIndicator: Boolean,
    getIngredientAt: (index: Int) -> String,
    onCookingModeClick: (() -> Unit)? = null,
    onTimerClick: ((minutes: Int) -> Unit)? = null,
    isFavorite: Boolean = false,
    onFavoriteClick: () -> Unit = {},
    snackbarHostState: SnackbarHostState? = null,
    onAddToShoppingListClick: (() -> Unit)? = null,
) {
    val scrollState = rememberScrollState()
    val density = LocalDensity.current
    val isContentShown = recipe.isNotEmpty() && error == null && !loading
    // The bar gets a background and the recipe name once the picture has scrolled away.
    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    val headerHeight = if (isLandscape) RecipeDetailHeaderHeightLandscape else RecipeDetailHeaderHeight
    val statusBarHeightPx = WindowInsets.statusBars.getTop(density)
    val headerHeightPx = with(density) { (headerHeight - 64.dp).toPx() } - statusBarHeightPx
    val isTopBarSolid by remember(isContentShown, headerHeightPx) {
        derivedStateOf { !isContentShown || scrollState.value > headerHeightPx }
    }
    val hasImage = recipe.imageOrigin.isNotBlank() && recipe.imageUrl.isNotBlank()

    StatusBarIconsOverPicture(overPicture = isContentShown && hasImage && !isTopBarSolid)

    Box(
        modifier =
            Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
    ) {
        if (loading) {
            Loader()
        }
        errorMessage?.let {
            if (!loading) {
                Text(
                    text = it.asString(),
                    modifier =
                        Modifier
                            .statusBarsPadding()
                            .padding(top = 64.dp)
                            .padding(horizontal = dimensionResource(id = R.dimen.padding_m)),
                )
            }
        }
        if (isContentShown) {
            Column(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState),
            ) {
                RecipeDetailImage(
                    imageUrl = recipe.imageUrl,
                    hasImage = hasImage,
                    onClick = onDetailImageClick,
                )
                RecipeTitle(name = recipe.name, category = recipe.category)
                if (recipe.description.isNotBlank()) {
                    Description(description = recipe.description)
                }
                if (recipe.keywords.isNotEmpty()) {
                    Keywords(keywords = recipe.keywords, onClick = onKeywordClick)
                }
                if (recipe.prepTime?.notZero() == true ||
                    recipe.cookTime?.notZero() == true ||
                    recipe.totalTime?.notZero() == true
                ) {
                    Meta(recipe.prepTime, recipe.cookTime, recipe.totalTime)
                }

                val currentRecipe by rememberUpdatedState(recipe)
                val currentCalculatedIngredients by rememberUpdatedState(calculatedIngredients)
                val currentYieldState by rememberUpdatedState(currentYield)
                val currentShowIndicator by rememberUpdatedState(isShowIngredientSyntaxIndicator)
                val currentOnDecreaseYield by rememberUpdatedState(onDecreaseYield)
                val currentOnIncreaseYield by rememberUpdatedState(onIncreaseYield)
                val currentOnResetYield by rememberUpdatedState(onResetYield)
                val currentGetIngredientAt by rememberUpdatedState(getIngredientAt)
                val currentOnCookingModeClick by rememberUpdatedState(onCookingModeClick)
                val currentOnTimerClick by rememberUpdatedState(onTimerClick)
                val currentOnAddToShoppingListClick by rememberUpdatedState(onAddToShoppingListClick)

                val ingredientsAndDetails =
                    remember {
                        movableContentOf {
                            if (currentRecipe.ingredients.isNotEmpty()) {
                                Ingredients(
                                    ingredients =
                                        currentCalculatedIngredients.ifEmpty {
                                            currentRecipe.ingredients.map { CalculatedIngredient(it.value, it.hasCorrectSyntax) }
                                        },
                                    onDecreaseYield = currentOnDecreaseYield,
                                    onIncreaseYield = currentOnIncreaseYield,
                                    onResetYield = currentOnResetYield,
                                    currentYield = currentYieldState,
                                    showResetButton = currentRecipe.yield != currentYieldState,
                                    isShowIngredientSyntaxIndicator = currentShowIndicator,
                                    getIngredientAt = currentGetIngredientAt,
                                    onAddToShoppingListClick = currentOnAddToShoppingListClick,
                                )
                            }
                            if (currentRecipe.tools.isNotEmpty()) {
                                Tools(tools = currentRecipe.tools)
                            }
                        }
                    }
                val instructionsContent =
                    remember {
                        movableContentOf {
                            if (currentRecipe.instructions.isNotEmpty()) {
                                Instructions(
                                    instructions = currentRecipe.instructions,
                                    onCookingModeClick = currentOnCookingModeClick,
                                    onTimerClick = currentOnTimerClick,
                                )
                            }
                            if (currentRecipe.nutrition != null) {
                                Nutrition(currentRecipe.nutrition!!)
                            }
                        }
                    }

                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    val hasIngredientsOrTools = recipe.ingredients.isNotEmpty() || recipe.tools.isNotEmpty()
                    val hasInstructionsOrNutrition = recipe.instructions.isNotEmpty() || recipe.nutrition != null

                    if (maxWidth >= 600.dp && hasIngredientsOrTools && hasInstructionsOrNutrition) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                ingredientsAndDetails()
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                instructionsContent()
                            }
                        }
                    } else {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            ingredientsAndDetails()
                            instructionsContent()
                        }
                    }
                }
                Gap(size = dimensionResource(id = R.dimen.padding_l))
            }
        }
        RecipeDetailTopBar(
            recipe = recipe,
            isSolid = isTopBarSolid,
            onNavIconClick = onNavIconClick,
            onEditClick = onEditClick,
            onDeleteClick = onDeleteClick,
            shareText = shareText,
            modifier = Modifier.align(Alignment.TopCenter),
            isFavorite = isFavorite,
            onFavoriteClick = onFavoriteClick,
        )
        snackbarHostState?.let {
            SnackbarHost(
                hostState = it,
                modifier =
                    Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding(),
            )
        }
    }
}

/**
 * Light status bar icons while they sit on the darkened top of the picture,
 * back to the theme's own colors otherwise.
 */
@Composable
private fun StatusBarIconsOverPicture(overPicture: Boolean) {
    val view = LocalView.current
    val isLightTheme = MaterialTheme.colorScheme.background.luminance() > 0.5f
    if (view.isInEditMode) return
    DisposableEffect(overPicture, isLightTheme) {
        val window = view.context.getActivity()?.window
        val controller = window?.let { WindowCompat.getInsetsController(it, view) }
        controller?.isAppearanceLightStatusBars = isLightTheme && !overPicture
        onDispose {
            controller?.isAppearanceLightStatusBars = isLightTheme
        }
    }
}

@PreviewScreenSizes
@Composable
private fun RecipeDetailLayoutPreview() {
    val recipe =
        emptyRecipe().copy(
            id = "1",
            name = "Lorem ipsum",
            description = "Lorem ipsum dolor sit amet",
            url = "https://www.example.com",
            imageUrl = "aurelien_lemasson_theobald_x00czbt4dfk_unsplash",
            category = "Lorem ipsum",
            yield = 2,
            cookTime = Duration.parse("PT0H35M0S"),
            totalTime = Duration.parse("PT1H50M0S"),
            tools =
                List(1) {
                    Tool(id = it, value = "Lorem ipsum")
                },
            ingredients =
                List(2) {
                    Ingredient(id = it, value = "Lorem ipsum", hasCorrectSyntax = it != 1)
                },
            instructions =
                List(1) {
                    Instruction(
                        id = it,
                        value =
                            """Lorem ipsum dolor sit amet, consetetur sadipscing elitr, sed diam nonumy
                        |eirmod tempor invidunt ut labore et dolore magna aliquyam erat, sed diam
                        |voluptua. At vero eos et accusam et justo duo dolores et ea rebum. Stet
                        |clita kasd gubergren, no sea takimata sanctus est Lorem ipsum dolor sit
                        |amet.
                            """.trimMargin(),
                    )
                },
        )
    NextcloudCookbookTheme {
        RecipeDetailLayout(
            recipe = recipe,
            calculatedIngredients = emptyList(),
            currentYield = 2,
            onDecreaseYield = {},
            onIncreaseYield = {},
            onNavIconClick = {},
            onDetailImageClick = {},
            onEditClick = {},
            onDeleteClick = {},
            shareText = "",
            loading = false,
            errorMessage = null,
            error = null,
            onKeywordClick = {},
            onResetYield = {},
            isShowIngredientSyntaxIndicator = true,
            getIngredientAt = { "" },
        )
    }
}
