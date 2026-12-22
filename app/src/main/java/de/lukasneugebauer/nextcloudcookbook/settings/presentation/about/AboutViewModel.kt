package de.lukasneugebauer.nextcloudcookbook.settings.presentation.about

import androidx.core.net.toUri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import de.lukasneugebauer.nextcloudcookbook.core.data.PreferencesManager
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class AboutViewModel
    @Inject
    constructor(
        preferencesManager: PreferencesManager,
    ) : ViewModel() {
        /** The address of the Nextcloud server, without "https://", or `null` before signing in. */
        val serverHost: StateFlow<String?> =
            preferencesManager.preferencesFlow
                .map { preferences -> serverHost(preferences.ncAccount.url) }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

        private fun serverHost(url: String): String? {
            if (url.isBlank()) return null
            val uri = url.toUri()
            val host = uri.host ?: return url
            val path = uri.path?.trimEnd('/').orEmpty()
            return host + path
        }
    }
