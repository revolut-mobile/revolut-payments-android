package com.revolut.revolutpay.sandbox.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.ViewFlipper
import androidx.activity.addCallback
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import com.google.android.material.button.MaterialButton
import androidx.lifecycle.lifecycleScope
import com.revolut.revolutpay.sandbox.R
import com.revolut.revolutpay.sandbox.deeplink.DeeplinkParser
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private val viewModel: MainViewModel by viewModels { MainViewModelFactory.Factory }

    private val deeplinkParser = DeeplinkParser()

    private lateinit var viewFlipper: ViewFlipper
    private lateinit var buttonContainer: View
    private lateinit var payButton: View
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

        findViewById<View>(R.id.closeButton).setOnClickListener { closeCheckout() }
        buttonContainer = findViewById(R.id.buttonContainer)
        payButton = findViewById(R.id.payButton)
        payProgressIndicator = findViewById(R.id.payProgressIndicator)
        footerTextView = findViewById(R.id.footerTextView)
        payButton.setOnClickListener {
            if (viewModel.state.value is MainViewModelState.Error) {
                viewModel.tryAgain()
            } else {
                viewModel.onPayButtonTap()
            }
        }
        viewFlipper = findViewById(R.id.viewFlipper)
        launchPromptTextView = findViewById(R.id.launchPromptTextView)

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
        viewFlipper.displayedChild = when (state) {
            is MainViewModelState.Loading -> LOADING_STATE_INDEX
            is MainViewModelState.Error -> ERROR_STATE_INDEX
            else -> CONTENT_STATE_INDEX
        }
        launchPromptTextView.isVisible = state is MainViewModelState.Idle
        val signedIn = state as? MainViewModelState.SignedIn
        val error = state as? MainViewModelState.Error
        buttonContainer.isVisible = signedIn != null || error != null
        payButton.isEnabled = error != null || signedIn?.processing == false
        (payButton as MaterialButton).text = when {
            error != null -> getString(R.string.try_again)
            signedIn?.processing == true -> ""
            else -> getString(R.string.pay)
        }
        payProgressIndicator.isVisible = signedIn?.processing == true
        footerTextView.isVisible = signedIn != null && signedIn.saveFor != null
    }

    private companion object {

        const val LOADING_STATE_INDEX = 0
        const val CONTENT_STATE_INDEX = 1
        const val ERROR_STATE_INDEX = 2
    }
}