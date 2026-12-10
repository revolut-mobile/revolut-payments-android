package com.revolut.revolutpay.sandbox.repository

import com.revolut.revolutpay.sandbox.model.AuthToken
import com.revolut.revolutpay.sandbox.model.SignInConfirmRequest
import com.revolut.revolutpay.sandbox.model.SignUpRequest
import com.revolut.revolutpay.sandbox.network.SignInApi
import com.revolut.revolutpay.sandbox.storage.AuthTokenStore

internal class SignInRepository(
    private val api: SignInApi,
    private val authTokenStore: AuthTokenStore,
) {

    suspend fun signUp(phone: String, merchantPublicKey: String) {
        api.signUp(
            body = SignUpRequest(phone),
            merchantPublicKey = merchantPublicKey,
        )
    }

    suspend fun confirmSignIn(phone: String, otp: String): AuthToken {
        val authToken = api.confirmSignIn(
            body = SignInConfirmRequest(
                phone = phone,
                otp = otp,
            ),
        ).toAuthToken()
        authTokenStore.setAccessToken(authToken.accessToken)
        return authToken
    }
}
