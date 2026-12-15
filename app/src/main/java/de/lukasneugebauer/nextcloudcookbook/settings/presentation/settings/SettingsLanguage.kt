package de.lukasneugebauer.nextcloudcookbook.settings.presentation.settings

import android.app.LocaleManager
import android.content.Context
import android.os.Build
import android.os.LocaleList
import androidx.annotation.RequiresApi
import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import de.lukasneugebauer.nextcloudcookbook.R

/** Language of the app alone. The phone itself keeps this choice, so it survives a logout. */
private enum class AppLanguage(
    val tag: String?,
    @StringRes val label: Int,
) {
    Phone(null, R.string.settings_language_phone),
    French("fr", R.string.settings_language_french),
    English("en", R.string.settings_language_english),
}

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private fun Context.readAppLanguage(): AppLanguage {
    val locales = getSystemService(LocaleManager::class.java).applicationLocales
    return when {
        locales.isEmpty -> AppLanguage.Phone
        locales[0].language == "fr" -> AppLanguage.French
        else -> AppLanguage.English
    }
}

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private fun Context.writeAppLanguage(language: AppLanguage) {
    // The phone then reopens the screen in the new language by itself.
    getSystemService(LocaleManager::class.java).applicationLocales =
        language.tag?.let { LocaleList.forLanguageTags(it) } ?: LocaleList.getEmptyLocaleList()
}

/** "Language" line of the settings. Only shown from Android 13 on, where the phone can change an app's language. */
@Composable
fun SettingsLanguageItem() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        LanguageItem()
    }
}

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
@Composable
private fun LanguageItem() {
    val context = LocalContext.current
    var current by remember { mutableStateOf(context.readAppLanguage()) }
    var showDialog by rememberSaveable { mutableStateOf(false) }

    ListItem(
        headlineContent = {
            Text(text = stringResource(R.string.settings_language))
        },
        modifier = Modifier.clickable(onClick = { showDialog = true }),
        supportingContent = {
            Text(text = stringResource(current.label))
        },
        leadingContent = {
            Icon(
                imageVector = Icons.Outlined.Language,
                contentDescription = null,
            )
        },
        trailingContent = {
            SettingsChevron()
        },
    )

    if (showDialog) {
        LanguageDialog(
            selected = current,
            onSelect = { language ->
                showDialog = false
                if (language != current) {
                    current = language
                    context.writeAppLanguage(language)
                }
            },
            onDismiss = { showDialog = false },
        )
    }
}

@Composable
private fun LanguageDialog(
    selected: AppLanguage,
    onSelect: (AppLanguage) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(R.string.common_cancel))
            }
        },
        title = {
            Text(text = stringResource(R.string.settings_language))
        },
        text = {
            Column(modifier = Modifier.selectableGroup()) {
                AppLanguage.entries.forEach { language ->
                    Row(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                                .selectable(
                                    selected = language == selected,
                                    onClick = { onSelect(language) },
                                    role = Role.RadioButton,
                                ),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(
                            selected = language == selected,
                            onClick = null,
                        )
                        Text(
                            text = stringResource(language.label),
                            modifier = Modifier.padding(start = 16.dp),
                            style = MaterialTheme.typography.bodyLarge,
                        )
                    }
                }
            }
        },
    )
}
