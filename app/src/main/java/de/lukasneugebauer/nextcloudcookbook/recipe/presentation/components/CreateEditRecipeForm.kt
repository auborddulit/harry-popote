package de.lukasneugebauer.nextcloudcookbook.recipe.presentation.components

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.content.FileProvider
import de.lukasneugebauer.nextcloudcookbook.R
import de.lukasneugebauer.nextcloudcookbook.category.domain.model.Category
import de.lukasneugebauer.nextcloudcookbook.core.presentation.ui.theme.NextcloudCookbookTheme
import de.lukasneugebauer.nextcloudcookbook.core.util.UiText
import de.lukasneugebauer.nextcloudcookbook.recipe.domain.model.DurationComponents
import de.lukasneugebauer.nextcloudcookbook.recipe.domain.model.Recipe
import de.lukasneugebauer.nextcloudcookbook.recipe.presentation.detail.BANNER_MARGIN
import io.github.auborddulit.kit.BandeauHote
import io.github.auborddulit.kit.EnTeteSecondaire
import io.github.auborddulit.kit.montrer
import kotlinx.coroutines.launch
import java.io.File

@Composable
fun CreateEditRecipeForm(
    recipe: Recipe,
    prepTime: DurationComponents,
    cookTime: DurationComponents,
    totalTime: DurationComponents,
    categories: List<Category>,
    keywords: Set<String>,
    @StringRes title: Int,
    onNavIconClick: () -> Unit,
    onNameChanged: (name: String) -> Unit,
    onDescriptionChanged: (description: String) -> Unit,
    onUrlChanged: (url: String) -> Unit,
    onImageOriginChanged: (imageUrl: String) -> Unit,
    onUploadImage: (uri: Uri) -> Unit,
    isImageUploading: Boolean,
    imageUploadError: UiText?,
    onClearImageUploadError: () -> Unit,
    onImageUploadError: (Int) -> Unit,
    onPrepTimeChanged: (time: DurationComponents) -> Unit,
    onCookTimeChanged: (time: DurationComponents) -> Unit,
    onTotalTimeChanged: (time: DurationComponents) -> Unit,
    onCategoryChanged: (category: String) -> Unit,
    onKeywordsChanged: (keywords: Set<String>) -> Unit,
    onYieldChanged: (yield: String) -> Unit,
    onIngredientChanged: (index: Int, ingredient: String) -> Unit,
    onIngredientDeleted: (index: Int) -> Unit,
    onAddIngredient: () -> Unit,
    onSwapIngredient: (fromIndex: Int, toIndex: Int) -> Unit,
    onCaloriesChanged: (calories: String) -> Unit,
    onCarbohydrateContentChanged: (carbohydrateContent: String) -> Unit,
    onCholesterolContentChanged: (cholesterolContent: String) -> Unit,
    onFatContentChanged: (fatContent: String) -> Unit,
    onFiberContentChanged: (fiberContent: String) -> Unit,
    onProteinContentChanged: (proteinContent: String) -> Unit,
    onSaturatedFatContentChanged: (saturatedFatContent: String) -> Unit,
    onServingSizeChanged: (servingSize: String) -> Unit,
    onSodiumContentChanged: (sodiumContent: String) -> Unit,
    onSugarContentChanged: (sugarContent: String) -> Unit,
    onTransFatContentChanged: (transFatContent: String) -> Unit,
    onUnsaturatedFatContentChanged: (unsaturatedFatContent: String) -> Unit,
    onToolChanged: (index: Int, tool: String) -> Unit,
    onToolDeleted: (index: Int) -> Unit,
    onAddTool: () -> Unit,
    onSwapTool: (fromIndex: Int, toIndex: Int) -> Unit,
    onInstructionChanged: (index: Int, instruction: String) -> Unit,
    onInstructionDeleted: (index: Int) -> Unit,
    onAddInstruction: () -> Unit,
    onSwapInstruction: (fromIndex: Int, toIndex: Int) -> Unit,
    onSaveClick: () -> Unit,
    snackbarHost: @Composable () -> Unit = {},
    /** Banners of the form: no browser for the image search, a failed save. */
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val noBrowserMessage = stringResource(id = R.string.recipe_form_web_image_no_browser)
    val scrollState = rememberScrollState()
    var cameraImageUri by remember { mutableStateOf<Uri?>(null) }

    val takePictureLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
            if (success) {
                cameraImageUri?.let { uri ->
                    onUploadImage(uri)
                }
            }
        }

    fun launchCamera() {
        runCatching {
            createRecipeImageUri(context)
        }.onSuccess { uri ->
            cameraImageUri = uri
            takePictureLauncher.launch(uri)
        }.onFailure {
            onImageUploadError(R.string.error_image_processing_failed)
        }
    }

    val pickImageLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            uri?.let {
                onUploadImage(it)
            }
        }

    fun requestCameraImage() {
        launchCamera()
    }

    Scaffold(
        topBar = {
            RecipeEditTopBar(
                title = stringResource(id = title),
                onNavIconClick = onNavIconClick,
                onSaveClick = onSaveClick,
            )
        },
        snackbarHost = {
            BandeauHote(etat = snackbarHostState, modifier = Modifier.padding(bottom = BANNER_MARGIN))
            snackbarHost()
        },
    ) { innerPadding ->
        Column(
            modifier =
                Modifier
                    .padding(innerPadding)
                    .verticalScroll(scrollState),
        ) {
            val modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = dimensionResource(id = R.dimen.padding_m))
                    .padding(bottom = dimensionResource(id = R.dimen.padding_m))

            Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.padding_s)))
            RecipeFormImage(
                recipe = recipe,
                isImageUploading = isImageUploading,
                onPickImageClick = {
                    pickImageLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                    )
                },
                onTakePhotoClick = {
                    requestCameraImage()
                },
                onWebImageChosen = { url ->
                    onClearImageUploadError()
                    onImageOriginChanged(url)
                },
                onNoBrowser = {
                    scope.launch {
                        snackbarHostState.montrer(message = noBrowserMessage, long = true)
                    }
                },
                modifier = modifier,
            )
            ImageOrigin(
                recipe = recipe,
                modifier = modifier,
                imageUploadError = imageUploadError,
                onImageOriginChanged = { newImageOrigin ->
                    onClearImageUploadError()
                    onImageOriginChanged(newImageOrigin)
                },
            )
            FormSectionTitle(text = stringResource(id = R.string.recipe_form_general))
            Name(
                recipe = recipe,
                modifier = modifier,
                onNameChanged = onNameChanged,
            )
            Description(
                recipe = recipe,
                modifier = modifier,
                onDescriptionChanged = onDescriptionChanged,
            )
            Category(
                recipe = recipe,
                categories = categories,
                onCategoryChange = onCategoryChanged,
            )
            Keywords(
                recipe = recipe,
                keywords = keywords,
                onKeywordsChange = onKeywordsChanged,
            )
            Yield(
                recipe = recipe,
                modifier = modifier,
                onYieldChanged = onYieldChanged,
            )
            Url(
                recipe = recipe,
                modifier = modifier,
                onUrlChanged = onUrlChanged,
            )
            FormSectionTitle(text = stringResource(id = R.string.recipe_form_times))
            PrepTime(
                prepTime = prepTime,
                modifier = modifier,
                onPrepTimeChange = onPrepTimeChanged,
            )
            CookTime(
                cookTime = cookTime,
                modifier = modifier,
                onCookTimeChange = onCookTimeChanged,
            )
            TotalTime(
                totalTime = totalTime,
                modifier = modifier,
                onTotalTimeChange = onTotalTimeChanged,
            )
            Ingredients(
                recipe = recipe,
                onIngredientChanged = onIngredientChanged,
                onIngredientDeleted = onIngredientDeleted,
                onAddIngredient = onAddIngredient,
                onSwapIngredient = onSwapIngredient,
            )
            Instructions(
                recipe = recipe,
                onInstructionChanged = onInstructionChanged,
                onInstructionDeleted = onInstructionDeleted,
                onAddInstruction = onAddInstruction,
                onSwapInstruction = onSwapInstruction,
            )
            Tools(
                recipe = recipe,
                onToolChanged = onToolChanged,
                onToolDeleted = onToolDeleted,
                onAddTool = onAddTool,
                onSwapTool = onSwapTool,
            )
            Nutritions(
                recipe = recipe,
                modifier = modifier,
                onCaloriesChanged = onCaloriesChanged,
                onCarbohydrateContentChanged = onCarbohydrateContentChanged,
                onCholesterolContentChanged = onCholesterolContentChanged,
                onFatContentChanged = onFatContentChanged,
                onFiberContentChanged = onFiberContentChanged,
                onProteinContentChanged = onProteinContentChanged,
                onSaturatedFatContentChanged = onSaturatedFatContentChanged,
                onServingSizeChanged = onServingSizeChanged,
                onSodiumContentChanged = onSodiumContentChanged,
                onSugarContentChanged = onSugarContentChanged,
                onTransFatContentChanged = onTransFatContentChanged,
                onUnsaturatedFatContentChanged = onUnsaturatedFatContentChanged,
            )
            Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.padding_l)))
        }
    }
}

