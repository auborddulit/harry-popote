package de.lukasneugebauer.nextcloudcookbook.core.domain.usecase

import de.lukasneugebauer.nextcloudcookbook.core.data.AccountDataEraser
import de.lukasneugebauer.nextcloudcookbook.core.data.PreferencesManager
import de.lukasneugebauer.nextcloudcookbook.core.data.api.NcCookbookApiProvider
import javax.inject.Inject

/** Erases the recipes kept on the phone and the settings that belong to the account. */
class ClearAccountDataUseCase
    @Inject
    constructor(
        private val apiProvider: NcCookbookApiProvider,
        private val clearAllStoresUseCase: ClearAllStoresUseCase,
        private val preferencesManager: PreferencesManager,
    ) : AccountDataEraser {
        override suspend fun erase() {
            apiProvider.resetApi()
            clearAllStoresUseCase()
            preferencesManager.clearPreferences()
        }
    }
