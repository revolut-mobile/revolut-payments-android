package com.revolut.revolutpay.sandbox.storage

internal class AuthTokenStore {

    @Volatile
    private var accessToken: String? = null

    @Synchronized
    fun getAccessToken(): String? = accessToken

    @Synchronized
    fun setAccessToken(accessToken: String) {
        this.accessToken = accessToken
    }
}
