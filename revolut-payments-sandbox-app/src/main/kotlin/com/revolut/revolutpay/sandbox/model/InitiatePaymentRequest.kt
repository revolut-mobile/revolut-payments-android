package com.revolut.revolutpay.sandbox.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal class InitiatePaymentRequest(
    @SerialName("payment_method") val paymentMethod: PaymentMethod,
) {

    @Serializable
    class PaymentMethod(
        @SerialName("user_payment_method_id") val userPaymentMethodId: String,
        @SerialName("save_for") val saveFor: String? = null,
        val environment: Environment,
    ) {
        val type: String = "revolut_pay"
    }

    @Serializable
    class Environment(
        @SerialName("screen_width") val screenWidth: Int,
        @SerialName("screen_height") val screenHeight: Int,
        @SerialName("time_zone_utc_offset") val timeZoneUtcOffset: Int,
    ) {
        val type: String = "browser"
        @SerialName("color_depth") val colorDepth: Int = 24
        @SerialName("java_enabled") val javaEnabled: Boolean = false
    }
}
