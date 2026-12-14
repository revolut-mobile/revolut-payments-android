package com.revolut.revolutpay.sandbox.network

import com.revolut.revolutpay.sandbox.Configuration
import okhttp3.Interceptor
import okhttp3.Response

internal class ApiVersionInterceptor : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request().newBuilder()
            .header("Accept", "*/*")
            .header("Revolut-Api-Version", Configuration.Headers.REVOLUT_API_VERSION)
            .build()
        return chain.proceed(request)
    }
}
