package com.revolut.revolutpay.sandbox

import android.app.Application
import com.revolut.revolutpay.sandbox.di.SandboxDependencies

class SandboxApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        SandboxDependencies.configure(this)
    }
}

