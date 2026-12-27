// Step 5: how the project will look, and what is still missing.
package com.devcollab.app.ui.wizard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import com.devcollab.app.R
import com.devcollab.app.databinding.StepReviewBinding
import com.devcollab.app.models.Project
import com.devcollab.app.models.ProjectForm
import com.devcollab.app.utils.money
import com.devcollab.app.utils.saleLabel
import com.devcollab.app.utils.showCover
import io.noties.markwon.Markwon

class ReviewStepFragment : WizardStepFragment() {

    private var _binding: StepReviewBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = StepReviewBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val form = wizard.form
        val project = wizard.project.value ?: Project()

        showCover(binding.coverImage, form.title, project.cover)
        binding.titleText.text = form.title
        binding.summaryText.text = form.summary
        binding.checklistText.text = checklist(form, project)
        binding.saleText.text = saleLine(form)
        binding.descriptionHeading.isVisible = form.description.isNotEmpty()
        Markwon.create(requireContext()).setMarkdown(binding.descriptionText, form.description)
    }

    // The server refuses to publish without the first two
    private fun checklist(form: ProjectForm, project: Project): String {
        val lines = listOf(
            line(form.summary.length >= 10, R.string.check_summary),
            line(form.description.length >= 30, R.string.check_description),
            line(form.techStack.isNotEmpty(), R.string.check_tech),
            line(project.cover != null || project.images.isNotEmpty(), R.string.check_pictures)
        )
        return lines.joinToString("\n")
    }

    private fun line(isDone: Boolean, textId: Int): String {
        val mark = if (isDone) "✓" else "○"
        return mark + "  " + getString(textId)
    }

    private fun saleLine(form: ProjectForm): String {
        val collab = getString(if (form.openToCollab) R.string.open_to_collab_long else R.string.closed_to_collab)
        if (form.sale.mode == "none") return collab + "\n" + getString(R.string.not_for_sale)
        return collab + "\n" + getString(R.string.price_tag, money(form.sale.price), saleLabel(form.sale.mode))
    }

    // Nothing to copy: this step has no fields
    override fun readInputs() {}

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
