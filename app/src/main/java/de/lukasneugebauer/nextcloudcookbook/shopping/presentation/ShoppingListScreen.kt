package de.lukasneugebauer.nextcloudcookbook.shopping.presentation

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.ramcosta.composedestinations.annotation.Destination
import de.lukasneugebauer.nextcloudcookbook.R
import de.lukasneugebauer.nextcloudcookbook.core.domain.state.LocalAppState
import de.lukasneugebauer.nextcloudcookbook.core.presentation.MainGraph
import de.lukasneugebauer.nextcloudcookbook.core.presentation.ui.theme.NextcloudCookbookTheme
import de.lukasneugebauer.nextcloudcookbook.shopping.domain.ShoppingItem
import de.lukasneugebauer.nextcloudcookbook.shopping.domain.ShoppingRecipe
import kotlinx.coroutines.launch
import timber.log.Timber

@Destination<MainGraph>
@Composable
fun AnimatedVisibilityScope.ShoppingListScreen(viewModel: ShoppingListViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    val sendDialog by viewModel.sendDialog.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val scope = rememberCoroutineScope()
    val newListName = stringResource(id = R.string.shopping_new_list_name)

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            scope.launch {
                snackbarHostState.currentSnackbarData?.dismiss()
                when (event) {
                    is ShoppingListEvent.Sent -> {
                        val result =
                            snackbarHostState.showSnackbar(
                                message =
                                    context.resources.getQuantityString(
                                        R.plurals.shopping_sent,
                                        event.count,
                                        event.count,
                                        event.listName,
                                    ),
                                actionLabel = context.getString(R.string.shopping_open),
                                duration = SnackbarDuration.Long,
                            )
                        if (result == SnackbarResult.ActionPerformed) {
                            try {
                                uriHandler.openUri(event.webAppUrl)
                            } catch (e: Exception) {
                                Timber.e(e)
                            }
                        }
                    }
                    ShoppingListEvent.SendFailed ->
                        snackbarHostState.showSnackbar(
                            message = context.getString(R.string.shopping_send_failed),
                            duration = SnackbarDuration.Long,
                        )
                }
            }
        }
    }

    ShoppingListContent(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onCheckedChange = viewModel::setChecked,
        onYieldChange = viewModel::setYield,
        onRemoveRecipe = viewModel::removeRecipe,
        onClear = viewModel::clear,
        onSendClick = viewModel::openSendDialog,
    )

    SendDialog(
        state = sendDialog,
        toBuyCount = uiState.toBuy.size,
        inBasketCount = uiState.inBasket.size,
        newListName = newListName,
        onRetry = viewModel::openSendDialog,
        onDismiss = viewModel::closeSendDialog,
        onSend = { list, withoutBasket -> viewModel.send(list, newListName, withoutBasket) },
    )
}

@Composable
fun ShoppingListContent(
    uiState: ShoppingListUiState,
    snackbarHostState: SnackbarHostState,
    onCheckedChange: (item: ShoppingItem, checked: Boolean) -> Unit,
    onYieldChange: (recipeId: String, chosenYield: Int) -> Unit,
    onRemoveRecipe: (recipeId: String) -> Unit,
    onClear: () -> Unit,
    onSendClick: () -> Unit,
) {
    var showEditSheet by rememberSaveable { mutableStateOf(false) }
    var showClearDialog by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(uiState.isEmpty) {
        if (uiState.isEmpty) showEditSheet = false
    }

    Scaffold(
        topBar = {
            ShoppingListTopBar(
                showMenu = !uiState.isEmpty,
                onClearClick = { showClearDialog = true },
            )
        },
        bottomBar = {
            if (!uiState.isEmpty) {
                Button(
                    onClick = onSendClick,
                    enabled = uiState.toBuy.isNotEmpty() || uiState.inBasket.isNotEmpty(),
                    shape = RoundedCornerShape(12.dp),
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(dimensionResource(id = R.dimen.padding_m))
                            .heightIn(min = 52.dp),
                ) {
                    Icon(imageVector = Icons.Outlined.CloudUpload, contentDescription = null)
                    Text(
                        text = stringResource(id = R.string.shopping_send),
                        modifier = Modifier.padding(start = 12.dp),
                        style = MaterialTheme.typography.titleSmall,
                    )
                }
            }
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        if (uiState.isEmpty) {
            EmptyShoppingList(modifier = Modifier.padding(innerPadding))
        } else {
            ShoppingListItems(
                uiState = uiState,
                onCheckedChange = onCheckedChange,
                onEditClick = { showEditSheet = true },
                modifier = Modifier.padding(innerPadding),
            )
        }
    }

    if (showEditSheet && uiState.recipes.isNotEmpty()) {
        ShoppingRecipesSheet(
            recipes = uiState.recipes,
            onYieldChange = onYieldChange,
            onRemoveRecipe = onRemoveRecipe,
            onDismiss = { showEditSheet = false },
        )
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text(text = stringResource(id = R.string.shopping_clear_confirm)) },
            confirmButton = {
                TextButton(onClick = {
                    showClearDialog = false
                    onClear()
                }) {
                    Text(text = stringResource(id = R.string.shopping_clear_button))
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text(text = stringResource(id = R.string.common_cancel))
                }
            },
        )
    }
}

