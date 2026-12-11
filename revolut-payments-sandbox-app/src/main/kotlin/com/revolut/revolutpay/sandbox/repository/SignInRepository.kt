package com.revolut.revolutpay.sandbox.repository

import com.revolut.revolutpay.sandbox.model.AuthToken
import com.revolut.revolutpay.sandbox.model.SignInConfirmRequest
import com.revolut.revolutpay.sandbox.model.SignUpRequest
import com.revolut.revolutpay.sandbox.network.SignInApi

internal class SignInRepository(private val api: SignInApi) {

    suspend fun signUp(phone: String, merchantPublicKey: String) {
        api.signUp(
            body = SignUpRequest(phone),
            merchantPublicKey = merchantPublicKey,
        )
    }

    suspend fun confirmSignIn(phone: String, otp: String): AuthToken =
        api.confirmSignIn(
            body = SignInConfirmRequest(
                phone = phone,
                otp = otp,
            ),
        ).toAuthToken()
}