package com.revolut.revolutpay.sandbox.provider

import android.content.Context

internal class ScreenDimensionsProvider(private val context: Context) {

    fun screenWidth(): Int = context.resources.displayMetrics.widthPixels

    fun screenHeight(): Int = context.resources.displayMetrics.heightPixels
}
