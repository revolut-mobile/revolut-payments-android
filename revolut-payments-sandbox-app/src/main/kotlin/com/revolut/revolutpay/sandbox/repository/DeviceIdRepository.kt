package com.revolut.revolutpay.sandbox.repository

import android.content.Context
import java.util.UUID
import androidx.core.content.edit

internal class DeviceIdRepository(context: Context) {

    private val preferences = context.applicationContext.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

    fun getOrCreateDeviceId(): String {
        preferences.getString(DEVICE_ID_KEY, null)?.let { return it }

        val deviceId = UUID.randomUUID().toString()
        preferences.edit { putString(DEVICE_ID_KEY, deviceId) }
        return deviceId
    }

    private companion object {
        const val PREFERENCES_NAME = "device-id"
        const val DEVICE_ID_KEY = "device-id"
    }
}
