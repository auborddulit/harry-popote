package de.lukasneugebauer.nextcloudcookbook.core.presentation.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import de.lukasneugebauer.nextcloudcookbook.core.presentation.ui.theme.NextcloudCookbookTheme

/**
 * One recipe in a list: a small square picture on the left, the full name and an
 * optional second line (keywords, duration...) on the right.
 */
@Composable
fun RecipeRow(
    name: String,
    imageUrl: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    supportingContent: (@Composable () -> Unit)? = null,
    trailingContent: (@Composable () -> Unit)? = null,
    highlight: List<IntRange> = emptyList(),
) {
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Row(
            modifier =
                Modifier
                    .padding(8.dp)
                    .heightIn(min = 64.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AuthorizedImage(
                imageUrl = imageUrl,
                // The name next to it already tells what the picture shows.
                contentDescription = null,
                modifier =
                    Modifier
                        .size(64.dp)
                        .clip(MaterialTheme.shapes.small),
            )
            Column(
                modifier =
                    Modifier
                        .weight(1f)
                        .padding(start = 16.dp, end = 8.dp),
            ) {
                Text(
                    text = highlightedName(name = name, ranges = highlight),
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (supportingContent != null) {
                    CompositionLocalProvider(
                        LocalContentColor provides MaterialTheme.colorScheme.onSurfaceVariant,
                        LocalTextStyle provides MaterialTheme.typography.bodyMedium,
                    ) {
                        supportingContent()
                    }
                }
            }
            trailingContent?.invoke()
        }
    }
}

/** The name with the parts that match the search in bold and in the accent color. */
@Composable
private fun highlightedName(
    name: String,
    ranges: List<IntRange>,
): AnnotatedString {
    if (ranges.isEmpty()) return AnnotatedString(name)
    val style =
        SpanStyle(
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
        )
    return buildAnnotatedString {
        append(name)
        ranges
            .filter { it.first >= 0 && it.last < name.length && !it.isEmpty() }
            .forEach { addStyle(style, it.first, it.last + 1) }
    }
}

@PreviewLightDark
@Composable
private fun RecipeRowPreview() {
    NextcloudCookbookTheme {
        RecipeRow(
            name = "Velouté de potiron et châtaignes rôties",
            imageUrl = "",
            onClick = {},
            supportingContent = { Text(text = "Soupe · Automne", maxLines = 1) },
        )
    }
}
