package com.revolut.revolutpay.sandbox.model.response

import com.revolut.revolutpay.sandbox.model.PaymentMethod as DomainPaymentMethod
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class PaymentMethodsResponse(
    @SerialName("payment_methods") val paymentMethods: List<PaymentMethod>,
) {

    @Serializable
    data class PaymentMethod(
        val id: String,
        val type: String,
    )

    fun toPaymentMethods(): List<DomainPaymentMethod> = paymentMethods.map { it.toPaymentMethod() }

    private fun PaymentMethod.toPaymentMethod(): DomainPaymentMethod = DomainPaymentMethod(id, type)
}
