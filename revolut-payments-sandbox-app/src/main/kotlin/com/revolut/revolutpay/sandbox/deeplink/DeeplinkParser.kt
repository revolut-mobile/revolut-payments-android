package com.revolut.revolutpay.sandbox.deeplink

import android.net.Uri

internal class DeeplinkParser {

    fun canHandle(uri: Uri): Boolean =
        uri.scheme == SCHEME && uri.host == HOST && uri.path in PATHS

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
            paymentTokenToConfirm = uri.getQueryParameter(PAYMENT_TOKEN_PARAM),
            preferredMode = uri.getQueryParameter(PREFERRED_MODE_PARAM),
            features = features(uri),
            returnWithHash = uri.getQueryParameter(RETURN_PARAMS_TYPE_PARAM) == HASH_VALUE,
        )
    }

    private fun checkoutMode(uri: Uri): DeepLinkData.CheckoutMode = when {
        uri.getQueryParameter(SAVE_FOR_PARAM) == MERCHANT_VALUE -> DeepLinkData.CheckoutMode.MerchantInitiated
        uri.getQueryParameter(SPM_PARAM).toBoolean() -> DeepLinkData.CheckoutMode.CustomerInitiated
        else -> DeepLinkData.CheckoutMode.Regular(
            requestShipping = uri.getQueryParameter(REQUEST_SHIPPING_PARAM).toBoolean(),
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
        val PATHS = setOf(PATH_REVOLUT_PAY, PATH_PAYMENTS_REVOLUT_PAY)
        const val PATH_REVOLUT_PAY = "/revolut-pay"
        const val PATH_PAYMENTS_REVOLUT_PAY = "/payments-revolut-pay"

        const val PUBLIC_KEY_PARAM = "publicKey"
        const val ORDER_TOKEN_PARAM = "orderToken"
        const val RETURN_URL_PARAM = "returnUrl"
        const val MOBILE_RETURN_URL_PARAM = "mobileReturnUrl"
        const val MOBILE_BROWSER_PARAM = "mobileBrowser"
        const val REQUEST_SHIPPING_PARAM = "requestShipping"
        const val SAVE_FOR_PARAM = "saveFor"
        const val MERCHANT_VALUE = "merchant"
        const val SPM_PARAM = "spm"
        const val SOURCE_PARAM = "src"
        const val BNPL_PARAM = "bnpl"
        const val BNPL_REQUESTED_BY_DEFAULT = true
        const val PAYMENT_TOKEN_PARAM = "paymentToken"
        const val PREFERRED_MODE_PARAM = "preferredMode"
        const val FEATURES_PARAM = "features"
        const val FEATURES_SEPARATOR = ","
        const val RETURN_PARAMS_TYPE_PARAM = "returnParamsType"
        const val HASH_VALUE = "hash"
    }
}
