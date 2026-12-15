package de.lukasneugebauer.nextcloudcookbook.settings.domain.state

import de.lukasneugebauer.nextcloudcookbook.core.domain.model.AccentColor
import de.lukasneugebauer.nextcloudcookbook.core.domain.model.ThemeMode

sealed interface SettingsScreenState {
    object Initial : SettingsScreenState

    data class Loaded(
        val isStayAwake: Boolean,
        val isShowRecipeSyntaxIndicator: Boolean,
        val recipeImageUploadFolder: String,
        val accentColor: AccentColor,
        val themeMode: ThemeMode,
    ) : SettingsScreenState
}
