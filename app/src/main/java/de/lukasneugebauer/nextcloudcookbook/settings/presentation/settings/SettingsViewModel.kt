package de.lukasneugebauer.nextcloudcookbook.settings.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import de.lukasneugebauer.nextcloudcookbook.core.data.AccountSession
import de.lukasneugebauer.nextcloudcookbook.core.data.PreferencesManager
import de.lukasneugebauer.nextcloudcookbook.core.domain.usecase.ClearAccountDataUseCase
import de.lukasneugebauer.nextcloudcookbook.settings.domain.state.SettingsScreenState
import io.github.auborddulit.kit.Accent
import io.github.auborddulit.kit.ModeTheme
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel
    @Inject
    constructor(
        private val clearAccountDataUseCase: ClearAccountDataUseCase,
        private val preferencesManager: PreferencesManager,
        private val session: AccountSession,
    ) : ViewModel() {
        private val _uiState = MutableStateFlow<SettingsScreenState>(SettingsScreenState.Initial)
        val uiState = _uiState.asStateFlow()

        init {
            combine(
                preferencesManager.preferencesFlow,
                preferencesManager.accentFlow,
                preferencesManager.modeThemeFlow,
            ) { preferences, accent, modeTheme ->
                SettingsScreenState.Loaded(
                    isStayAwake = preferencesManager.getStayAwake(),
                    isShowRecipeSyntaxIndicator = preferences.isShowIngredientSyntaxIndicator,
                    recipeImageUploadFolder = preferences.recipeImageUploadFolder,
                    accent = accent,
                    modeTheme = modeTheme,
                    serverUrl = preferences.ncAccount.url,
                    username = preferences.ncAccount.username,
                )
            }.distinctUntilChanged()
                .onEach { loadedState ->
                    _uiState.value = loadedState
                }.launchIn(viewModelScope)
        }

        fun setStayAwake(isStayAwake: Boolean) {
            _uiState.update {
                if (it is SettingsScreenState.Loaded) {
                    preferencesManager.setStayAwake(isStayAwake = isStayAwake)
                    it.copy(isStayAwake = isStayAwake)
                } else {
                    it
                }
            }
        }

        fun setAccent(accent: Accent) {
            preferencesManager.setAccent(accent)
        }

        fun setModeTheme(modeTheme: ModeTheme) {
            preferencesManager.setModeTheme(modeTheme)
        }

        fun setShowRecipeSyntaxIndicator(isShowRecipeSyntaxIndicator: Boolean) {
            viewModelScope.launch {
                preferencesManager.updateShowIngredientSyntaxIndicator(isShowRecipeSyntaxIndicator)
            }
        }

        fun logout(callback: () -> Unit) {
            viewModelScope.launch {
                session.signOut()
                clearAccountDataUseCase.erase()
                callback.invoke()
            }
        }
    }
