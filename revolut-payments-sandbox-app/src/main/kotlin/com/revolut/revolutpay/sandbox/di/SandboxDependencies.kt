package com.revolut.revolutpay.sandbox.di

import android.content.Context
import com.revolut.revolutpay.sandbox.BuildConfig
import com.revolut.revolutpay.sandbox.Configuration
import com.revolut.revolutpay.sandbox.network.ApiVersionInterceptor
import com.revolut.revolutpay.sandbox.network.AuthInterceptor
import com.revolut.revolutpay.sandbox.network.CheckoutService
import com.revolut.revolutpay.sandbox.network.DeviceHeadersInterceptor
import com.revolut.revolutpay.sandbox.network.SandboxManagementService
import com.revolut.revolutpay.sandbox.network.SignInApi
import com.revolut.revolutpay.sandbox.provider.ScreenDimensionsProvider
import com.revolut.revolutpay.sandbox.repository.CheckoutRepository
import com.revolut.revolutpay.sandbox.repository.SignInRepository
import com.revolut.revolutpay.sandbox.storage.AuthTokenStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

private val converterFactory = Json {
    encodeDefaults = true
    ignoreUnknownKeys = true
    explicitNulls = false
}.asConverterFactory("application/json".toMediaType())

internal object SandboxDependencies {

    internal lateinit var signInRepository: SignInRepository
        private set

    internal lateinit var checkoutRepository: CheckoutRepository
        private set

    internal val applicationScope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    fun configure(context: Context) {
        val appContext = context.applicationContext
        val authTokenStore = AuthTokenStore()
        val okHttpClient = OkHttpClient.Builder()
            .addInterceptor(DeviceHeadersInterceptor(appContext))
            .addInterceptor(ApiVersionInterceptor())
            .addInterceptor(loggingInterceptor())
            .build()
        val authenticatedOkHttpClient = OkHttpClient.Builder()
            .addInterceptor(DeviceHeadersInterceptor(appContext))
            .addInterceptor(ApiVersionInterceptor())
            .addInterceptor(AuthInterceptor(authTokenStore))
            .addInterceptor(loggingInterceptor())
            .build()
        val merchantRetrofit = Retrofit.Builder()
            .baseUrl(Configuration.Endpoints.MERCHANT_BASE_URL + "/")
            .client(okHttpClient)
            .addConverterFactory(converterFactory)
            .build()
        val authenticatedMerchantRetrofit = Retrofit.Builder()
            .baseUrl(Configuration.Endpoints.MERCHANT_BASE_URL + "/")
            .client(authenticatedOkHttpClient)
            .addConverterFactory(converterFactory)
            .build()
        val sandboxManagementRetrofit = Retrofit.Builder()
            .baseUrl(Configuration.Endpoints.SANDBOX_MANAGEMENT_BASE_URL + "/")
            .client(okHttpClient)
            .addConverterFactory(converterFactory)
            .build()

        signInRepository = SignInRepository(
            api = merchantRetrofit.create(SignInApi::class.java),
            authTokenStore = authTokenStore,
        )
        checkoutRepository = CheckoutRepository(
            checkoutService = authenticatedMerchantRetrofit.create(CheckoutService::class.java),
            publicCheckoutService = merchantRetrofit.create(CheckoutService::class.java),
            sandboxManagementService = sandboxManagementRetrofit.create(SandboxManagementService::class.java),
            screenDimensionsProvider = ScreenDimensionsProvider(appContext),
        )
    }
}

private fun loggingInterceptor(): HttpLoggingInterceptor = HttpLoggingInterceptor().apply {
    level = if (BuildConfig.DEBUG) {
        HttpLoggingInterceptor.Level.BODY
    } else {
        HttpLoggingInterceptor.Level.NONE
    }
}