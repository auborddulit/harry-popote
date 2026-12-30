package de.lukasneugebauer.nextcloudcookbook

import de.lukasneugebauer.nextcloudcookbook.core.util.isHttps
import de.lukasneugebauer.nextcloudcookbook.core.util.toHttpsUrlOrNull
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class StringToHttpsUrlUnitTest {
    @Test
    fun string_WithHttps_ReturnsSameAddress() {
        assertEquals("https://cloud.example.tld", "https://cloud.example.tld".toHttpsUrlOrNull())
        assertEquals("https://cloud.example.tld/nextcloud", "HTTPS://cloud.example.tld/nextcloud".toHttpsUrlOrNull())
    }

    @Test
    fun string_WithoutScheme_GetsHttps() {
        assertEquals("https://cloud.example.tld", " cloud.example.tld ".toHttpsUrlOrNull())
        assertEquals("https://cloud.example.tld:8443/nc", "cloud.example.tld:8443/nc".toHttpsUrlOrNull())
    }

    @Test
    fun string_WithAnotherScheme_ReturnsNull() {
        assertNull("http://cloud.example.tld".toHttpsUrlOrNull())
        assertNull("ftp://cloud.example.tld".toHttpsUrlOrNull())
        assertNull("javascript://cloud.example.tld".toHttpsUrlOrNull())
        assertNull("   ".toHttpsUrlOrNull())
    }

    @Test
    fun string_IsHttps_OnlyForHttpsAddresses() {
        assertTrue("https://cloud.example.tld".isHttps())
        assertTrue("HTTPS://cloud.example.tld".isHttps())
        assertFalse("http://cloud.example.tld".isHttps())
        assertFalse("cloud.example.tld".isHttps())
    }
}
