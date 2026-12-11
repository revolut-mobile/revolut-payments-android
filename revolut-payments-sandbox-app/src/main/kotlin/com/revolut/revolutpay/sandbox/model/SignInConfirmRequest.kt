package com.revolut.revolutpay.sandbox.model

import kotlinx.serialization.Serializable

@Serializable
internal class SignInConfirmRequest(
    val phone: String,
    val otp: String,
)