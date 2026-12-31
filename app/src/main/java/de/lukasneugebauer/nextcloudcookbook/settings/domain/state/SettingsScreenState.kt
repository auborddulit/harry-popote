package de.lukasneugebauer.nextcloudcookbook.settings.domain.state

import io.github.auborddulit.kit.Accent
import io.github.auborddulit.kit.ModeTheme

sealed interface SettingsScreenState {
    object Initial : SettingsScreenState

    data class Loaded(
        val isStayAwake: Boolean,
        val isShowRecipeSyntaxIndicator: Boolean,
        val recipeImageUploadFolder: String,
        val accent: Accent,
        val modeTheme: ModeTheme,
        val serverUrl: String,
        val username: String,
    ) : SettingsScreenState
}
