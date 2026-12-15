package de.lukasneugebauer.nextcloudcookbook.recipe.presentation.detail

import android.app.Activity
import android.view.WindowManager
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.movableContentOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.annotation.parameters.DeepLink
import com.ramcosta.composedestinations.generated.destinations.RecipeEditScreenDestination
import com.ramcosta.composedestinations.generated.destinations.RecipeListWithArgumentsScreenDestination
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import de.lukasneugebauer.nextcloudcookbook.R
import de.lukasneugebauer.nextcloudcookbook.core.presentation.MainGraph
import de.lukasneugebauer.nextcloudcookbook.core.presentation.components.Gap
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
import de.lukasneugebauer.nextcloudcookbook.recipe.util.emptyRecipe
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
    val context = LocalContext.current
    val state by viewModel.state.collectAsState()
    val recipe by remember { derivedStateOf { state.data ?: emptyRecipe() } }
    val errorMessage by remember { derivedStateOf { state.error } }

    if (viewModel.stayAwake) {
        KeepScreenOn()
    }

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
        onFabClick = {
            if (recipe.isNotEmpty()) {
                navigator.navigate(RecipeEditScreenDestination(recipe.id))
            }
        },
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
    onFabClick: () -> Unit,
    loading: Boolean,
    errorMessage: UiText?,
    error: UiText?,
    onKeywordClick: (keyword: String) -> Unit,
    onResetYield: () -> Unit,
    isShowIngredientSyntaxIndicator: Boolean,
    getIngredientAt: (index: Int) -> String,
) {
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(rememberTopAppBarState())

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            RecipeDetailTopBar(
                recipe = recipe,
                onNavIconClick = onNavIconClick,
                onEditClick = onEditClick,
                onDeleteClick = onDeleteClick,
                scrollBehavior = scrollBehavior,
                shareText = shareText,
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onFabClick,
            ) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = stringResource(id = R.string.common_edit),
                )
            }
        },
    ) { innerPadding ->
        if (loading) {
            Loader()
        }
        errorMessage?.let {
            if (!loading) {
                Text(text = it.asString())
            }
        }
        if (recipe.isNotEmpty() && error == null && !loading) {
            Column(
                modifier =
                    Modifier
                        .padding(innerPadding)
                        .verticalScroll(rememberScrollState()),
            ) {
                if (recipe.imageOrigin.isNotBlank() && recipe.imageUrl.isNotBlank()) {
                    RecipeDetailImage(recipe.imageUrl, onClick = onDetailImageClick)
                }
                if (recipe.keywords.isNotEmpty()) {
                    Keywords(keywords = recipe.keywords, onClick = onKeywordClick)
                }
                if (recipe.description.isNotBlank()) {
                    Description(description = recipe.description)
                }
                if (recipe.prepTime?.notZero() == true ||
                    recipe.cookTime?.notZero() == true ||
                    recipe.totalTime?.notZero() == true
                ) {
                    Meta(recipe.prepTime, recipe.cookTime, recipe.totalTime)
                }
                if (recipe.category.isNotEmpty()) {
                    Category(category = recipe.category)
                }

                val currentRecipe by rememberUpdatedState(recipe)
                val currentCalculatedIngredients by rememberUpdatedState(calculatedIngredients)
                val currentYieldState by rememberUpdatedState(currentYield)
                val currentShowIndicator by rememberUpdatedState(isShowIngredientSyntaxIndicator)
                val currentOnDecreaseYield by rememberUpdatedState(onDecreaseYield)
                val currentOnIncreaseYield by rememberUpdatedState(onIncreaseYield)
                val currentOnResetYield by rememberUpdatedState(onResetYield)
                val currentGetIngredientAt by rememberUpdatedState(getIngredientAt)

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
                                )
                            }
                            if (currentRecipe.nutrition != null) {
                                Nutrition(currentRecipe.nutrition!!)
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
                                Instructions(instructions = currentRecipe.instructions)
                            }
                        }
                    }

                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    val hasIngredientsOrDetails = recipe.ingredients.isNotEmpty() || recipe.nutrition != null || recipe.tools.isNotEmpty()
                    val hasInstructions = recipe.instructions.isNotEmpty()

                    if (maxWidth >= 600.dp && hasIngredientsOrDetails && hasInstructions) {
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
                Gap(size = dimensionResource(id = R.dimen.padding_s))
                Gap(size = dimensionResource(id = R.dimen.fab_offset))
            }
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
            onFabClick = {},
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
