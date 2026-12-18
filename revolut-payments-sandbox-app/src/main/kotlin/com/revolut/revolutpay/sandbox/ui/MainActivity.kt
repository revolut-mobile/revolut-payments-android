package com.revolut.revolutpay.sandbox.ui

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.core.os.BundleCompat
import com.revolut.revolutpay.sandbox.R

internal class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        supportFragmentManager.setFragmentResultListener(CheckoutFragment.CHECKOUT_RESULT_KEY, this) { _, bundle ->
            val redirectUri = BundleCompat.getParcelable(bundle, CheckoutFragment.KEY_REDIRECT_URI, Uri::class.java)
            redirectUri?.let(::openRedirect)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        intent.data?.let { uri -> findCheckoutFragment()?.onDeeplink(uri) }
    }

    private fun findCheckoutFragment(): CheckoutFragment? =
        supportFragmentManager.findFragmentById(R.id.checkoutContainer) as? CheckoutFragment

    private fun openRedirect(redirectUri: Uri) {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, redirectUri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (exception: ActivityNotFoundException) {
            Log.w(LOG_TAG, "No activity found to handle redirect $redirectUri", exception)
        }
    }

    private companion object {

        const val LOG_TAG = "MainActivity"
    }
}
