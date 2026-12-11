package com.revolut.revolutpay.sandbox.model.response

import com.revolut.revolutpay.sandbox.model.AuthToken
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class AuthTokenResponse(
    val token: Token,
) {

    @Serializable
    data class Token(
        @SerialName("access_token") val accessToken: String,
    )

    fun toAuthToken(): AuthToken = AuthToken(token.accessToken)
}
