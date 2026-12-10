package com.revolut.revolutpay.sandbox.repository

import com.revolut.revolutpay.sandbox.model.InitiatePaymentRequest
import com.revolut.revolutpay.sandbox.model.Payment
import com.revolut.revolutpay.sandbox.model.PaymentMethod
import com.revolut.revolutpay.sandbox.network.CheckoutApi
import com.revolut.revolutpay.sandbox.network.SandboxManagementApi
import java.time.ZonedDateTime

internal class CheckoutRepository(
    private val checkoutApi: CheckoutApi,
    private val sandboxManagementApi: SandboxManagementApi,
) {

    suspend fun getPaymentMethods(merchantPublicKey: String): List<PaymentMethod> =
        checkoutApi.getPaymentMethods(
            merchantPublicKey = merchantPublicKey,
        ).toPaymentMethods()

    suspend fun initiatePayment(
        orderToken: String,
        userPaymentMethodId: String,
        screenWidth: Int,
        screenHeight: Int,
    ): Payment =
        checkoutApi.initiatePayment(
            orderToken = orderToken,
            request = InitiatePaymentRequest(
                paymentMethod = InitiatePaymentRequest.PaymentMethod(
                    userPaymentMethodId = userPaymentMethodId,
                    environment = InitiatePaymentRequest.Environment(
                        screenWidth = screenWidth,
                        screenHeight = screenHeight,
                        timeZoneUtcOffset = timeZoneUtcOffset(),
                    ),
                ),
            ),
        ).toPayment()

    private fun timeZoneUtcOffset(): Int = ZonedDateTime.now().offset.totalSeconds / 60

    suspend fun acceptPayment(paymentToken: String) {
        sandboxManagementApi.acceptPayment(paymentToken)
    }
}
