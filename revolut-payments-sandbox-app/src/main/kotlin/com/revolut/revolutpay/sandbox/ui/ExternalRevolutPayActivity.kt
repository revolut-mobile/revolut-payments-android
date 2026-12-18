package com.revolut.revolutpay.sandbox.ui

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.os.BundleCompat
import com.revolut.revolutpay.sandbox.R

internal class ExternalRevolutPayActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        supportFragmentManager.setFragmentResultListener(CheckoutFragment.CHECKOUT_RESULT_KEY, this) { _, bundle ->
            val result = BundleCompat.getParcelable(bundle, CheckoutFragment.KEY_PAYMENT_RESULT, PaymentResult::class.java)
            when (result) {
                is PaymentResult.Succeeded -> setResult(Activity.RESULT_OK)

                is PaymentResult.Failed -> setResult(
                    Activity.RESULT_CANCELED,
                    Intent().putExtra(EXTRA_KEY_ERROR, result.reason ?: UNKNOWN_ERROR_REASON),
                )

                is PaymentResult.DroppedOff, null -> setResult(Activity.RESULT_CANCELED)
            }
        }
    }

    companion object {

        const val EXTRA_KEY_ERROR = "EXTRA_KEY_ERROR"
        const val UNKNOWN_ERROR_REASON = "UNKNOWN"
    }
}
