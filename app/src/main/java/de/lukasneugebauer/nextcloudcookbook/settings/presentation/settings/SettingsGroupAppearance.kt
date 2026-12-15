package de.lukasneugebauer.nextcloudcookbook.settings.presentation.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Contrast
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import de.lukasneugebauer.nextcloudcookbook.R
import de.lukasneugebauer.nextcloudcookbook.core.domain.model.AccentColor
import de.lukasneugebauer.nextcloudcookbook.core.domain.model.ThemeMode
import de.lukasneugebauer.nextcloudcookbook.core.presentation.ui.theme.NextcloudCookbookTheme
import de.lukasneugebauer.nextcloudcookbook.core.presentation.ui.theme.colorSchemeFor
import de.lukasneugebauer.nextcloudcookbook.core.presentation.ui.theme.isDynamicColorAvailable

@Composable
fun ColumnScope.SettingsGroupAppearance(
    themeMode: ThemeMode,
    onThemeModeChange: (ThemeMode) -> Unit,
    accentColor: AccentColor,
    onAccentColorChange: (AccentColor) -> Unit,
) {
    val dynamicAvailable = isDynamicColorAvailable()
    val choices = AccentColor.entries.filter { it != AccentColor.Phone || dynamicAvailable }
    // Without wallpaper colors, "Phone" shows as the default fixed accent.
    val selected = if (accentColor == AccentColor.Phone && !dynamicAvailable) AccentColor.TerraCotta else accentColor

    Text(
        text = stringResource(R.string.settings_appearance),
        modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.padding_m)),
        style = MaterialTheme.typography.headlineSmall,
    )
    ListItem(
        headlineContent = {
            Text(text = stringResource(R.string.settings_theme_mode))
        },
        supportingContent = {
            Text(text = stringResource(R.string.settings_theme_mode_description))
        },
        leadingContent = {
            Icon(
                imageVector = Icons.Outlined.Contrast,
                contentDescription = null,
            )
        },
    )
    SingleChoiceSegmentedButtonRow(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(horizontal = dimensionResource(R.dimen.padding_m)),
    ) {
        ThemeMode.entries.forEachIndexed { index, mode ->
            SegmentedButton(
                selected = mode == themeMode,
                onClick = { onThemeModeChange(mode) },
                shape = SegmentedButtonDefaults.itemShape(index = index, count = ThemeMode.entries.size),
            ) {
                Text(
                    text = stringResource(mode.labelRes()),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
    ListItem(
        headlineContent = {
            Text(text = stringResource(R.string.settings_accent_color))
        },
        supportingContent =
            if (dynamicAvailable) {
                { Text(text = stringResource(R.string.settings_accent_color_description)) }
            } else {
                null
            },
        leadingContent = {
            Icon(
                imageVector = Icons.Outlined.Palette,
                contentDescription = null,
            )
        },
    )
    Row(
        modifier =
            Modifier
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = dimensionResource(R.dimen.padding_m))
                .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        choices.forEach { choice ->
            AccentSwatch(
                accentColor = choice,
                selected = choice == selected,
                onClick = { onAccentColorChange(choice) },
            )
        }
    }
}

@Composable
private fun AccentSwatch(
    accentColor: AccentColor,
    selected: Boolean,
    onClick: () -> Unit,
) {
    // Follow the theme actually shown (it can be forced light or dark in the settings).
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val scheme = colorSchemeFor(accentColor, isDark, LocalContext.current)
    val fill =
        if (accentColor == AccentColor.Phone) {
            Brush.linearGradient(listOf(scheme.primary, scheme.tertiary, scheme.secondaryContainer))
        } else {
            Brush.linearGradient(listOf(scheme.primary, scheme.primary))
        }

    Column(
        modifier =
            Modifier
                .width(64.dp)
                .selectable(selected = selected, onClick = onClick, role = Role.RadioButton)
                .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier =
                Modifier
                    .size(52.dp)
                    .then(
                        if (selected) {
                            Modifier.border(width = 2.dp, color = MaterialTheme.colorScheme.onSurface, shape = CircleShape)
                        } else {
                            Modifier
                        },
                    ).padding(5.dp)
                    .background(brush = fill, shape = CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            if (selected) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = scheme.onPrimary,
                )
            }
        }
        Text(
            text = stringResource(accentColor.labelRes()),
            modifier = Modifier.padding(top = 4.dp),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

private fun ThemeMode.labelRes(): Int =
    when (this) {
        ThemeMode.System -> R.string.theme_mode_system
        ThemeMode.Light -> R.string.theme_mode_light
        ThemeMode.Dark -> R.string.theme_mode_dark
    }

private fun AccentColor.labelRes(): Int =
    when (this) {
        AccentColor.Phone -> R.string.accent_phone
        AccentColor.TerraCotta -> R.string.accent_terracotta
        AccentColor.Olive -> R.string.accent_olive
        AccentColor.Slate -> R.string.accent_slate
        AccentColor.Plum -> R.string.accent_plum
        AccentColor.Mustard -> R.string.accent_mustard
    }

@Preview(showBackground = true)
@Composable
private fun SettingsGroupAppearancePreview() {
    NextcloudCookbookTheme(accentColor = AccentColor.TerraCotta) {
        Column {
            SettingsGroupAppearance(
                themeMode = ThemeMode.System,
                onThemeModeChange = {},
                accentColor = AccentColor.TerraCotta,
                onAccentColorChange = {},
            )
        }
    }
}
