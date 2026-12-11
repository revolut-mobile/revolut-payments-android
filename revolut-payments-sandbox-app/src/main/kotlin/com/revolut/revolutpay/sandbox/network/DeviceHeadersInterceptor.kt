package com.revolut.revolutpay.sandbox.network

import android.content.Context
import okhttp3.Interceptor
import okhttp3.Response

internal class DeviceHeadersInterceptor(context: Context) : Interceptor {

    private val deviceHeadersFactory = DeviceHeadersFactory(context)

    override fun intercept(chain: Interceptor.Chain): Response {
        val requestBuilder = chain.request().newBuilder()
        deviceHeadersFactory.makeHeaders().forEach { (name, value) -> requestBuilder.header(name, value) }
        return chain.proceed(requestBuilder.build())
    }
}
