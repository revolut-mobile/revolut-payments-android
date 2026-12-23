package com.revolut.revolutpay.sandbox.network

import com.revolut.revolutpay.sandbox.model.InitiatePaymentRequest
import com.revolut.revolutpay.sandbox.model.response.PaymentDto
import com.revolut.revolutpay.sandbox.model.response.PaymentMethodsDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Headers
import retrofit2.http.POST
import retrofit2.http.Path

internal interface CheckoutService {

    @Headers("Wrap-Payment-Methods: true")
    @GET("api/revolut-pay/payment-methods")
    suspend fun getPaymentMethods(
        @Header("Revolut-Pay-Merchant-Public-Key") merchantPublicKey: String,
    ): PaymentMethodsDto

    @Headers("Revolut-Pay-Rely-On-Auth-Challenge: true")
    @POST("api/public/orders/{orderToken}/payments")
    suspend fun initiatePayment(
        @Path("orderToken") orderToken: String,
        @Body request: InitiatePaymentRequest,
    ): PaymentDto

    @POST("api/public/payments/{paymentToken}/fail")
    suspend fun failPayment(@Path("paymentToken") paymentToken: String)

    @GET("api/public/payments/{paymentToken}")
    suspend fun getPayment(@Path("paymentToken") paymentToken: String): PaymentDto

    @POST("api/public/orders/{orderToken}/cancel")
    suspend fun cancelOrder(
        @Path("orderToken") orderToken: String,
        @Header("Authorization") authorization: String,
    )
}