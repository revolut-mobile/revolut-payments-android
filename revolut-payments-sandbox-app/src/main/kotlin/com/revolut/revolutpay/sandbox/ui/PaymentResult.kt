package com.revolut.revolutpay.sandbox.ui

internal sealed interface PaymentResult {

    data object Succeeded : PaymentResult

    data class Failed(val reason: String?) : PaymentResult

    data object DroppedOff : PaymentResult
}
