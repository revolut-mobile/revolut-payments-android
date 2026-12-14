package com.revolut.revolutpay.sandbox.repository

import com.revolut.revolutpay.sandbox.model.InitiatePaymentRequest
import com.revolut.revolutpay.sandbox.model.Payment
import com.revolut.revolutpay.sandbox.model.PaymentMethod
import com.revolut.revolutpay.sandbox.network.CheckoutService
import com.revolut.revolutpay.sandbox.network.SandboxManagementService
import java.time.ZonedDateTime

internal class CheckoutRepository(
    private val checkoutService: CheckoutService,
    private val sandboxManagementService: SandboxManagementService,
) {

    suspend fun getPaymentMethods(merchantPublicKey: String): List<PaymentMethod> =
        checkoutService.getPaymentMethods(
            merchantPublicKey = merchantPublicKey,
        ).toDomain()

    suspend fun initiatePayment(
        orderToken: String,
        userPaymentMethodId: String,
        screenWidth: Int,
        screenHeight: Int,
    ): Payment =
        checkoutService.initiatePayment(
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
        ).toDomain()

    private fun timeZoneUtcOffset(): Int = ZonedDateTime.now().offset.totalSeconds / 60

    suspend fun acceptPayment(paymentToken: String) {
        sandboxManagementService.acceptPayment(paymentToken)
    }
}
