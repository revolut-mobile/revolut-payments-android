package com.revolut.revolutpay.sandbox.deeplink

import android.net.Uri

internal class DeeplinkParser {

    fun canHandle(uri: Uri): Boolean =
        uri.scheme == SCHEME && uri.host == HOST && uri.path == PATH

    fun parse(uri: Uri): DeepLinkData? {
        if (!canHandle(uri)) return null
        val merchantPublicKey = uri.getQueryParameter(PUBLIC_KEY_PARAM) ?: return null
        val orderToken = uri.getQueryParameter(ORDER_TOKEN_PARAM) ?: return null
        return DeepLinkData(
            merchantPublicKey = merchantPublicKey,
            orderToken = orderToken,
            returnUrl = uri.getQueryParameter(RETURN_URL_PARAM),
            mobileReturnUrl = uri.getQueryParameter(MOBILE_RETURN_URL_PARAM),
            mobileBrowser = uri.getQueryParameter(MOBILE_BROWSER_PARAM),
            checkoutMode = checkoutMode(uri),
            source = uri.getQueryParameter(SOURCE_PARAM),
            bnplRequested = uri.getQueryParameter(BNPL_PARAM)?.lowercase()?.toBooleanStrictOrNull() ?: BNPL_REQUESTED_BY_DEFAULT,
            shouldAppendParamsAsHash = uri.getQueryParameter(RETURN_PARAMS_TYPE_PARAM) == HASH_VALUE,
            paymentConfiguration = paymentConfiguration(uri),
            rampOrder = uri.getQueryParameter(RAMP_ORDER_PARAM),
            preferredMode = uri.getQueryParameter(PREFERRED_MODE_PARAM),
            features = features(uri),
        )
    }

    private fun checkoutMode(uri: Uri): DeepLinkData.CheckoutMode = when {
        uri.getQueryParameter(SAVE_FOR_PARAM) == MERCHANT_VALUE -> DeepLinkData.CheckoutMode.MerchantInitiated
        uri.getQueryParameter(SPM_PARAM).toBoolean() -> DeepLinkData.CheckoutMode.CustomerInitiated
        else -> DeepLinkData.CheckoutMode.Regular(
            requestShipping = uri.getQueryParameter(REQUEST_SHIPPING_PARAM).toBoolean(),
        )
    }

    private fun paymentConfiguration(uri: Uri): DeepLinkData.PaymentConfiguration? {
        val paymentTokenToConfirm = uri.getQueryParameter(PAYMENT_TOKEN_PARAM)
        val splitBillParams = splitBillPaymentParams(uri)
        val paymentIntentId = uri.getQueryParameter(PAYMENT_INTENT_ID_PARAM)
        if (paymentTokenToConfirm == null && splitBillParams == null && paymentIntentId == null) return null
        return DeepLinkData.PaymentConfiguration(
            paymentTokenToConfirm = paymentTokenToConfirm,
            splitBillParams = splitBillParams,
            paymentIntentId = paymentIntentId,
        )
    }

    private fun splitBillPaymentParams(uri: Uri): DeepLinkData.SplitBillPaymentParams? {
        val amount = uri.getQueryParameter(AMOUNT_PARAM)?.toLongOrNull() ?: return null
        return DeepLinkData.SplitBillPaymentParams(
            amount = amount,
            tipAmount = uri.getQueryParameter(TIP_AMOUNT_PARAM)?.toLongOrNull(),
            idempotencyKey = uri.getQueryParameter(IDEMPOTENCY_KEY_PARAM),
        )
    }

    private fun features(uri: Uri): Set<String> =
        uri.getQueryParameter(FEATURES_PARAM)
            ?.split(FEATURES_SEPARATOR)
            ?.map(String::trim)
            ?.filter(String::isNotBlank)
            ?.toSet()
            .orEmpty()

    private companion object {

        const val SCHEME = "revolut-payments-sandbox"
        const val HOST = "app"
        const val PATH = "/revolut-pay"

        const val PUBLIC_KEY_PARAM = "publicKey"
        const val ORDER_TOKEN_PARAM = "orderToken"
        const val RETURN_URL_PARAM = "returnUrl"
        const val MOBILE_RETURN_URL_PARAM = "mobileReturnUrl"
        const val MOBILE_BROWSER_PARAM = "mobileBrowser"
        const val REQUEST_SHIPPING_PARAM = "requestShipping"
        const val RETURN_PARAMS_TYPE_PARAM = "returnParamsType"
        const val HASH_VALUE = "hash"
        const val SAVE_FOR_PARAM = "saveFor"
        const val MERCHANT_VALUE = "merchant"
        const val SPM_PARAM = "spm"
        const val SOURCE_PARAM = "src"
        const val BNPL_PARAM = "bnpl"
        const val BNPL_REQUESTED_BY_DEFAULT = true
        const val PAYMENT_TOKEN_PARAM = "paymentToken"
        const val AMOUNT_PARAM = "amt"
        const val TIP_AMOUNT_PARAM = "tipAmt"
        const val IDEMPOTENCY_KEY_PARAM = "payKey"
        const val PAYMENT_INTENT_ID_PARAM = "pi"
        const val RAMP_ORDER_PARAM = "rampOrder"
        const val PREFERRED_MODE_PARAM = "preferredMode"
        const val FEATURES_PARAM = "features"
        const val FEATURES_SEPARATOR = ","
    }
}
