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
    val paymentTokenToConfirm: String?,
    val preferredMode: String?,
    val features: Set<String>,
    val returnWithHash: Boolean,
) {

    val saveFor: String?
        get() = when (checkoutMode) {
            is CheckoutMode.MerchantInitiated -> "MERCHANT"
            is CheckoutMode.CustomerInitiated -> "CUSTOMER"
            is CheckoutMode.Regular -> null
        }

    internal sealed interface CheckoutMode {

        data object MerchantInitiated : CheckoutMode

        data object CustomerInitiated : CheckoutMode

        data class Regular(val requestShipping: Boolean) : CheckoutMode
    }
}
