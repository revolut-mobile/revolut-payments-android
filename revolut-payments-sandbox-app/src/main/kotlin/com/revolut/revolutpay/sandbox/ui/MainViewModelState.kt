package com.revolut.revolutpay.sandbox.ui

internal sealed interface MainViewModelState {

    data object Idle : MainViewModelState

    data object Loading : MainViewModelState

    data class SignedIn(
        val userPaymentMethodId: String?,
        val saveFor: String?,
        val processing: Boolean = false,
    ) : MainViewModelState

    data object PaymentSucceeded : MainViewModelState

    data class PaymentFailed(val reason: String?) : MainViewModelState

    data class Error(val reason: String?) : MainViewModelState
}
