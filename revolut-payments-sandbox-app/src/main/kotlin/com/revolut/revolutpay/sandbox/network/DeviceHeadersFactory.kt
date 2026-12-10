package com.revolut.revolutpay.sandbox.network

import android.content.Context
import android.os.Build
import com.revolut.revolutpay.sandbox.repository.DeviceIdRepository
import java.util.TimeZone

internal class DeviceHeadersFactory(context: Context) {

    private val appContext = context.applicationContext
    private val deviceIdRepository = DeviceIdRepository(appContext)

    fun makeHeaders(): Map<String, String> =
        mapOf(
            "User-Agent" to userAgent(),
            "Revolut-Device-Id" to deviceIdRepository.getOrCreateDeviceId(),
            "Revolut-Device-Model" to deviceModel(),
            "Revolut-Client-Version" to clientVersion(),
            "Revolut-Timezone" to TimeZone.getDefault().id,
        )

    private fun userAgent(): String =
        "Revolut/${bundleIdentifier()} ${clientVersion()} (${deviceModel()}; Android ${Build.VERSION.RELEASE})"

    private fun bundleIdentifier(): String = appContext.packageName

    private fun clientVersion(): String =
        runCatching {
            @Suppress("DEPRECATION")
            appContext.packageManager.getPackageInfo(appContext.packageName, 0).versionName
        }.getOrNull() ?: "1.0"

    private fun deviceModel(): String = Build.MODEL
}
