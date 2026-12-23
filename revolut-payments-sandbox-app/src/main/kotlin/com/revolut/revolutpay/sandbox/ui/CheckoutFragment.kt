package com.revolut.revolutpay.sandbox.ui

import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.activity.addCallback
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.constraintlayout.widget.Group
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.material.button.MaterialButton
import com.revolut.revolutpay.sandbox.R
import com.revolut.revolutpay.sandbox.deeplink.DeeplinkParser
import kotlinx.coroutines.launch

internal class CheckoutFragment : Fragment(R.layout.fragment_checkout) {

    private val viewModel: MainViewModel by lazy {
        ViewModelProvider(this, MainViewModelFactory.Factory)[MainViewModel::class.java]
    }

    private val deeplinkParser = DeeplinkParser()

    private lateinit var closeButton: View
    private lateinit var contentGroup: Group
    private lateinit var progressBar: View
    private lateinit var errorTextView: View
    private lateinit var payButton: MaterialButton
    private lateinit var payProgressIndicator: View
    private lateinit var footerTextView: TextView
    private lateinit var launchPromptTextView: TextView

    private var lastHandledDeeplink: String? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        ViewCompat.setOnApplyWindowInsetsListener(view.findViewById<View>(R.id.rootView)) { rootView, windowInsets ->
            val insets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
            rootView.setPadding(insets.left, insets.top, insets.right, insets.bottom)
            WindowInsetsCompat.CONSUMED
        }

        closeButton = view.findViewById(R.id.closeButton)
        contentGroup = view.findViewById(R.id.contentGroup)
        progressBar = view.findViewById(R.id.progressBar)
        errorTextView = view.findViewById(R.id.errorTextView)
        payButton = view.findViewById(R.id.payButton)
        payProgressIndicator = view.findViewById(R.id.payProgressIndicator)
        footerTextView = view.findViewById(R.id.footerTextView)
        launchPromptTextView = view.findViewById(R.id.launchPromptTextView)

        closeButton.setOnClickListener { closeCheckout() }
        payButton.setOnClickListener { viewModel.onActionButtonTap() }

        parentFragmentManager.setFragmentResultListener(PaymentResultBottomSheet.RESULT_KEY, viewLifecycleOwner) { _, _ ->
            viewModel.onCheckoutClosed()
        }

        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner) { closeCheckout() }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.collect { state -> render(state) }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.events.collect { event ->
                    when (event) {
                        is MainViewModelEvent.CheckoutClosed -> closeCheckout(event.result, event.redirectUri)
                    }
                }
            }
        }

        when {
            savedInstanceState != null ->
                savedInstanceState.getString(KEY_LAST_DEEPLINK)?.let { deeplinkString ->
                    lastHandledDeeplink = deeplinkString
                    onDeeplink(Uri.parse(deeplinkString))
                }

            else -> requireActivity().intent?.data?.let(::onDeeplink)
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        lastHandledDeeplink?.let { outState.putString(KEY_LAST_DEEPLINK, it) }
    }

    fun onDeeplink(uri: Uri) {
        lastHandledDeeplink = uri.toString()
        deeplinkParser.parse(uri)?.let(viewModel::onDeepLink)
    }

    private fun closeCheckout() {
        viewModel.onCheckoutClosed()
    }

    private fun closeCheckout(result: PaymentResult, redirectUri: Uri?) {
        val activity = requireActivity()
        if (activity.isFinishing || activity.isDestroyed) return
        parentFragmentManager.setFragmentResult(
            CHECKOUT_RESULT_KEY,
            Bundle().apply {
                putParcelable(KEY_PAYMENT_RESULT, result)
                putParcelable(KEY_REDIRECT_URI, redirectUri)
            },
        )
        activity.finishAndRemoveTask()
    }

    private fun render(state: MainViewModelState) {
        val loading = state is MainViewModelState.Loading
        val error = state is MainViewModelState.Error
        progressBar.isVisible = loading
        errorTextView.isVisible = error
        contentGroup.isVisible = !loading && !error
        launchPromptTextView.isVisible = state is MainViewModelState.Idle
        renderPaymentResultSheet(state)
        renderButtonRow(state)
    }

    private fun renderPaymentResultSheet(state: MainViewModelState) {
        when (state) {
            is MainViewModelState.PaymentSucceeded ->
                PaymentResultBottomSheet.show(
                    activity?.supportFragmentManager ?: return,
                    isSuccess = true,
                    description = if (state.redirectAvailable) {
                        getString(R.string.payment_successful_description)
                    } else {
                        null
                    },
                )

            is MainViewModelState.PaymentFailed ->
                PaymentResultBottomSheet.show(
                    activity?.supportFragmentManager ?: return,
                    isSuccess = false,
                    description = state.reason ?: getString(R.string.payment_failed_description),
                )

            is MainViewModelState.Idle,
            is MainViewModelState.Loading,
            is MainViewModelState.Error,
            is MainViewModelState.SignedIn,
            -> PaymentResultBottomSheet.dismissIfShowing(activity?.supportFragmentManager ?: return)
        }
    }

    private fun renderButtonRow(state: MainViewModelState) {
        when (state) {
            is MainViewModelState.Idle,
            is MainViewModelState.Loading,
            -> hideButtonRow()

            is MainViewModelState.PaymentSucceeded,
            is MainViewModelState.PaymentFailed,
            -> Unit

            is MainViewModelState.Error -> showTryAgainButton()
            is MainViewModelState.SignedIn -> showPayButton(state)
        }
    }

    private fun hideButtonRow() {
        payButton.isVisible = false
        payProgressIndicator.isVisible = false
        footerTextView.isVisible = false
    }

    private fun showTryAgainButton() {
        payButton.isVisible = true
        payButton.isEnabled = true
        payButton.text = getString(R.string.try_again)
        payProgressIndicator.isVisible = false
        footerTextView.isVisible = false
    }

    private fun showPayButton(state: MainViewModelState.SignedIn) {
        payButton.isVisible = true
        payButton.isEnabled = !state.processing
        payButton.text = if (state.processing) "" else getString(R.string.pay)
        payProgressIndicator.isVisible = state.processing
        footerTextView.isVisible = state.saveFor != null
    }

    companion object {

        const val CHECKOUT_RESULT_KEY = "CHECKOUT_RESULT"
        const val KEY_PAYMENT_RESULT = "PAYMENT_RESULT_PAYLOAD"
        const val KEY_REDIRECT_URI = "REDIRECT_URI"
        private const val KEY_LAST_DEEPLINK = "LAST_DEEPLINK"
    }
}
