// The panel to add or edit one job. It is saved on the server together with the profile.
package com.devcollab.app.ui.settings

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.viewModels
import com.devcollab.app.R
import com.devcollab.app.databinding.SheetExperienceBinding
import com.devcollab.app.models.Experience
import com.devcollab.app.utils.isMonth
import com.devcollab.app.utils.openFullHeight
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.android.material.textfield.TextInputLayout

class ExperienceBottomSheet : BottomSheetDialogFragment() {

    private var _binding: SheetExperienceBinding? = null
    private val binding get() = _binding!!
    // The same ViewModel as the form behind this panel
    private val viewModel: EditProfileViewModel by viewModels({ requireParentFragment() })

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = SheetExperienceBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        openFullHeight(this)
        val item = viewModel.editedExperience()
        // After rotating, Android puts back what was typed
        if (item != null && savedInstanceState == null) fillInputs(item)

        binding.removeButton.isVisible = item != null
        binding.removeButton.setOnClickListener {
            viewModel.removeExperience()
            dismiss()
        }
        binding.saveButton.setOnClickListener { onSaveClicked() }
    }

    private fun fillInputs(item: Experience) {
        binding.titleInput.setText(item.title)
        binding.companyInput.setText(item.company)
        binding.fromInput.setText(item.from)
        binding.toInput.setText(item.to)
        binding.currentSwitch.isChecked = item.current
        binding.descriptionInput.setText(item.description)
    }

    private fun onSaveClicked() {
        val title = binding.titleInput.text.toString().trim()
        val isCurrent = binding.currentSwitch.isChecked
        val from = binding.fromInput.text.toString().trim()
        // Someone who still works there has no end date
        val to = if (isCurrent) "" else binding.toInput.text.toString().trim()

        binding.titleLayout.error = if (title.isEmpty()) getString(R.string.error_job_title) else null
        val isFromOk = checkMonth(binding.fromLayout, from)
        val isToOk = checkMonth(binding.toLayout, to)
        if (title.isEmpty() || !isFromOk || !isToOk) return

        viewModel.saveExperience(
            Experience(
                title = title,
                company = binding.companyInput.text.toString().trim(),
                from = from,
                to = to,
                current = isCurrent,
                description = binding.descriptionInput.text.toString().trim()
            )
        )
        dismiss()
    }

    // A month may be empty, or look like 2024-06
    private fun checkMonth(layout: TextInputLayout, month: String): Boolean {
        val isOk = month.isEmpty() || isMonth(month)
        layout.error = if (isOk) null else getString(R.string.error_month)
        return isOk
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
