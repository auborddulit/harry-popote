package de.lukasneugebauer.nextcloudcookbook.core.util

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import okhttp3.OkHttpClient
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Provides the shared HTTP client. Certificates are always verified: certificates
 * installed by the user on the device are trusted through network_security_config.xml.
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
