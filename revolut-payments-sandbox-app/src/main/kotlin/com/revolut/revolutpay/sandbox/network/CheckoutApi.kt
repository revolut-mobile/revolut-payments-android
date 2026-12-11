package com.revolut.revolutpay.sandbox.network

import com.revolut.revolutpay.sandbox.model.InitiatePaymentRequest
import com.revolut.revolutpay.sandbox.model.response.PaymentMethodsResponse
import com.revolut.revolutpay.sandbox.model.response.PaymentResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Headers
import retrofit2.http.POST
import retrofit2.http.Path

internal interface CheckoutApi {

    @Headers("Wrap-Payment-Methods: true")
    @GET("api/revolut-pay/payment-methods")
    suspend fun getPaymentMethods(
        @Header("Revolut-Pay-Merchant-Public-Key") merchantPublicKey: String,
    ): PaymentMethodsResponse

    @Headers("Revolut-Pay-Rely-On-Auth-Challenge: true")
    @POST("api/public/orders/{orderToken}/payments")
    suspend fun initiatePayment(
        @Path("orderToken") orderToken: String,
        @Body request: InitiatePaymentRequest,
    ): PaymentResponse
}
