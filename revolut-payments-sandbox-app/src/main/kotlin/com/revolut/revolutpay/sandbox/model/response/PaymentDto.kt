package com.revolut.revolutpay.sandbox.model.response

import com.revolut.revolutpay.sandbox.model.Payment
import kotlinx.serialization.Serializable

@Serializable
internal data class PaymentDto(
    val token: String,
    val state: String,
    val reason: String? = null,
) {

    fun toDomain(): Payment {
        val paymentState = when (state) {
            "authorisation_passed", "authorisation_started", "authentication_verified",
            "capture_started", "captured", "completing", "completed", "authorised",
            -> Payment.State.SUCCESS

            "authentication_challenge" -> Payment.State.CHALLENGE

            else -> Payment.State.FAILURE
        }
        return Payment(token, paymentState, reason)
    }
}