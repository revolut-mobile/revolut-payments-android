package com.revolut.revolutpay.sandbox.di

import android.content.Context
import com.revolut.revolutpay.sandbox.BuildConfig
import com.revolut.revolutpay.sandbox.Configuration
import com.revolut.revolutpay.sandbox.network.DeviceHeadersInterceptor
import com.revolut.revolutpay.sandbox.network.SignInApi
import com.revolut.revolutpay.sandbox.repository.SignInRepository
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

private val converterFactory = Json {
    encodeDefaults = true
    ignoreUnknownKeys = true
}.asConverterFactory("application/json".toMediaType())

internal object SandboxDependencies {

    internal lateinit var signInRepository: SignInRepository
        private set

    fun configure(context: Context) {
        val appContext = context.applicationContext
        val okHttpClient = OkHttpClient.Builder()
            .addInterceptor(DeviceHeadersInterceptor(appContext))
            .addInterceptor(
                HttpLoggingInterceptor().apply {
                    level = if (BuildConfig.DEBUG) {
                        HttpLoggingInterceptor.Level.BODY
                    } else {
                        HttpLoggingInterceptor.Level.NONE
                    }
                },
            )
            .build()
        val merchantRetrofit = Retrofit.Builder()
            .baseUrl(Configuration.Endpoints.MERCHANT_BASE_URL + "/")
            .client(okHttpClient)
            .addConverterFactory(converterFactory)
            .build()

        signInRepository = SignInRepository(merchantRetrofit.create(SignInApi::class.java))
    }
}