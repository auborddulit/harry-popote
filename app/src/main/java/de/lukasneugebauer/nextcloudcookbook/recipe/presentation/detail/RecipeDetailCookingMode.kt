package de.lukasneugebauer.nextcloudcookbook.recipe.presentation.detail

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ShoppingBasket
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.colintheshots.twain.MarkdownText
import de.lukasneugebauer.nextcloudcookbook.R
import de.lukasneugebauer.nextcloudcookbook.core.presentation.components.pluralResource
import de.lukasneugebauer.nextcloudcookbook.core.presentation.ui.theme.NextcloudCookbookTheme
import de.lukasneugebauer.nextcloudcookbook.recipe.domain.model.Instruction

/**
 * Cooking mode: every step stays in the list, the current one is framed and written big,
 * the ones before are ticked. "Previous" / "Next" move along, touching a step jumps to it,
 * and the screen stays on (see [KeepScreenOn]).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun CookingMode(
    recipeName: String,
    instructions: List<Instruction>,
    ingredients: List<String>,
    currentYield: Int,
    snackbarHostState: SnackbarHostState,
    onTimerClick: (minutes: Int) -> Unit,
    onClose: () -> Unit,
) {
    var currentStep by rememberSaveable { mutableIntStateOf(0) }
    var showIngredients by rememberSaveable { mutableStateOf(false) }
    // Kept while the list of ingredients is closed and opened again.
    val checkedIngredients = remember(ingredients) { mutableStateListOf<Int>() }
    val listState = rememberLazyListState()
    val lastStep = instructions.lastIndex

    KeepScreenOn()
    BackHandler(onBack = onClose)

    LaunchedEffect(currentStep) {
        // The step before stays partly visible above, to keep one's bearings.
        listState.animateScrollToItem((currentStep - 1).coerceAtLeast(0))
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = recipeName,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onClose) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = stringResource(id = R.string.recipe_cooking_mode_close),
                        )
                    }
                },
                actions = {
                    if (ingredients.isNotEmpty()) {
                        OutlinedButton(
                            onClick = { showIngredients = true },
                            modifier = Modifier.padding(end = 8.dp),
                            contentPadding = ButtonDefaults.ButtonWithIconContentPadding,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ShoppingBasket,
                                contentDescription = null,
                                modifier = Modifier.size(ButtonDefaults.IconSize),
                            )
                            Text(
                                text = stringResource(id = R.string.recipe_ingredients),
                                modifier = Modifier.padding(start = ButtonDefaults.IconSpacing),
                            )
                        }
                    }
                },
                colors =
                    TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                        scrolledContainerColor = MaterialTheme.colorScheme.background,
                    ),
            )
        },
        bottomBar = {
            CookingModeButtons(
                isFirst = currentStep == 0,
                isLast = currentStep >= lastStep,
                onPrevious = { currentStep = (currentStep - 1).coerceAtLeast(0) },
                onNext = {
                    if (currentStep >= lastStep) onClose() else currentStep += 1
                },
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        LazyColumn(
            state = listState,
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            contentPadding =
                PaddingValues(
                    horizontal = dimensionResource(id = R.dimen.padding_s),
                    vertical = dimensionResource(id = R.dimen.padding_s),
                ),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            itemsIndexed(items = instructions, key = { index, _ -> index }) { index, instruction ->
                if (index == currentStep) {
                    CurrentStep(
                        number = index + 1,
                        text = instruction.value,
                        onTimerClick = onTimerClick,
                    )
                } else {
                    OtherStep(
                        number = index + 1,
                        text = instruction.value,
                        done = index < currentStep,
                        onClick = { currentStep = index },
                    )
                }
            }
        }
    }

    if (showIngredients) {
        ModalBottomSheet(onDismissRequest = { showIngredients = false }) {
            Text(
                text = pluralResource(R.plurals.recipe_ingredients_servings, currentYield, currentYield),
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
                style = MaterialTheme.typography.titleLarge,
            )
            LazyColumn(
                contentPadding = PaddingValues(bottom = 24.dp),
            ) {
                itemsIndexed(items = ingredients) { index, ingredient ->
                    val checked = checkedIngredients.contains(index)
                    Row(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .toggleable(
                                    value = checked,
                                    role = Role.Checkbox,
                                    onValueChange = {
                                        if (checked) checkedIngredients.remove(index) else checkedIngredients.add(index)
                                    },
                                ).padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Checkbox(checked = checked, onCheckedChange = null, modifier = Modifier.padding(12.dp))
                        Text(
                            text = ingredient,
                            style = MaterialTheme.typography.bodyLarge,
                            color =
                                if (checked) {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CurrentStep(
    number: Int,
    text: String,
    onTimerClick: (minutes: Int) -> Unit,
) {
    val fontScale = LocalDensity.current.fontScale
    Surface(
        modifier =
            Modifier
                .fillMaxWidth()
                .border(BorderStroke(2.dp, MaterialTheme.colorScheme.primary), MaterialTheme.shapes.medium),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                StepNumber(number = number, filled = true)
                Text(
                    text = stringResource(id = R.string.recipe_cooking_mode_current),
                    modifier = Modifier.padding(start = 12.dp),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                )
            }
            MarkdownText(
                markdown = text,
                modifier =
                    Modifier
                        .padding(top = 12.dp)
                        .fillMaxWidth(),
                fontSize = CURRENT_STEP_FONT_SIZE * fontScale,
                style = MaterialTheme.typography.headlineSmall.copy(color = LocalContentColor.current),
            )
            StepTimerButtons(
                stepText = text,
                onTimerClick = onTimerClick,
                modifier = Modifier.padding(top = 12.dp),
                highlighted = true,
            )
        }
    }
}

@Composable
private fun OtherStep(
    number: Int,
    text: String,
    done: Boolean,
    onClick: () -> Unit,
) {
    val stepWord = stringResource(R.string.recipe_form_step)
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .clickable(onClickLabel = stringResource(id = R.string.recipe_cooking_mode_go_to_step)) { onClick() }
                .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Box(modifier = Modifier.padding(top = 2.dp)) {
            if (done) {
                Box(
                    modifier =
                        Modifier
                            .size(StepNumberSize)
                            .border(1.5.dp, MaterialTheme.colorScheme.onSurfaceVariant, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Check,
                        contentDescription = "$stepWord $number",
                        modifier = Modifier.size(18.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                StepNumber(number = number, filled = false)
            }
        }
        Text(
            text = text,
            modifier = Modifier.padding(start = 12.dp, top = 4.dp),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = if (done) 2 else 4,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun StepNumber(
    number: Int,
    filled: Boolean,
) {
    val stepWord = stringResource(R.string.recipe_form_step)
    Box(
        modifier =
            Modifier
                .size(StepNumberSize * LocalDensity.current.fontScale.coerceAtLeast(1f))
                .then(
                    if (filled) {
                        Modifier.background(MaterialTheme.colorScheme.primary, CircleShape)
                    } else {
                        Modifier.border(1.5.dp, MaterialTheme.colorScheme.onSurfaceVariant, CircleShape)
                    },
                ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "$number",
            modifier = Modifier.clearAndSetSemantics { contentDescription = "$stepWord $number" },
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = if (filled) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun CookingModeButtons(
    isFirst: Boolean,
    isLast: Boolean,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background)
                .navigationBarsPadding()
                .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        OutlinedButton(
            onClick = onPrevious,
            enabled = !isFirst,
            modifier =
                Modifier
                    .weight(1f)
                    .heightIn(min = 56.dp),
            shape = MaterialTheme.shapes.medium,
        ) {
            Text(text = stringResource(id = R.string.recipe_cooking_mode_previous), maxLines = 1)
        }
        Button(
            onClick = onNext,
            modifier =
                Modifier
                    .weight(1.4f)
                    .heightIn(min = 56.dp),
            shape = MaterialTheme.shapes.medium,
        ) {
            Text(
                text =
                    stringResource(
                        id = if (isLast) R.string.recipe_cooking_mode_done else R.string.recipe_cooking_mode_next,
                    ),
                maxLines = 1,
            )
        }
    }
}

private val StepNumberSize = 32.dp
private val CURRENT_STEP_FONT_SIZE = 24.sp

@PreviewLightDark
@Composable
private fun CookingModePreview() {
    NextcloudCookbookTheme {
        CookingMode(
            recipeName = "Gratin dauphinois",
            instructions =
                listOf(
                    "Préchauffez le four à 180 °C. Beurrez un plat à gratin.",
                    "Épluchez les pommes de terre et coupez-les en fines rondelles.",
                    "Faites chauffer le lait et la crème 5 min avec l'ail écrasé.",
                    "Enfournez et laissez cuire 1 h 15.",
                ).mapIndexed { index, value -> Instruction(id = index, value = value) },
            ingredients = listOf("1,2 kg de pommes de terre", "50 cl de lait"),
            currentYield = 6,
            snackbarHostState = remember { SnackbarHostState() },
            onTimerClick = {},
            onClose = {},
        )
    }
}
