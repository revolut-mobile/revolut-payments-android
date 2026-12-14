package com.revolut.revolutpay.sandbox.network

import retrofit2.http.POST
import retrofit2.http.Path

internal interface SandboxManagementService {

    @POST("transactions/token/{paymentToken}/rev-payment-accept")
    suspend fun acceptPayment(@Path("paymentToken") paymentToken: String)
}