package de.lukasneugebauer.nextcloudcookbook.recipe.presentation.detail

import android.content.res.Configuration
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.Whatshot
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewFontScale
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.colintheshots.twain.MarkdownText
import de.lukasneugebauer.nextcloudcookbook.R
import de.lukasneugebauer.nextcloudcookbook.core.presentation.components.AuthorizedImage
import de.lukasneugebauer.nextcloudcookbook.core.presentation.components.ImagePlaceholder
import de.lukasneugebauer.nextcloudcookbook.core.presentation.ui.theme.NextcloudCookbookTheme
import java.time.Duration

@Composable
internal fun RecipeDetailImage(
    imageUrl: String,
    hasImage: Boolean,
    onClick: () -> Unit,
) {
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    val height = if (isLandscape) RecipeDetailHeaderHeightLandscape else RecipeDetailHeaderHeight

    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(height),
    ) {
        if (hasImage) {
            // The reading voice says "Recipe photo" and that touching it enlarges it.
            AuthorizedImage(
                imageUrl = imageUrl,
                contentDescription = stringResource(R.string.recipe_image_description),
                modifier =
                    Modifier
                        .matchParentSize()
                        .clickable(
                            onClickLabel = stringResource(R.string.recipe_image_enlarge),
                            onClick = onClick,
                        ),
            )
            // Darkens the top of the picture so the status bar and the round buttons stay readable.
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(112.dp)
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Black.copy(alpha = 0.4f), Color.Transparent),
                            ),
                        ),
            )
        } else {
            ImagePlaceholder(
                contentDescription = null,
                modifier = Modifier.matchParentSize(),
            )
        }
    }
}

/** Category in small colored capitals, then the recipe name, shown once. */
@Composable
internal fun RecipeTitle(
    name: String,
    category: String,
) {
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(horizontal = dimensionResource(id = R.dimen.padding_m))
                .padding(top = dimensionResource(id = R.dimen.padding_m), bottom = dimensionResource(id = R.dimen.padding_s)),
    ) {
        if (category.isNotBlank()) {
            val categoryLabel = stringResource(id = R.string.recipe_category)
            Text(
                text = category.uppercase(),
                modifier = Modifier.semantics { contentDescription = "$categoryLabel : $category" },
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 1.2.sp),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Text(
            text = name,
            modifier = Modifier.semantics { heading() },
            style = MaterialTheme.typography.headlineSmall,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun Keywords(
    keywords: List<String>,
    onClick: (keyword: String) -> Unit,
) {
    FlowRow(
        modifier =
            Modifier
                .padding(horizontal = dimensionResource(id = R.dimen.padding_m))
                .padding(bottom = dimensionResource(id = R.dimen.padding_m)),
        horizontalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_s)),
    ) {
        keywords.forEach {
            AssistChip(
                onClick = { onClick.invoke(it) },
                label = { Text(text = it) },
            )
        }
    }
}

@Composable
internal fun Description(description: String) {
    with(LocalDensity.current) {
        MarkdownText(
            markdown = description,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = dimensionResource(id = R.dimen.padding_m))
                    .padding(bottom = dimensionResource(id = R.dimen.padding_m)),
            fontSize = LocalTextStyle.current.fontSize * this.fontScale,
            style = LocalTextStyle.current.copy(color = MaterialTheme.colorScheme.onSurfaceVariant),
        )
    }
}

@Composable
internal fun Meta(
    prepTime: Duration?,
    cookTime: Duration?,
    totalTime: Duration?,
) {
    Row(
        modifier =
            Modifier
                .padding(horizontal = dimensionResource(id = R.dimen.padding_m))
                .padding(top = dimensionResource(id = R.dimen.padding_xs), bottom = dimensionResource(id = R.dimen.padding_l))
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (prepTime != null && prepTime != Duration.ZERO) {
            MetaBox(
                icon = Icons.Outlined.Timer,
                duration = prepTime,
                text = R.string.recipe_prep_time,
            )
        }
        if (cookTime != null && cookTime != Duration.ZERO) {
            MetaBox(
                icon = Icons.Outlined.Whatshot,
                duration = cookTime,
                text = R.string.recipe_cook_time,
            )
        }
        if (totalTime != null && totalTime != Duration.ZERO) {
            MetaBox(
                icon = Icons.Outlined.Schedule,
                duration = totalTime,
                text = R.string.recipe_total_time,
            )
        }
    }
}

@Composable
internal fun RowScope.MetaBox(
    icon: ImageVector,
    duration: Duration,
    @StringRes text: Int,
) {
    Surface(
        modifier =
            Modifier
                .weight(1f)
                .fillMaxHeight()
                .semantics(mergeDescendants = true) {},
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(22.dp),
                tint = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = formatDuration(duration),
                modifier = Modifier.padding(top = 8.dp),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = stringResource(id = text),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
internal fun formatDuration(duration: Duration): String {
    val totalMinutes = duration.toMinutes().toInt()
    val hours = totalMinutes / 60
    val minutes = totalMinutes % 60
    return when {
        hours == 0 -> stringResource(id = R.string.recipe_duration, minutes)
        minutes == 0 -> stringResource(id = R.string.duration_hours, hours)
        else -> stringResource(id = R.string.duration_hours_minutes, hours, minutes)
    }
}

@Preview(showBackground = true)
@Composable
private fun KeywordsPreview() {
    val keywords =
        List(5) {
            "Keyword ${it + 1}"
        }
    NextcloudCookbookTheme {
        Keywords(keywords = keywords, onClick = {})
    }
}

@PreviewLightDark
@PreviewFontScale
@Composable
private fun DescriptionPreview() {
    NextcloudCookbookTheme {
        Surface {
            Description(
                description =
                    """
                    Some description
                    
                    _with_ rich text
                    
                    - a
                    - list
                    
                    and [some links](http://example.com).
                    """.trimIndent(),
            )
        }
    }
}

internal val RecipeDetailHeaderHeight = 240.dp
internal val RecipeDetailHeaderHeightLandscape = 160.dp
