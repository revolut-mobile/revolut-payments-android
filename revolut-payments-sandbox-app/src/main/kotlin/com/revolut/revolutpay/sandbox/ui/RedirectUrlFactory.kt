package com.revolut.revolutpay.sandbox.ui

import android.net.Uri
import com.revolut.revolutpay.sandbox.deeplink.DeepLinkData

internal object RedirectUrlFactory {

    fun create(deepLink: DeepLinkData, result: PaymentResult): Uri? {
        val returnUrl = deepLink.mobileReturnUrl ?: deepLink.returnUrl ?: return null
        val params = buildList {
            when (result) {
                is PaymentResult.Succeeded -> add(SUCCESS_PARAM to SUCCESS_VALUE)
                is PaymentResult.Failed -> add(
                    FAILURE_PARAM to (result.reason ?: UNKNOWN_ERROR_REASON)
                )

                is PaymentResult.DroppedOff -> add(DROP_OFF_PARAM to DROP_OFF_VALUE)
            }
            add(ORDER_ID_PARAM to deepLink.orderToken)
        }
        val builder = Uri.parse(returnUrl).buildUpon()
        params.forEach { (name, value) -> builder.appendQueryParameter(name, value) }
        return builder.build()
    }

    private const val SUCCESS_PARAM = "_rp_s"
    private const val SUCCESS_VALUE = "true"
    private const val FAILURE_PARAM = "_rp_fr"
    private const val DROP_OFF_PARAM = "_rp_dos"
    private const val DROP_OFF_VALUE = "payment_summary"
    private const val ORDER_ID_PARAM = "_rp_oid"
    private const val UNKNOWN_ERROR_REASON = "UNKNOWN"
}
