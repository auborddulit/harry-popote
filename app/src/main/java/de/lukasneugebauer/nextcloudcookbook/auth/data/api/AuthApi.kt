package de.lukasneugebauer.nextcloudcookbook.auth.data.api

import com.haroldadmin.cnradapter.NetworkResponse
import de.lukasneugebauer.nextcloudcookbook.auth.data.remote.response.LoginEndpointResponse
import de.lukasneugebauer.nextcloudcookbook.auth.data.remote.response.LoginResponse
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.POST
import retrofit2.http.Url

interface AuthApi {
    @POST
    suspend fun getLoginEndpoint(
        @Url url: String,
    ): NetworkResponse<LoginEndpointResponse, Any>

    // The token is a temporary secret: it goes in the body of the request, never in its address.
    @FormUrlEncoded
    @POST
    suspend fun tryLogin(
        @Url url: String,
        @Field("token") token: String,
    ): NetworkResponse<LoginResponse, Any>
}
