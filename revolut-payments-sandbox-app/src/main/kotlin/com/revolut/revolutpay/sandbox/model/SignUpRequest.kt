package com.revolut.revolutpay.sandbox.model

import kotlinx.serialization.Serializable

@Serializable
internal class SignUpRequest(val phone: String)