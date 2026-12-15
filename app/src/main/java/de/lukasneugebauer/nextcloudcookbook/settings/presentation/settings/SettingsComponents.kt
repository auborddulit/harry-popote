package de.lukasneugebauer.nextcloudcookbook.settings.presentation.settings

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import de.lukasneugebauer.nextcloudcookbook.R

/** Small title above a group of settings, in the accent color. */
@Composable
fun SettingsGroupTitle(text: String) {
    Text(
        text = text,
        modifier =
            Modifier
                .padding(horizontal = dimensionResource(R.dimen.padding_m))
                .padding(top = dimensionResource(R.dimen.padding_m), bottom = dimensionResource(R.dimen.padding_xs))
                .semantics { heading() },
        color = MaterialTheme.colorScheme.primary,
        style = MaterialTheme.typography.titleSmall,
    )
}

/** Thin line between two groups of settings. */
@Composable
fun SettingsGroupDivider() {
    HorizontalDivider(
        modifier =
            Modifier.padding(
                horizontal = dimensionResource(R.dimen.padding_m),
                vertical = dimensionResource(R.dimen.padding_s),
            ),
        color = MaterialTheme.colorScheme.outlineVariant,
    )
}

/** Small arrow at the end of a line that opens something. */
@Composable
fun SettingsChevron() {
    Icon(
        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}
