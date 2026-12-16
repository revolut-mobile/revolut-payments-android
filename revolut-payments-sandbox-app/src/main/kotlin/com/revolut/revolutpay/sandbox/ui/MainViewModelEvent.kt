package com.revolut.revolutpay.sandbox.ui

import android.net.Uri

internal sealed interface MainViewModelEvent {

    data class CheckoutClosed(val redirectUri: Uri?) : MainViewModelEvent
}
