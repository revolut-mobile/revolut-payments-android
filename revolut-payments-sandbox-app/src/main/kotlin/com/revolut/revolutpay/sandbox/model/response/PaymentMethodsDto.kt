package com.revolut.revolutpay.sandbox.model.response

import com.revolut.revolutpay.sandbox.model.PaymentMethod
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class PaymentMethodsDto(
    @SerialName("payment_methods") val paymentMethods: List<PaymentMethodDto>,
) {

    @Serializable
    data class PaymentMethodDto(
        val id: String,
        val type: String,
    )

    fun toDomain(): List<PaymentMethod> = paymentMethods.map { it.toDomain() }

    private fun PaymentMethodDto.toDomain(): PaymentMethod = PaymentMethod(id, type)
}