package com.revolut.revolutpay.sandbox.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.activity.addCallback
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.constraintlayout.widget.Group
import com.google.android.material.button.MaterialButton
import androidx.lifecycle.lifecycleScope
import com.revolut.revolutpay.sandbox.R
import com.revolut.revolutpay.sandbox.deeplink.DeeplinkParser
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private val viewModel: MainViewModel by viewModels { MainViewModelFactory.Factory }

    private val deeplinkParser = DeeplinkParser()

    private lateinit var closeButton: View
    private lateinit var contentGroup: Group
    private lateinit var progressBar: View
    private lateinit var errorTextView: View
    private lateinit var payButton: MaterialButton
    private lateinit var payProgressIndicator: View
    private lateinit var footerTextView: TextView
    private lateinit var launchPromptTextView: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        onBackPressedDispatcher.addCallback(this) { closeCheckout() }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById<View>(R.id.rootView)) { view, windowInsets ->
            val insets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
            view.setPadding(insets.left, insets.top, insets.right, insets.bottom)
            WindowInsetsCompat.CONSUMED
        }

        closeButton = findViewById(R.id.closeButton)
        contentGroup = findViewById(R.id.contentGroup)
        progressBar = findViewById(R.id.progressBar)
        errorTextView = findViewById(R.id.errorTextView)
        payButton = findViewById(R.id.payButton)
        payProgressIndicator = findViewById(R.id.payProgressIndicator)
        footerTextView = findViewById(R.id.footerTextView)
        launchPromptTextView = findViewById(R.id.launchPromptTextView)

        closeButton.setOnClickListener { closeCheckout() }
        payButton.setOnClickListener { viewModel.onActionButtonTap() }

        lifecycleScope.launch {
            viewModel.state.collect { state -> render(state) }
        }

        handleDeeplink(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleDeeplink(intent)
    }

    private fun handleDeeplink(intent: Intent) {
        intent.data?.let(deeplinkParser::parse)?.let(viewModel::onDeepLink)
    }

    private fun closeCheckout() {
        viewModel.onBackButtonTap()
        finishAndRemoveTask()
    }

    private fun render(state: MainViewModelState) {
        val loading = state is MainViewModelState.Loading
        val error = state is MainViewModelState.Error
        progressBar.isVisible = loading
        errorTextView.isVisible = error
        contentGroup.isVisible = !loading && !error
        launchPromptTextView.isVisible = state is MainViewModelState.Idle
        when (state) {
            is MainViewModelState.Idle,
            is MainViewModelState.Loading,
            is MainViewModelState.PaymentSucceeded,
            is MainViewModelState.PaymentFailed,
            -> hideButtonRow()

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
}
