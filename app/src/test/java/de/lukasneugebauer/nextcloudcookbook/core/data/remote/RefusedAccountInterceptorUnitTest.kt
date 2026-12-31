package de.lukasneugebauer.nextcloudcookbook.core.data.remote

import okhttp3.Interceptor
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import org.junit.Assert.assertEquals
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock

class RefusedAccountInterceptorUnitTest {
    @Test
    fun answer_tellsWhetherTheAccountIsRefused() {
        assertEquals(listOf(true), answersTo(401))
        assertEquals(listOf(false), answersTo(200))
    }

    @Test
    fun otherErrors_sayNothingAboutTheAccount() {
        assertEquals(emptyList<Boolean>(), answersTo(403))
        assertEquals(emptyList<Boolean>(), answersTo(503))
    }

    private fun answersTo(code: Int): List<Boolean> {
        val answers = mutableListOf<Boolean>()
        val request = Request.Builder().url("https://cloud.example.tld/").build()
        val response =
            Response
                .Builder()
                .request(request)
                .protocol(Protocol.HTTP_1_1)
                .code(code)
                .message("")
                .build()
        val chain =
            mock<Interceptor.Chain> {
                on { request() } doReturn request
                on { proceed(any()) } doReturn response
            }
        RefusedAccountInterceptor { answers += it }.intercept(chain)
        return answers
    }
}
