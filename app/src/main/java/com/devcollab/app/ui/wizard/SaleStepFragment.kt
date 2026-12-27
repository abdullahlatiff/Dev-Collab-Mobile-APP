// Step 4: open to collaborators or not, and for sale or not.
package com.devcollab.app.ui.wizard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import com.devcollab.app.R
import com.devcollab.app.databinding.StepSaleBinding
import com.devcollab.app.models.ProjectForm
import com.devcollab.app.models.Sale

class SaleStepFragment : WizardStepFragment() {

    private var _binding: StepSaleBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = StepSaleBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val form = wizard.form
        binding.openSwitch.isChecked = form.openToCollab
        binding.keepSellerSwitch.isChecked = form.sale.keepSeller
        if (form.sale.price > 0) {
            // 15.0 -> "15", 9.5 -> "9.5"
            binding.priceInput.setText(form.sale.price.toString().removeSuffix(".0"))
        }

        binding.saleGroup.setOnCheckedChangeListener { _, _ -> showPriceFields() }
        binding.saleGroup.check(
            when (form.sale.mode) {
                "copy" -> R.id.copyButton
                "transfer" -> R.id.transferButton
                else -> R.id.noSaleButton
            }
        )
        showPriceFields()
    }

    private fun saleMode(): String {
        return when (binding.saleGroup.checkedRadioButtonId) {
            R.id.copyButton -> "copy"
            R.id.transferButton -> "transfer"
            else -> "none"
        }
    }

    private fun showPriceFields() {
        binding.priceLayout.isVisible = saleMode() != "none"
        binding.keepSellerSwitch.isVisible = saleMode() == "transfer"
    }

    override fun readInputs() {
        val sale = Sale(
            mode = saleMode(),
            price = binding.priceInput.text.toString().toDoubleOrNull() ?: 0.0,
            keepSeller = binding.keepSellerSwitch.isChecked
        )
        wizard.form = wizard.form.copy(openToCollab = binding.openSwitch.isChecked, sale = sale)
    }

    // The server lets a new project through with price 0, so the app checks it
    override fun checkInputs(): Boolean {
        val isOk = ProjectForm.isSaleOk(wizard.form.sale)
        binding.priceLayout.error = if (isOk) null else getString(R.string.error_price)
        return isOk
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
