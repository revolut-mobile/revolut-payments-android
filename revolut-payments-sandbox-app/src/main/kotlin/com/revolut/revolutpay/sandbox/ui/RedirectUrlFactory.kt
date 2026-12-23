package com.revolut.revolutpay.sandbox.ui

import android.net.Uri
import com.revolut.revolutpay.sandbox.deeplink.DeepLinkData

internal object RedirectUrlFactory {

    fun create(deepLink: DeepLinkData, result: PaymentResult): Uri? {
        val returnUrl = deepLink.mobileReturnUrl ?: deepLink.returnUrl ?: return null
        val params = buildParams(deepLink, result)
        val uri = Uri.parse(returnUrl)
        return if (deepLink.returnWithHash) {
            appendAsFragment(uri, params)
        } else {
            appendAsQuery(uri, params)
        }
    }

    private fun buildParams(deepLink: DeepLinkData, result: PaymentResult): List<Pair<String, String>> = buildList {
        when (result) {
            is PaymentResult.Succeeded -> add(SUCCESS_PARAM to SUCCESS_VALUE)
            is PaymentResult.Failed -> add(FAILURE_PARAM to (result.reason ?: UNKNOWN_ERROR_REASON))
            is PaymentResult.DroppedOff -> add(DROP_OFF_PARAM to DROP_OFF_VALUE)
        }
        add(ORDER_ID_PARAM to deepLink.orderToken)
    }

    private fun appendAsQuery(uri: Uri, params: List<Pair<String, String>>): Uri {
        val builder = uri.buildUpon().query(null)
        val resultNames = params.map { it.first }.toSet()
        uri.queryParameterNames
            .filterNot { name -> name in resultNames }
            .forEach { name ->
                uri.getQueryParameters(name).forEach { value -> builder.appendQueryParameter(name, value) }
            }
        params.forEach { (name, value) -> builder.appendQueryParameter(name, value) }
        return builder.build()
    }

    private fun appendAsFragment(uri: Uri, params: List<Pair<String, String>>): Uri {
        val paramsQuery = params.joinToString(separator = PARAMS_SEPARATOR) { (name, value) ->
            Uri.encode(name) + PARAM_VALUE_SEPARATOR + Uri.encode(value)
        }
        val fragment = uri.encodedFragment
            ?.takeIf { it.isNotEmpty() }
            ?.removeSuffix(PARAMS_SEPARATOR)
            ?.takeIf { it.isNotEmpty() }
            ?.plus(PARAMS_SEPARATOR + paramsQuery)
            ?: paramsQuery
        return uri.buildUpon().encodedFragment(fragment).build()
    }

    private const val SUCCESS_PARAM = "_rp_s"
    private const val SUCCESS_VALUE = "true"
    private const val FAILURE_PARAM = "_rp_fr"
    private const val DROP_OFF_PARAM = "_rp_dos"
    private const val DROP_OFF_VALUE = "payment_summary"
    private const val ORDER_ID_PARAM = "_rp_oid"
    private const val UNKNOWN_ERROR_REASON = "UNKNOWN"
    private const val PARAMS_SEPARATOR = "&"
    private const val PARAM_VALUE_SEPARATOR = "="
}
