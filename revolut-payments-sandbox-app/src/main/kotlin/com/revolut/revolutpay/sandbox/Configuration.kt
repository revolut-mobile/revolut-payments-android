package com.revolut.revolutpay.sandbox

internal object Configuration {

    object Endpoints {
        const val MERCHANT_BASE_URL = "https://sandbox-merchant.revolut.com"
        const val SANDBOX_MANAGEMENT_BASE_URL = "https://sandbox-merchant-mgmt.revolut.com"
    }

    object Headers {
        const val REVOLUT_API_VERSION = "2025-06-04"
    }
}
