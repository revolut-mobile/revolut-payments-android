package com.revolut.revolutpay.sandbox.ui

import android.content.DialogInterface
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.view.isVisible
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.FragmentManager
import androidx.lifecycle.lifecycleScope
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.revolut.revolutpay.sandbox.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

internal class PaymentResultBottomSheet : BottomSheetDialogFragment() {

    private var resultDelivered = false

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View = inflater.inflate(R.layout.payment_result_bottom_sheet, container, false)

    override fun onCancel(dialog: DialogInterface) {
        super.onCancel(dialog)
        notifyAndDismiss()
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val arguments = requireArguments()
        val isSuccess = arguments.getBoolean(ARG_SUCCESS)
        val reason = arguments.getString(ARG_REASON)
        val descriptionView = view.findViewById<TextView>(R.id.descriptionTextView)
        view.findViewById<ImageView>(R.id.iconImageView)
            .setImageResource(if (isSuccess) R.drawable.ic_payment_success else R.drawable.ic_payment_failure)
        view.findViewById<TextView>(R.id.titleTextView).text =
            getString(if (isSuccess) R.string.payment_successful else R.string.payment_failed)
        descriptionView.text = when {
            isSuccess -> getString(R.string.payment_successful_description)
            reason != null -> reason
            else -> getString(R.string.payment_failed_description)
        }
        descriptionView.isVisible = descriptionView.text.isNotBlank()
        view.setOnClickListener { notifyAndDismiss() }
        viewLifecycleOwner.lifecycleScope.launch {
            delay(AUTO_DISMISS_DELAY)
            notifyAndDismiss()
        }
    }

    private fun notifyAndDismiss() {
        if (resultDelivered) return
        resultDelivered = true
        parentFragmentManager.setFragmentResult(RESULT_KEY, Bundle())
        dismissAllowingStateLoss()
    }

    companion object {

        const val RESULT_KEY = "PAYMENT_RESULT"
        private const val ARG_SUCCESS = "ARG_SUCCESS"
        private const val ARG_REASON = "ARG_REASON"
        private const val TAG = "PAYMENT_RESULT_SHEET"
        private const val AUTO_DISMISS_DELAY = 4000L

        fun show(
            fragmentManager: FragmentManager,
            isSuccess: Boolean,
            reason: String?,
        ) {
            if (fragmentManager.findFragmentByTag(TAG) != null) return
            val sheet = PaymentResultBottomSheet().apply {
                arguments = Bundle().apply {
                    putBoolean(ARG_SUCCESS, isSuccess)
                    putString(ARG_REASON, reason)
                }
            }
            fragmentManager
                .beginTransaction()
                .add(sheet, TAG)
                .commitAllowingStateLoss()
        }

        fun dismissIfShowing(fragmentManager: FragmentManager) {
            (fragmentManager.findFragmentByTag(TAG) as? DialogFragment)?.dismissAllowingStateLoss()
        }
    }
}
