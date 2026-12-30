package de.lukasneugebauer.nextcloudcookbook.auth.data.remote

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AppPasswordRevokerUnitTest {
    @Test
    fun revocationUrl_ForHttpsServer_PointsAtTheAppPasswordEndpoint() {
        assertEquals(
            "https://cloud.example.tld/ocs/v2.php/core/apppassword",
            AppPasswordRevoker.revocationUrl("https://cloud.example.tld/"),
        )
        assertEquals(
            "https://cloud.example.tld/nextcloud/ocs/v2.php/core/apppassword",
            AppPasswordRevoker.revocationUrl("https://cloud.example.tld/nextcloud"),
        )
    }

    @Test
    fun revocationUrl_ForAnythingButHttps_IsNull() {
        assertNull(AppPasswordRevoker.revocationUrl("http://cloud.example.tld/"))
        assertNull(AppPasswordRevoker.revocationUrl(""))
        assertNull(AppPasswordRevoker.revocationUrl("https://"))
    }
}
