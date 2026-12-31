package de.lukasneugebauer.nextcloudcookbook.core.util

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import okhttp3.OkHttpClient
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Provides the shared HTTP client. Certificates are always verified, against the authorities
 * Android itself trusts and those the user installed on the phone (network settings of the
 * graphics kit), and only https is allowed (`usesCleartextTraffic="false"`).
 */
@Singleton
class OkHttpClientProvider
    @Inject
    constructor(
        baseClient: OkHttpClient,
    ) {
        val clientFlow: StateFlow<OkHttpClient> = MutableStateFlow(baseClient)

        fun getCurrentClient(): OkHttpClient = clientFlow.value
    }
