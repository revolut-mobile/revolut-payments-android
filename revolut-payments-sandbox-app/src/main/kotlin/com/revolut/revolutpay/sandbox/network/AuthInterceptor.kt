package com.revolut.revolutpay.sandbox.network

import com.revolut.revolutpay.sandbox.storage.AuthTokenStore
import okhttp3.Interceptor
import okhttp3.Response

internal class AuthInterceptor(private val authTokenStore: AuthTokenStore) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val accessToken = authTokenStore.getAccessToken()
            ?: return chain.proceed(chain.request())
        val request = chain.request().newBuilder()
            .header("Authorization", "Basic $accessToken")
            .build()
        return chain.proceed(request)
    }
}
