package com.revolut.revolutpay.sandbox.model

internal data class Payment(
    val token: String,
    val state: State,
    val reason: String?,
) {

    enum class State {
        SUCCESS,
        FAILURE,
        CHALLENGE,
    }
}