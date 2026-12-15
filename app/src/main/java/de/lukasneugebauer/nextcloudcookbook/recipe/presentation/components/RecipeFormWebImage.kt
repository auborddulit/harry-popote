package de.lukasneugebauer.nextcloudcookbook.recipe.presentation.components

import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import coil3.compose.AsyncImage
import de.lukasneugebauer.nextcloudcookbook.R
import de.lukasneugebauer.nextcloudcookbook.core.presentation.components.Gap

/** What was found on the clipboard when coming back from the browser. */
private sealed interface CopiedImage {
    data class Usable(
        val url: String,
    ) : CopiedImage

    /** Something was copied, but it is not an address the server can download a picture from. */
    data object Unusable : CopiedImage
}

/**
 * "Search a picture on the internet" button, and the box shown when coming back with a copied
 * picture address.
 *
 * The button opens DuckDuckGo images in the browser, already filled with the recipe's name.
 * There, a long press on a picture and "Copy image address" puts its address on the clipboard.
 * When the app is in front again, it looks at the clipboard (only after the button was used) and
 * offers to use that address.
 */
@Composable
internal fun RecipeFormWebImageSearch(
    recipeName: String,
    enabled: Boolean,
    onUseImage: (url: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val isWindowFocused = LocalWindowInfo.current.isWindowFocused
    // Whether we are waiting for the user to come back from the browser.
    var isSearching by rememberSaveable { mutableStateOf(false) }
    // What was on the clipboard before the search, or the address already offered: not offered again.
    var ignoredText by rememberSaveable { mutableStateOf<String?>(null) }
    var foundUrl by rememberSaveable { mutableStateOf<String?>(null) }
    var foundUnusable by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(isWindowFocused, isSearching) {
        // The phone only lets the app read the clipboard while the app is in front.
        if (!isSearching || !isWindowFocused) return@LaunchedEffect
        val text = context.readClipboardText()
        if (text.isNullOrBlank() || text == ignoredText) return@LaunchedEffect
        ignoredText = text
        when (val copied = parseCopiedImage(text)) {
            is CopiedImage.Usable -> {
                foundUrl = copied.url
                foundUnusable = false
            }
            CopiedImage.Unusable -> {
                foundUrl = null
                foundUnusable = true
            }
            null -> Unit
        }
    }

    Column(modifier = modifier) {
        FilledTonalButton(
            onClick = {
                ignoredText = context.readClipboardText()
                foundUrl = null
                foundUnusable = false
                val opened = context.openImageSearch(recipeName)
                isSearching = opened
                if (!opened) {
                    Toast.makeText(context, R.string.recipe_form_web_image_no_browser, Toast.LENGTH_LONG).show()
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
        ) {
            Icon(
                imageVector = Icons.Outlined.Search,
                contentDescription = null,
                modifier = Modifier.size(ButtonDefaults.IconSize),
            )
            Gap(size = ButtonDefaults.IconSpacing)
            Text(
                text = stringResource(R.string.recipe_form_web_image_search),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        val url = foundUrl
        if (url != null) {
            Gap(size = dimensionResource(id = R.dimen.padding_s))
            CopiedImageBox(
                url = url,
                onUse = {
                    onUseImage(url)
                    foundUrl = null
                    isSearching = false
                },
                onIgnore = { foundUrl = null },
            )
        } else if (foundUnusable) {
            Gap(size = dimensionResource(id = R.dimen.padding_s))
            UnusableImageBox(onClose = { foundUnusable = false })
        }
    }
}

@Composable
private fun CopiedImageBox(
    url: String,
    onUse: () -> Unit,
    onIgnore: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Plain request, without the Nextcloud sign-in: the picture comes from another site.
            AsyncImage(
                model = url,
                contentDescription = null,
                modifier =
                    Modifier
                        .size(64.dp)
                        .clip(MaterialTheme.shapes.small),
                contentScale = ContentScale.Crop,
            )
            Column(
                modifier =
                    Modifier
                        .weight(1f)
                        .padding(start = 12.dp),
            ) {
                Text(
                    text = stringResource(R.string.recipe_form_web_image_copied),
                    style = MaterialTheme.typography.titleSmall,
                )
                Text(
                    text = url.toUri().host ?: url,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TextButton(onClick = onIgnore) {
                        Text(text = stringResource(R.string.recipe_form_web_image_ignore))
                    }
                    Button(onClick = onUse) {
                        Text(text = stringResource(R.string.recipe_form_web_image_use))
                    }
                }
            }
        }
    }
}

@Composable
private fun UnusableImageBox(onClose: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = stringResource(R.string.recipe_form_web_image_unusable_title),
                style = MaterialTheme.typography.titleSmall,
            )
            Text(
                text = stringResource(R.string.recipe_form_web_image_unusable),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            TextButton(
                onClick = onClose,
                modifier = Modifier.align(Alignment.End),
            ) {
                Text(text = stringResource(R.string.recipe_form_web_image_ok))
            }
        }
    }
}

private fun Context.readClipboardText(): String? =
    try {
        getSystemService(ClipboardManager::class.java)
            ?.primaryClip
            ?.takeIf { it.itemCount > 0 }
            ?.getItemAt(0)
            ?.coerceToText(this)
            ?.toString()
            ?.trim()
    } catch (_: SecurityException) {
        null
    }

/** Opens DuckDuckGo images in the browser. Returns false when no browser could open it. */
private fun Context.openImageSearch(recipeName: String): Boolean {
    val query = recipeName.trim().ifBlank { getString(R.string.recipe_form_web_image_default_query) }
    val uri =
        "https://duckduckgo.com/"
            .toUri()
            .buildUpon()
            .appendQueryParameter("q", query)
            .appendQueryParameter("iax", "images")
            .appendQueryParameter("ia", "images")
            .build()
    return try {
        startActivity(Intent(Intent.ACTION_VIEW, uri))
        true
    } catch (_: Exception) {
        false
    }
}

/**
 * Reads what was copied. Returns null when it has nothing to do with a picture (for example a
 * copied word), [CopiedImage.Unusable] for a picture that cannot be downloaded by its address.
 */
private fun parseCopiedImage(text: String): CopiedImage? {
    if (text.startsWith("data:image", ignoreCase = true) || text.startsWith("blob:", ignoreCase = true)) {
        return CopiedImage.Unusable
    }
    if (!text.startsWith("http://", ignoreCase = true) && !text.startsWith("https://", ignoreCase = true)) {
        return null
    }
    if (text.any { it.isWhitespace() }) return null
    val uri = text.toUri()
    // DuckDuckGo shows pictures through its own address: the real one is in the "u" part.
    if (uri.host?.endsWith("duckduckgo.com") == true) {
        val original = uri.getQueryParameter("u")
        return if (original != null && original.startsWith("http", ignoreCase = true)) {
            CopiedImage.Usable(original)
        } else {
            CopiedImage.Unusable
        }
    }
    return CopiedImage.Usable(text)
}
