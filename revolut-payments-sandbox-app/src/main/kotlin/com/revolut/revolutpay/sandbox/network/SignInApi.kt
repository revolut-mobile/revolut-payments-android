package com.revolut.revolutpay.sandbox.network

import com.revolut.revolutpay.sandbox.model.SignInConfirmRequest
import com.revolut.revolutpay.sandbox.model.SignUpRequest
import com.revolut.revolutpay.sandbox.model.response.AuthTokenResponse
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

internal interface SignInApi {

    @POST("api/revolut-pay/user-auth/signup")
    suspend fun signUp(
        @Body body: SignUpRequest,
        @Header("Revolut-Pay-Merchant-Public-Key") merchantPublicKey: String,
    )

    @POST("api/revolut-pay/user-auth/signin/confirm")
    suspend fun confirmSignIn(@Body body: SignInConfirmRequest): AuthTokenResponse
}
