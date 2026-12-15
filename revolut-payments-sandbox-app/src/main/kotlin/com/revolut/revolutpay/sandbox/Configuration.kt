package com.revolut.revolutpay.sandbox

internal object Configuration {

    object Endpoints {
        const val MERCHANT_BASE_URL = "https://sandbox-merchant.revolut.com"
        const val SANDBOX_MANAGEMENT_BASE_URL = "https://sandbox-merchant-mgmt.revolut.com"
    }

    object Headers {
        const val REVOLUT_API_VERSION = "2025-06-04"
    }

    object Sandbox {
        const val PHONE = "+447754634147"
        const val OTP = "1234"
    }
}