@Composable
private fun ShoppingListTopBar(
    showMenu: Boolean,
    onClearClick: () -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    TopAppBar(
        title = { Text(text = stringResource(id = R.string.common_shopping)) },
        actions = {
            if (showMenu) {
                Box {
                    IconButton(onClick = { expanded = true }) {
                        Icon(imageVector = Icons.Outlined.MoreVert, contentDescription = stringResource(id = R.string.common_more))
                    }
                    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        DropdownMenuItem(
                            text = { Text(text = stringResource(id = R.string.shopping_clear)) },
                            onClick = {
                                expanded = false
                                onClearClick()
                            },
                        )
                    }
                }
            }
        },
        colors =
            TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.background,
                scrolledContainerColor = MaterialTheme.colorScheme.background,
            ),
    )
}

@Composable
private fun EmptyShoppingList(modifier: Modifier = Modifier) {
    Column(
        modifier =
            modifier
                .fillMaxSize()
                .padding(horizontal = 32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            imageVector = Icons.Outlined.ShoppingCart,
            contentDescription = null,
            modifier = Modifier.size(56.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = stringResource(id = R.string.shopping_empty_title),
            modifier = Modifier.padding(top = 16.dp),
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
        )
        Text(
            text = stringResource(id = R.string.shopping_empty_text),
            modifier = Modifier.padding(top = 8.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun ShoppingListItems(
    uiState: ShoppingListUiState,
    onCheckedChange: (item: ShoppingItem, checked: Boolean) -> Unit,
    onEditClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val lazyListState = rememberLazyListState()
    val appState = LocalAppState.current
    LaunchedEffect(appState.scrollToTopEvent) {
        if (appState.scrollToTopEvent > 0L) {
            lazyListState.animateScrollToItem(0)
        }
    }

    LazyColumn(
        state = lazyListState,
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = dimensionResource(id = R.dimen.padding_m)),
    ) {
        item(key = "recipes", contentType = "recipes") {
            RecipesSummary(recipes = uiState.recipes, onEditClick = onEditClick)
        }
        if (uiState.toBuy.isNotEmpty()) {
            item(key = "to_buy", contentType = "header") {
                SectionTitle(text = stringResource(id = R.string.shopping_to_buy, uiState.toBuy.size))
            }
            items(items = uiState.toBuy, key = { "buy-" + it.key }, contentType = { "item" }) { item ->
                ShoppingItemRow(item = item, checked = false, onCheckedChange = { onCheckedChange(item, it) })
            }
        }
        if (uiState.inBasket.isNotEmpty()) {
            item(key = "in_basket", contentType = "header") {
                SectionTitle(text = stringResource(id = R.string.shopping_in_basket, uiState.inBasket.size))
            }
            items(items = uiState.inBasket, key = { "basket-" + it.key }, contentType = { "item" }) { item ->
                ShoppingItemRow(item = item, checked = true, onCheckedChange = { onCheckedChange(item, it) })
            }
        }
    }
}

/** The recipes in the list with their servings, and the way to change them. */
@Composable
private fun RecipesSummary(
    recipes: List<ShoppingRecipe>,
    onEditClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(horizontal = dimensionResource(id = R.dimen.padding_m), vertical = 8.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Row(
                modifier =
                    Modifier
                        .weight(1f)
                        .horizontalScroll(rememberScrollState())
                        .padding(start = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                recipes.forEach { recipe ->
                    Text(
                        text = "${recipe.name} · ${recipe.chosenYield}",
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                    )
                }
            }
            TextButton(onClick = onEditClick) {
                Text(text = stringResource(id = R.string.common_edit))
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        modifier =
            Modifier
                .padding(horizontal = dimensionResource(id = R.dimen.padding_m))
                .padding(top = 16.dp, bottom = 4.dp)
                .semantics { heading() },
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun ShoppingItemRow(
    item: ShoppingItem,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .toggleable(value = checked, role = Role.Checkbox, onValueChange = onCheckedChange)
                .heightIn(min = 48.dp)
                .padding(end = dimensionResource(id = R.dimen.padding_m), top = 2.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(checked = checked, onCheckedChange = null, modifier = Modifier.padding(horizontal = 16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.text,
                style = MaterialTheme.typography.bodyLarge,
                color = if (checked) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                textDecoration = if (checked) TextDecoration.LineThrough else null,
            )
            if (!checked && item.detail.isNotBlank()) {
                Text(
                    text = item.detail,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun ShoppingListContentPreview() {
    NextcloudCookbookTheme {
        ShoppingListContent(
            uiState =
                ShoppingListUiState(
                    recipes =
                        listOf(
                            ShoppingRecipe("1", "Gratin dauphinois", 6, 6, emptyList()),
                            ShoppingRecipe("2", "Cake au citron", 8, 8, emptyList()),
                        ),
                    toBuy =
                        listOf(
                            ShoppingItem("lait", "1 l de lait entier", "Gratin dauphinois 50 cl · Cake au citron 50 cl"),
                            ShoppingItem("levure", "Levure chimique : 1 sachet + 10 g", "Cake au citron 1 sachet · Gratin dauphinois 10 g"),
                        ),
                    inBasket = listOf(ShoppingItem("oeuf", "4 œufs", "Cake au citron 4")),
                ),
            snackbarHostState = remember { SnackbarHostState() },
            onCheckedChange = { _, _ -> },
            onYieldChange = { _, _ -> },
            onRemoveRecipe = {},
            onClear = {},
            onSendClick = {},
        )
    }
}

@PreviewLightDark
@Composable
private fun EmptyShoppingListPreview() {
    NextcloudCookbookTheme {
        ShoppingListContent(
            uiState = ShoppingListUiState(),
            snackbarHostState = remember { SnackbarHostState() },
            onCheckedChange = { _, _ -> },
            onYieldChange = { _, _ -> },
            onRemoveRecipe = {},
            onClear = {},
            onSendClick = {},
        )
    }
}
