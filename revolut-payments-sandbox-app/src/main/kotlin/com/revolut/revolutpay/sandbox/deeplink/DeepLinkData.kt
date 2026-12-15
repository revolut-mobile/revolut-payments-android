package com.revolut.revolutpay.sandbox.deeplink

internal data class DeepLinkData(
    val merchantPublicKey: String,
    val orderToken: String,
    val returnUrl: String?,
    val mobileReturnUrl: String?,
    val mobileBrowser: String?,
    val checkoutMode: CheckoutMode,
    val source: String?,
    val bnplRequested: Boolean,
    val shouldAppendParamsAsHash: Boolean,
    val paymentConfiguration: PaymentConfiguration?,
    val rampOrder: String?,
    val preferredMode: String?,
    val features: Set<String>,
) {

    val saveFor: String?
        get() = when (checkoutMode) {
            CheckoutMode.MerchantInitiated -> "MERCHANT"
            CheckoutMode.CustomerInitiated -> "CUSTOMER"
            is CheckoutMode.Regular -> null
        }

    internal sealed interface CheckoutMode {

        data object MerchantInitiated : CheckoutMode

        data object CustomerInitiated : CheckoutMode

        data class Regular(val requestShipping: Boolean) : CheckoutMode
    }

    internal data class PaymentConfiguration(
        val paymentTokenToConfirm: String?,
        val splitBillParams: SplitBillPaymentParams?,
        val paymentIntentId: String?,
    )

    internal data class SplitBillPaymentParams(
        val amount: Long,
        val tipAmount: Long?,
        val idempotencyKey: String?,
    )
}
