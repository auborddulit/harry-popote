package de.lukasneugebauer.nextcloudcookbook.core.presentation.components

import android.annotation.SuppressLint
import android.content.Context
import androidx.appcompat.content.res.AppCompatResources
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.core.net.toUri
import coil3.annotation.ExperimentalCoilApi
import coil3.asImage
import coil3.compose.AsyncImagePainter
import coil3.compose.AsyncImagePreviewHandler
import coil3.compose.LocalAsyncImagePreviewHandler
import coil3.compose.SubcomposeAsyncImage
import coil3.compose.SubcomposeAsyncImageContent
import coil3.network.NetworkHeaders
import coil3.network.httpHeaders
import coil3.request.ImageRequest
import coil3.request.crossfade
import de.lukasneugebauer.nextcloudcookbook.core.domain.model.Credentials
import de.lukasneugebauer.nextcloudcookbook.core.domain.model.LocalCredentials
import de.lukasneugebauer.nextcloudcookbook.core.presentation.ui.theme.NextcloudCookbookTheme

fun authorizedImageRequest(
    imageUrl: String,
    context: Context,
    credentials: Credentials?,
): ImageRequest {
    val path = credentials?.baseUrl?.toUri()?.path
    val regex = """^$path""".toRegex()
    val newImageUrl = imageUrl.replace(regex, "")
    val fullImageUrl = credentials?.baseUrl + newImageUrl

    val headers =
        NetworkHeaders
            .Builder()
            .set("Authorization", credentials?.basic ?: "")
            .build()

    return ImageRequest
        .Builder(context)
        .data(fullImageUrl)
        .httpHeaders(headers)
        .crossfade(true)
        .memoryCacheKey(key = imageUrl)
        .diskCacheKey(key = imageUrl)
        .build()
}

@SuppressLint("DiscouragedApi")
@OptIn(ExperimentalCoilApi::class)
@Composable
fun AuthorizedImage(
    imageUrl: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val credentials = LocalCredentials.current

    val imageRequest = authorizedImageRequest(imageUrl, context, credentials)
    val previewHandler =
        AsyncImagePreviewHandler {
            val resId =
                context.resources.getIdentifier(
                    imageUrl,
                    "drawable",
                    context.packageName,
                )
            val drawable = AppCompatResources.getDrawable(context, resId)
            drawable?.asImage()!!
        }

    CompositionLocalProvider(LocalAsyncImagePreviewHandler provides previewHandler) {
        SubcomposeAsyncImage(
            model = imageRequest,
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier,
        ) {
            val state by painter.state.collectAsState()
            when (state) {
                is AsyncImagePainter.State.Error -> {
                    ImagePlaceholder(
                        contentDescription = contentDescription,
                        modifier = Modifier.fillMaxSize(),
                    )
                }

                else -> {
                    SubcomposeAsyncImageContent()
                }
            }
        }
    }
}

/**
 * Shown when a recipe has no picture (or it cannot be loaded): a discreet grey area
 * with a knife and fork, following the light or dark theme.
 */
@Composable
fun ImagePlaceholder(
    contentDescription: String?,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(
        modifier =
            modifier
                .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                .then(
                    if (contentDescription != null) {
                        Modifier.semantics { this.contentDescription = contentDescription }
                    } else {
                        Modifier
                    },
                ),
        contentAlignment = Alignment.Center,
    ) {
        val iconSize = (min(maxWidth, maxHeight) * 0.4f).coerceIn(20.dp, 64.dp)
        Icon(
            imageVector = Icons.Outlined.Restaurant,
            contentDescription = null,
            modifier = Modifier.size(iconSize),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Preview(widthDp = 600, heightDp = 400)
@Composable
private fun AuthorizedImagePreview() {
    NextcloudCookbookTheme {
        AuthorizedImage(
            imageUrl = "https://placehold.co/600x400",
            contentDescription = "",
            modifier =
                Modifier
                    .fillMaxSize()
                    .safeContentPadding(),
        )
    }
}
