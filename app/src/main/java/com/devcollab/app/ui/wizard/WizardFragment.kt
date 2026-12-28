// The project wizard: shows one of five steps, with Back and Next below.
// Used for a new project, to continue a draft and to edit a published project.
package com.devcollab.app.ui.wizard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import com.devcollab.app.R
import com.devcollab.app.databinding.FragmentWizardBinding
import com.devcollab.app.models.UiState
import com.devcollab.app.utils.argument
import com.devcollab.app.utils.showState

class WizardFragment : Fragment() {

    private var _binding: FragmentWizardBinding? = null
    private val binding get() = _binding!!
    private val viewModel: WizardViewModel by viewModels()

    private val stepNames = listOf(
        R.string.step_basics, R.string.step_details, R.string.step_media,
        R.string.step_sale, R.string.step_review
    )

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentWizardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        // No id means a new project
        val projectId = arguments?.getString("projectId")
        binding.stateView.retryButton.setOnClickListener { viewModel.load(projectId) }
        binding.nextButton.setOnClickListener { onNextClicked() }
        binding.backButton.setOnClickListener { viewModel.previousStep() }

        viewModel.state.observe(viewLifecycleOwner) { state ->
            showState(binding.stateView, binding.content, state)
        }
        viewModel.step.observe(viewLifecycleOwner) { step -> showStep(step) }
        viewModel.saveState.observe(viewLifecycleOwner) { showSaveState() }
        viewModel.isUploading.observe(viewLifecycleOwner) { showSaveState() }
        viewModel.finishedId.observe(viewLifecycleOwner) { id -> openProjectPage(id) }
        viewModel.loadOnce(projectId)
    }

    private fun showStep(step: Int) {
        binding.stepText.text = getString(R.string.step_title, step, getString(stepNames[step - 1]))
        binding.stepProgress.progress = step
        binding.backButton.visibility = if (step == 1) View.INVISIBLE else View.VISIBLE
        binding.nextButton.setText(
            when {
                step < 5 -> R.string.next
                viewModel.isDraft() -> R.string.publish
                else -> R.string.save_changes
            }
        )

        // After rotating, the right step is already there
        val tag = "step$step"
        if (childFragmentManager.findFragmentByTag(tag) == null) {
            childFragmentManager.beginTransaction()
                .replace(R.id.stepContainer, createStep(step), tag)
                .commit()
        }
    }

    private fun createStep(step: Int): WizardStepFragment {
        return when (step) {
            1 -> BasicsStepFragment()
            2 -> DetailsStepFragment()
            3 -> MediaStepFragment()
            4 -> SaleStepFragment()
            else -> ReviewStepFragment()
        }
    }

    private fun onNextClicked() {
        val step = childFragmentManager.findFragmentById(R.id.stepContainer) as WizardStepFragment
        step.readInputs()
        if (!step.checkInputs()) return
        if (step is ReviewStepFragment) viewModel.finish() else viewModel.nextStep()
    }

    // The small text under the step name, for example "Saved"
    private fun showSaveState() {
        val state = viewModel.saveState.value
        val isBusy = state is UiState.Loading || viewModel.isUploading.value == true
        binding.nextButton.isEnabled = !isBusy
        binding.backButton.isEnabled = !isBusy

        binding.saveText.text = when (state) {
            is UiState.Loading -> getString(R.string.saving)
            is UiState.Success -> getString(R.string.saved)
            is UiState.Error -> state.message
            null -> ""
        }
        val colorId = if (state is UiState.Error) R.color.danger else R.color.text_muted
        binding.saveText.setTextColor(ContextCompat.getColor(requireContext(), colorId))
    }

    private fun openProjectPage(projectId: String) {
        val navController = findNavController()
        val wasEditing = arguments?.getString("projectId") != null
        val previousScreen = navController.previousBackStackEntry?.destination?.id
        if (wasEditing && previousScreen == R.id.projectDetailFragment) {
            // We came from the page of this project: go back to it
            navController.popBackStack()
        } else {
            // Open the page and remove the wizard, so Back doesn't return to it
            val options = NavOptions.Builder().setPopUpTo(R.id.wizardFragment, true).build()
            navController.navigate(R.id.projectDetailFragment, argument("projectId", projectId), options)
        }
    }

    // The open step is paused first and has already copied its fields into the form
    override fun onPause() {
        super.onPause()
        viewModel.saveOnLeave()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
