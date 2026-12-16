package com.revolut.revolutpay.sandbox.ui

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.revolut.revolutpay.sandbox.di.SandboxDependencies

internal object MainViewModelFactory {

    val Factory: ViewModelProvider.Factory = viewModelFactory {
        initializer {
            MainViewModel(
                signInRepository = SandboxDependencies.signInRepository,
                checkoutRepository = SandboxDependencies.checkoutRepository,
                applicationScope = SandboxDependencies.applicationScope,
            )
        }
    }
}