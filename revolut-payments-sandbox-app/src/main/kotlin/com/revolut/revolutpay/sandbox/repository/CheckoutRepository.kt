package com.revolut.revolutpay.sandbox.repository

import com.revolut.revolutpay.sandbox.model.InitiatePaymentRequest
import com.revolut.revolutpay.sandbox.model.Payment
import com.revolut.revolutpay.sandbox.model.PaymentMethod
import com.revolut.revolutpay.sandbox.network.CheckoutService
import com.revolut.revolutpay.sandbox.network.SandboxManagementService
import com.revolut.revolutpay.sandbox.provider.ScreenDimensionsProvider
import java.time.ZonedDateTime

internal class CheckoutRepository(
    private val checkoutService: CheckoutService,
    private val publicCheckoutService: CheckoutService,
    private val sandboxManagementService: SandboxManagementService,
    private val screenDimensionsProvider: ScreenDimensionsProvider,
) {

    suspend fun getAccountPaymentMethod(merchantPublicKey: String): PaymentMethod? =
        checkoutService.getPaymentMethods(merchantPublicKey)
            .toDomain()
            .firstOrNull { it.type == REVOLUT_ACCOUNT_PAYMENT_METHOD_TYPE }

    suspend fun initiatePayment(
        orderToken: String,
        userPaymentMethodId: String,
        saveFor: String?,
    ): Payment =
        checkoutService.initiatePayment(
            orderToken = orderToken,
            request = InitiatePaymentRequest(
                paymentMethod = InitiatePaymentRequest.PaymentMethod(
                    userPaymentMethodId = userPaymentMethodId,
                    saveFor = saveFor,
                    environment = InitiatePaymentRequest.Environment(
                        screenWidth = screenDimensionsProvider.screenWidth(),
                        screenHeight = screenDimensionsProvider.screenHeight(),
                        timeZoneUtcOffset = timeZoneUtcOffset(),
                    ),
                ),
            ),
        ).toDomain()

    suspend fun acceptPayment(paymentToken: String) {
        sandboxManagementService.acceptPayment(paymentToken)
    }

    suspend fun getPayment(paymentToken: String): Payment =
        publicCheckoutService.getPayment(paymentToken).toDomain()

    suspend fun failPayment(paymentToken: String) {
        publicCheckoutService.failPayment(paymentToken)
    }

    suspend fun cancelOrder(orderToken: String, merchantPublicKey: String) {
        publicCheckoutService.cancelOrder(
            orderToken = orderToken,
            authorization = "Bearer $merchantPublicKey",
        )
    }

    private fun timeZoneUtcOffset(): Int = ZonedDateTime.now().offset.totalSeconds / 60

    private companion object {
        const val REVOLUT_ACCOUNT_PAYMENT_METHOD_TYPE = "REVOLUT_ACCOUNT"
    }
}
