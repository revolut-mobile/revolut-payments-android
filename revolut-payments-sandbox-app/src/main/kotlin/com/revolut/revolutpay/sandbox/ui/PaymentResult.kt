package com.revolut.revolutpay.sandbox.ui

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
internal sealed interface PaymentResult : Parcelable {

    data object Succeeded : PaymentResult

    data class Failed(val reason: String?) : PaymentResult

    data object DroppedOff : PaymentResult
}
