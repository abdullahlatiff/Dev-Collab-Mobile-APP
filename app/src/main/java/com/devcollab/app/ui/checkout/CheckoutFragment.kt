// Checkout: a form for a test card, and after paying the reference of the order.
// The payment is simulated, so nobody should ever type a real card here.
package com.devcollab.app.ui.checkout

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.devcollab.app.R
import com.devcollab.app.databinding.FragmentCheckoutBinding
import com.devcollab.app.models.CardDetails
import com.devcollab.app.models.Order
import com.devcollab.app.models.Project
import com.devcollab.app.models.UiState
import com.devcollab.app.utils.argument
import com.devcollab.app.utils.expiryDate
import com.devcollab.app.utils.money
import com.devcollab.app.utils.saleLabel
import com.devcollab.app.utils.showCover
import com.devcollab.app.utils.showState
import com.devcollab.app.utils.showTextOrHide

class CheckoutFragment : Fragment() {

    private var _binding: FragmentCheckoutBinding? = null
    private val binding get() = _binding!!
    private val viewModel: CheckoutViewModel by viewModels()
    private var projectId = ""

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentCheckoutBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        projectId = requireArguments().getString("projectId") ?: ""
        binding.stateView.retryButton.setOnClickListener { viewModel.load(projectId) }
        binding.agreeBox.setOnCheckedChangeListener { _, _ -> updatePayButton() }
        binding.payButton.setOnClickListener { onPayClicked() }
        binding.ordersButton.setOnClickListener { openInstead(R.id.ordersFragment, "tab", "purchases") }

        viewModel.state.observe(viewLifecycleOwner) { state ->
            showState(binding.stateView, binding.content, state)
            if (state is UiState.Success) showProject(state.data)
        }
        viewModel.payState.observe(viewLifecycleOwner) { state -> showPayState(state) }
        viewModel.loadOnce(projectId)
    }

    private fun showProject(project: Project) {
        val sale = project.sale
        val isTransfer = sale.mode == "transfer"
        showCover(binding.coverImage, project.title, project.cover)
        binding.titleText.text = project.title
        binding.priceText.text = getString(R.string.price_tag, money(sale.price), saleLabel(sale.mode))
        binding.agreeBox.setText(if (isTransfer) R.string.agree_transfer else R.string.agree_copy)
        binding.payButton.text = getString(R.string.pay_amount, money(sale.price))
    }

    // Paying is possible after ticking the box, and only once at a time
    private fun updatePayButton() {
        val isPaying = viewModel.payState.value is UiState.Loading
        binding.payButton.isEnabled = binding.agreeBox.isChecked && !isPaying
    }

    private fun onPayClicked() {
        val card = CardDetails(
            name = binding.nameInput.text.toString().trim(),
            number = binding.numberInput.text.toString().trim(),
            expiry = expiryDate(binding.expiryInput.text.toString().trim()),
            cvc = binding.cvcInput.text.toString().trim()
        )
        viewModel.pay(projectId, card)
    }

    private fun showPayState(state: UiState<Order>?) {
        updatePayButton()
        binding.payProgress.isVisible = state is UiState.Loading
        binding.formBox.isVisible = state !is UiState.Success
        binding.successBox.isVisible = state is UiState.Success

        if (state is UiState.Success) {
            showCardErrors("", emptyMap())
            showSuccess(state.data)
        } else if (state is UiState.Error) {
            showCardErrors(state.message, state.fieldErrors)
        } else {
            showCardErrors("", emptyMap())
        }
    }

    // Field errors go under their field, any other message above the button
    private fun showCardErrors(message: String, fieldErrors: Map<String, String>) {
        binding.nameLayout.error = fieldErrors["card.name"]
        binding.numberLayout.error = fieldErrors["card.number"]
        binding.expiryLayout.error = fieldErrors["card.expiry"]
        binding.cvcLayout.error = fieldErrors["card.cvc"]
        showTextOrHide(binding.errorText, if (fieldErrors.isEmpty()) message else "")
    }

    private fun showSuccess(order: Order) {
        val isTransfer = order.mode == "transfer"
        val text = if (isTransfer) R.string.bought_transfer else R.string.bought_copy
        binding.successText.text = getString(text, order.projectTitle)
        binding.referenceText.text = getString(R.string.payment_reference, order.paymentRef, money(order.amount))
        binding.nextButton.setText(if (isTransfer) R.string.open_workspace else R.string.go_to_files)
        binding.nextButton.setOnClickListener {
            if (isTransfer) {
                openInstead(R.id.workspaceFragment, "projectId", projectId)
            } else {
                // Back to the project page, where the files are unlocked now
                findNavController().popBackStack()
            }
        }
    }

    // Closes the checkout first, so Back doesn't return to a finished payment
    private fun openInstead(screenId: Int, argumentName: String, value: String) {
        val navController = findNavController()
        navController.popBackStack()
        navController.navigate(screenId, argument(argumentName, value))
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
