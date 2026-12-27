// Step 1: title, summary, category, status and progress.
package com.devcollab.app.ui.wizard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.devcollab.app.R
import com.devcollab.app.databinding.StepBasicsBinding
import com.devcollab.app.models.UiState
import com.devcollab.app.utils.chosenValues
import com.devcollab.app.utils.fillChoices

class BasicsStepFragment : WizardStepFragment() {

    private var _binding: StepBasicsBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = StepBasicsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val form = wizard.form
        binding.titleInput.setText(form.title)
        binding.summaryInput.setText(form.summary)

        // Runs at once, because the wizard shows its steps only after loading
        wizard.state.observe(viewLifecycleOwner) { state ->
            if (state is UiState.Success) {
                fillChoices(binding.categoryGroup, state.data.categories, listOf(wizard.form.category))
                fillChoices(binding.statusGroup, state.data.statuses, listOf(wizard.form.status))
            }
        }

        binding.progressSlider.addOnChangeListener { _, value, _ ->
            binding.progressText.text = getString(R.string.project_progress, value.toInt())
        }
        binding.progressText.text = getString(R.string.project_progress, form.progress)
        binding.progressSlider.value = form.progress.toFloat()
    }

    override fun readInputs() {
        val form = wizard.form
        wizard.form = form.copy(
            title = binding.titleInput.text.toString().trim(),
            summary = binding.summaryInput.text.toString().trim(),
            category = chosenValues(binding.categoryGroup).firstOrNull() ?: form.category,
            status = chosenValues(binding.statusGroup).firstOrNull() ?: form.status,
            progress = binding.progressSlider.value.toInt()
        )
    }

    override fun checkInputs(): Boolean {
        val hasTitle = wizard.form.title.isNotEmpty()
        binding.titleLayout.error = if (hasTitle) null else getString(R.string.error_title)
        return hasTitle
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
