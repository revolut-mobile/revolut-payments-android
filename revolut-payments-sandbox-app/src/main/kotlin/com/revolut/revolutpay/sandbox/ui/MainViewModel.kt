package com.revolut.revolutpay.sandbox.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.revolut.revolutpay.sandbox.Configuration
import com.revolut.revolutpay.sandbox.deeplink.DeepLinkData
import com.revolut.revolutpay.sandbox.model.Payment
import com.revolut.revolutpay.sandbox.repository.CheckoutRepository
import com.revolut.revolutpay.sandbox.repository.SignInRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException

internal class MainViewModel(
    private val signInRepository: SignInRepository,
    private val checkoutRepository: CheckoutRepository,
    private val applicationScope: CoroutineScope,
) : ViewModel() {

    private val _state = MutableStateFlow<MainViewModelState>(MainViewModelState.Idle)
    val state: StateFlow<MainViewModelState> = _state.asStateFlow()

    private val _events = Channel<MainViewModelEvent>(Channel.BUFFERED)
    val events: Flow<MainViewModelEvent> = _events.receiveAsFlow()

    private var deepLink: DeepLinkData? = null

    private var flowJob: Job? = null

    fun onDeepLink(deepLink: DeepLinkData) {
        if (this.deepLink == deepLink) return
        val pendingPaymentToken = (_state.value as? MainViewModelState.SignedIn)?.paymentToken
        cancelOngoingOrder(this.deepLink, pendingPaymentToken)
        this.deepLink = deepLink
        flowJob?.cancel()
        flowJob = viewModelScope.launch { loadData(deepLink) }
    }

    fun onActionButtonTap() {
        when (_state.value) {
            is MainViewModelState.Error -> tryAgain()
            is MainViewModelState.SignedIn -> onPayButtonTap()
            else -> Unit
        }
    }

    fun onPayButtonTap() {
        val state = _state.value
        if (state !is MainViewModelState.SignedIn || state.processing) return
        val deepLink = requireNotNull(deepLink)
        _state.value = state.copy(processing = true)
        flowJob?.cancel()
        flowJob = viewModelScope.launch { processPayment(deepLink, state.userPaymentMethodId) }
    }

    fun tryAgain() {
        if (_state.value !is MainViewModelState.Error) return
        val deepLink = requireNotNull(deepLink)
        flowJob?.cancel()
        flowJob = viewModelScope.launch { loadData(deepLink) }
    }

    fun onCheckoutClosed() {
        flowJob?.cancel()
        val deepLink = deepLink
        val pendingPaymentToken = (_state.value as? MainViewModelState.SignedIn)?.paymentToken
        val result = when (val state = _state.value) {
            is MainViewModelState.PaymentSucceeded -> PaymentResult.Succeeded
            is MainViewModelState.PaymentFailed -> PaymentResult.Failed(state.reason)
            is MainViewModelState.Error -> {
                cancelOngoingOrder(deepLink, pendingPaymentToken)
                PaymentResult.Failed(state.reason)
            }

            else -> {
                cancelOngoingOrder(deepLink, pendingPaymentToken)
                PaymentResult.DroppedOff
            }
        }
        sendCheckoutClosedEvent(result)
    }

    private fun sendCheckoutClosedEvent(result: PaymentResult) {
        val redirectUri = deepLink?.let { RedirectUrlFactory.create(it, result) }
        _events.trySend(MainViewModelEvent.CheckoutClosed(result, redirectUri))
    }

    private fun cancelOngoingOrder(deepLink: DeepLinkData?, pendingPaymentToken: String?) {
        if (deepLink == null) return
        applicationScope.launch {
            coroutineScope {
                val operations = buildList {
                    (deepLink.paymentTokenToConfirm ?: pendingPaymentToken)?.let { paymentToken ->
                        add(async { runCatching { checkoutRepository.failPayment(paymentToken) } })
                    }
                    add(async {
                        runCatching {
                            checkoutRepository.cancelOrder(
                                orderToken = deepLink.orderToken,
                                merchantPublicKey = deepLink.merchantPublicKey,
                            )
                        }
                    })
                }
                operations.awaitAll()
            }
        }
    }

    private suspend fun loadData(deepLink: DeepLinkData) {
        if (deepLink.paymentTokenToConfirm != null) {
            _state.value = MainViewModelState.SignedIn(userPaymentMethodId = null, saveFor = deepLink.saveFor)
            return
        }
        _state.value = MainViewModelState.Loading
        try {
            signInRepository.signUp(
                phone = Configuration.Sandbox.PHONE,
                merchantPublicKey = deepLink.merchantPublicKey,
            )
            signInRepository.confirmSignIn(
                phone = Configuration.Sandbox.PHONE,
                otp = Configuration.Sandbox.OTP,
            )
            val userPaymentMethodId = checkoutRepository
                .getAccountPaymentMethod(deepLink.merchantPublicKey)
                ?.id
            if (userPaymentMethodId == null) {
                Log.w(LOG_TAG, NO_REVOLUT_ACCOUNT_PAYMENT_METHOD)
                _state.value = MainViewModelState.Error(NO_REVOLUT_ACCOUNT_PAYMENT_METHOD)
            } else {
                _state.value = MainViewModelState.SignedIn(userPaymentMethodId, deepLink.saveFor)
            }
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (throwable: Throwable) {
            Log.e(LOG_TAG, errorMessage(throwable), throwable)
            _state.value = MainViewModelState.Error(errorMessage(throwable))
        }
    }

    private suspend fun processPayment(deepLink: DeepLinkData, userPaymentMethodId: String?) {
        var pendingPaymentToken: String? = null
        try {
            val paymentTokenToConfirm = deepLink.paymentTokenToConfirm
            when {
                paymentTokenToConfirm != null -> checkoutRepository.acceptPayment(paymentTokenToConfirm)
                userPaymentMethodId != null -> {
                    val payment = checkoutRepository.initiatePayment(
                        orderToken = deepLink.orderToken,
                        userPaymentMethodId = userPaymentMethodId,
                        saveFor = deepLink.saveFor,
                    )
                    when (payment.state) {
                        Payment.State.SUCCESS -> Unit
                        Payment.State.FAILURE -> throw PaymentFailedException(payment.reason)
                        Payment.State.CHALLENGE -> {
                            pendingPaymentToken = payment.token
                            _state.value = (_state.value as MainViewModelState.SignedIn)
                                .copy(paymentToken = payment.token)
                            checkoutRepository.acceptPayment(payment.token)
                        }
                    }
                }
                else -> throw IllegalStateException("Neither payment token nor payment method available")
            }
            currentCoroutineContext().ensureActive()
            _state.value = MainViewModelState.PaymentSucceeded(
                redirectAvailable = deepLink.returnUrl != null || deepLink.mobileReturnUrl != null,
            )
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (throwable: Throwable) {
            pendingPaymentToken?.let(::failPaymentAsync)
            val message = errorMessage(throwable)
            Log.e(LOG_TAG, message, throwable)
            _state.value = MainViewModelState.PaymentFailed(message)
        }
    }

    private fun failPaymentAsync(paymentToken: String) {
        applicationScope.launch {
            runCatching { checkoutRepository.failPayment(paymentToken) }
        }
    }

    private class PaymentFailedException(reason: String?) : Exception(reason ?: "Payment failed")

    private fun errorMessage(throwable: Throwable): String =
        when (throwable) {
            is HttpException -> {
                val errorBody = throwable.response()?.errorBody()?.string().orEmpty()
                "HTTP ${throwable.code()} $errorBody"
            }
            else -> throwable.message ?: throwable::class.java.simpleName
        }

    private companion object {

        const val LOG_TAG = "MainViewModel"
        const val NO_REVOLUT_ACCOUNT_PAYMENT_METHOD =
            "The user doesn't have a Revolut account payment method"
    }
}