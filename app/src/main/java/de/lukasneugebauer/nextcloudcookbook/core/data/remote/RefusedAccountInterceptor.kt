package de.lukasneugebauer.nextcloudcookbook.core.data.remote

import okhttp3.Interceptor
import okhttp3.Response
import java.net.HttpURLConnection.HTTP_UNAUTHORIZED

/** Tells [onAnswer] whether the server refused the account (401) or accepted it. */
class RefusedAccountInterceptor(
    private val onAnswer: (isRefused: Boolean) -> Unit,
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val response = chain.proceed(chain.request())
        // Other errors, such as a server under maintenance, say nothing about the account.
        if (response.code == HTTP_UNAUTHORIZED) {
            onAnswer(true)
        } else if (response.isSuccessful) {
            onAnswer(false)
        }
        return response
    }
}