@Composable
internal fun RecipeEditTopBar(
    title: String,
    onNavIconClick: () -> Unit,
    onSaveClick: () -> Unit,
) {
    EnTeteSecondaire(
        titre = title,
        onRetour = onNavIconClick,
        actions = {
            Button(
                onClick = onSaveClick,
                modifier = Modifier.padding(end = dimensionResource(id = R.dimen.padding_s)),
            ) {
                Text(text = stringResource(R.string.common_save))
            }
        },
    )
}

internal fun createRecipeImageUri(context: Context): Uri {
    val imagesDir =
        File(context.cacheDir, "recipe_images").apply {
            mkdirs()
        }
    val imageFile = File.createTempFile("recipe-image-", ".jpg", imagesDir)

    return FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        imageFile,
    )
}

@Preview
@Composable
private fun CreateEditRecipeFormPreview() {
    NextcloudCookbookTheme {
        CreateEditRecipeForm(
            recipe = MockedRecipe,
            prepTime = DurationComponents("0", "25"),
            cookTime = DurationComponents("1", "50"),
            totalTime = DurationComponents("2", "15"),
            categories = MockedCategories,
            keywords = emptySet(),
            title = R.string.recipe_new,
            onNavIconClick = {},
            onNameChanged = {},
            onDescriptionChanged = {},
            onUrlChanged = {},
            onImageOriginChanged = {},
            onUploadImage = {},
            isImageUploading = false,
            imageUploadError = null,
            onClearImageUploadError = {},
            onImageUploadError = {},
            onPrepTimeChanged = {},
            onCookTimeChanged = {},
            onTotalTimeChanged = {},
            onCategoryChanged = {},
            onKeywordsChanged = {},
            onYieldChanged = {},
            onIngredientChanged = { _, _ -> },
            onIngredientDeleted = {},
            onAddIngredient = {},
            onSwapIngredient = { _, _ -> },
            onCaloriesChanged = {},
            onCarbohydrateContentChanged = {},
            onCholesterolContentChanged = {},
            onFatContentChanged = {},
            onFiberContentChanged = {},
            onProteinContentChanged = {},
            onSaturatedFatContentChanged = {},
            onServingSizeChanged = {},
            onSodiumContentChanged = {},
            onSugarContentChanged = {},
            onTransFatContentChanged = {},
            onUnsaturatedFatContentChanged = {},
            onToolChanged = { _, _ -> },
            onToolDeleted = {},
            onAddTool = {},
            onSwapTool = { _, _ -> },
            onInstructionChanged = { _, _ -> },
            onInstructionDeleted = {},
            onAddInstruction = {},
            onSwapInstruction = { _, _ -> },
            onSaveClick = {},
        )
    }
}
