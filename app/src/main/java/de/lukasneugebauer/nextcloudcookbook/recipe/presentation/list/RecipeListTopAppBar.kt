package de.lukasneugebauer.nextcloudcookbook.recipe.presentation.list

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ArrowDropUp
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import de.lukasneugebauer.nextcloudcookbook.R
import de.lukasneugebauer.nextcloudcookbook.core.presentation.ui.theme.NextcloudCookbookTheme
import de.lukasneugebauer.nextcloudcookbook.recipe.domain.model.RecipeListScreenOrder

@Composable
internal fun RecipeListTopAppBar(
    categoryName: String?,
    orderState: RecipeListScreenOrder,
    onBackClick: () -> Unit,
    onImportClick: () -> Unit,
    onReorder: (RecipeListScreenOrder) -> Unit,
    onSearchClick: () -> Unit,
    onForceRefresh: () -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    var moreExpanded by remember { mutableStateOf(false) }
    val title = categoryName ?: stringResource(id = R.string.common_recipes)

    TopAppBar(
        title = {
            Text(
                text = title,
                overflow = TextOverflow.Ellipsis,
                maxLines = 1,
            )
        },
        navigationIcon = {
            if (categoryName != null) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        Icons.AutoMirrored.Default.ArrowBack,
                        contentDescription = stringResource(id = R.string.common_back),
                    )
                }
            }
        },
        actions = {
            IconButton(onClick = onSearchClick) {
                Icon(
                    Icons.Outlined.Search,
                    contentDescription = stringResource(id = R.string.common_search),
                )
            }
            IconButton(onClick = { expanded = true }) {
                Icon(
                    Icons.AutoMirrored.Filled.Sort,
                    contentDescription = stringResource(R.string.recipe_change_order),
                )
                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false },
                ) {
                    AscendingDropdownMenuItem(
                        text = R.string.recipe_alphabetical,
                        isSelected = orderState == RecipeListScreenOrder.ALPHABETICAL_ASC,
                        onClick = {
                            onReorder(RecipeListScreenOrder.ALPHABETICAL_ASC)
                            expanded = false
                        },
                    )
                    DescendingDropdownMenuItem(
                        text = R.string.recipe_alphabetical,
                        isSelected = orderState == RecipeListScreenOrder.ALPHABETICAL_DESC,
                        onClick = {
                            onReorder(RecipeListScreenOrder.ALPHABETICAL_DESC)
                            expanded = false
                        },
                    )
                    AscendingDropdownMenuItem(
                        text = R.string.recipe_created_at,
                        isSelected = orderState == RecipeListScreenOrder.CREATED_ASC,
                        onClick = {
                            onReorder(RecipeListScreenOrder.CREATED_ASC)
                            expanded = false
                        },
                    )
                    DescendingDropdownMenuItem(
                        text = R.string.recipe_created_at,
                        isSelected = orderState == RecipeListScreenOrder.CREATED_DESC,
                        onClick = {
                            onReorder(RecipeListScreenOrder.CREATED_DESC)
                            expanded = false
                        },
                    )
                    AscendingDropdownMenuItem(
                        text = R.string.recipe_modified_at,
                        isSelected = orderState == RecipeListScreenOrder.MODIFIED_ASC,
                        onClick = {
                            onReorder(RecipeListScreenOrder.MODIFIED_ASC)
                            expanded = false
                        },
                    )
                    DescendingDropdownMenuItem(
                        text = R.string.recipe_modified_at,
                        isSelected = orderState == RecipeListScreenOrder.MODIFIED_DESC,
                        onClick = {
                            onReorder(RecipeListScreenOrder.MODIFIED_DESC)
                            expanded = false
                        },
                    )
                }
            }
            IconButton(onClick = { moreExpanded = true }) {
                Icon(
                    Icons.Default.MoreVert,
                    contentDescription = stringResource(R.string.common_more),
                )
                DropdownMenu(
                    expanded = moreExpanded,
                    onDismissRequest = { moreExpanded = false },
                ) {
                    DropdownMenuItem(
                        text = { Text(text = stringResource(R.string.recipe_force_refresh)) },
                        onClick = {
                            moreExpanded = false
                            onForceRefresh()
                        },
                        leadingIcon = {
                            Icon(Icons.Default.Refresh, contentDescription = null)
                        },
                    )
                    DropdownMenuItem(
                        text = { Text(text = stringResource(R.string.recipe_import_from_url)) },
                        onClick = {
                            moreExpanded = false
                            onImportClick()
                        },
                        leadingIcon = {
                            Icon(Icons.Outlined.CloudDownload, contentDescription = null)
                        },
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
}

@Composable
private fun AscendingDropdownMenuItem(
    @StringRes text: Int,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    DropdownMenuItem(
        text = { Text(text = stringResource(id = text)) },
        onClick = onClick,
        leadingIcon = {
            Icon(
                Icons.Default.ArrowDropUp,
                contentDescription = stringResource(id = R.string.common_ascending),
            )
        },
        trailingIcon = {
            if (isSelected) {
                Icon(
                    Icons.Default.Check,
                    contentDescription = stringResource(id = R.string.common_selected),
                )
            }
        },
    )
}

@Composable
private fun DescendingDropdownMenuItem(
    @StringRes text: Int,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    DropdownMenuItem(
        text = { Text(text = stringResource(id = text)) },
        onClick = onClick,
        leadingIcon = {
            Icon(
                Icons.Default.ArrowDropDown,
                contentDescription = stringResource(id = R.string.common_descending),
            )
        },
        trailingIcon = {
            if (isSelected) {
                Icon(
                    Icons.Default.Check,
                    contentDescription = stringResource(id = R.string.common_selected),
                )
            }
        },
    )
}

@Preview
@Composable
private fun TopAppBarPreview() {
    NextcloudCookbookTheme {
        RecipeListTopAppBar(
            categoryName = null,
            orderState = RecipeListScreenOrder.ALPHABETICAL_ASC,
            onBackClick = {},
            onImportClick = {},
            onReorder = {},
            onSearchClick = {},
            onForceRefresh = {},
        )
    }
}

@Preview
@Composable
private fun TopAppBarWithCategoryNamePreview() {
    NextcloudCookbookTheme {
        RecipeListTopAppBar(
            categoryName = "Lorem ipsum",
            orderState = RecipeListScreenOrder.ALPHABETICAL_ASC,
            onBackClick = {},
            onImportClick = {},
            onReorder = {},
            onSearchClick = {},
            onForceRefresh = {},
        )
    }
}
