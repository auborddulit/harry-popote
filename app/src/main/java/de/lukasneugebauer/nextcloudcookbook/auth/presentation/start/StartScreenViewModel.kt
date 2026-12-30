package de.lukasneugebauer.nextcloudcookbook.auth.presentation.start

import android.util.Patterns.WEB_URL
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import de.lukasneugebauer.nextcloudcookbook.R
import de.lukasneugebauer.nextcloudcookbook.auth.domain.state.StartScreenSignInEvent
import de.lukasneugebauer.nextcloudcookbook.auth.domain.state.StartScreenState
import de.lukasneugebauer.nextcloudcookbook.core.util.UiText
import de.lukasneugebauer.nextcloudcookbook.core.util.toHttpsUrlOrNull
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

@HiltViewModel
class StartScreenViewModel
    @Inject
    constructor() : ViewModel() {
        private val _uiState = MutableStateFlow<StartScreenState>(StartScreenState.Loaded())
        val uiState = _uiState.asStateFlow()

        fun onUrlChange(newUrl: String) {
            _uiState.update {
                if (it is StartScreenState.Loaded) {
                    it.copy(url = newUrl, urlError = null)
                } else {
                    it
                }
            }
        }

        fun onLoginClick(event: StartScreenSignInEvent) {
            val httpsUrl = validHttpsUrl() ?: return
            _uiState.update {
                if (it is StartScreenState.Loaded) {
                    it.copy(url = httpsUrl, event = event)
                } else {
                    it
                }
            }
        }

        fun onNavigate() {
            _uiState.update {
                if (it is StartScreenState.Loaded) {
                    it.copy(event = null)
                } else {
                    it
                }
            }
        }

        /**
         * The address to sign in at, always in `https://` (added when it is missing), or null with
         * an error on screen: the app password must not travel in clear.
         */
        private fun validHttpsUrl(): String? {
            val typed = (_uiState.value as? StartScreenState.Loaded)?.url
            if (typed.isNullOrBlank()) {
                _uiState.update {
                    if (it is StartScreenState.Loaded) {
                        it.copy(urlError = UiText.StringResource(R.string.error_empty_url))
                    } else {
                        it
                    }
                }

                return null
            }

            val url = typed.toHttpsUrlOrNull()
            if (url == null) {
                _uiState.update {
                    if (it is StartScreenState.Loaded) {
                        it.copy(urlError = UiText.StringResource(R.string.error_invalid_protocol))
                    } else {
                        it
                    }
                }

                return null
            }

            if (!WEB_URL.matcher(url).matches()) {
                _uiState.update {
                    if (it is StartScreenState.Loaded) {
                        it.copy(urlError = UiText.StringResource(R.string.error_invalid_url))
                    } else {
                        it
                    }
                }

                return null
            }

            return url
        }
    }
