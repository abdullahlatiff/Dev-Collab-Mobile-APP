// Step 2: description, tech stack, tags, roles and links.
package com.devcollab.app.ui.wizard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.devcollab.app.R
import com.devcollab.app.databinding.StepDetailsBinding
import com.devcollab.app.models.ProjectForm
import com.google.android.material.textfield.TextInputLayout

class DetailsStepFragment : WizardStepFragment() {

    private var _binding: StepDetailsBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = StepDetailsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val form = wizard.form
        binding.descriptionInput.setText(form.description)
        binding.techInput.setText(form.techStack.joinToString(", "))
        binding.tagsInput.setText(form.tags.joinToString(", "))
        binding.rolesInput.setText(form.rolesNeeded.joinToString(", "))
        binding.repoInput.setText(form.repoUrl)
        binding.demoInput.setText(form.demoUrl)
    }

    override fun readInputs() {
        wizard.form = wizard.form.copy(
            description = binding.descriptionInput.text.toString(),
            techStack = ProjectForm.splitList(binding.techInput.text.toString()),
            tags = ProjectForm.splitList(binding.tagsInput.text.toString().lowercase()),
            rolesNeeded = ProjectForm.splitList(binding.rolesInput.text.toString()),
            repoUrl = binding.repoInput.text.toString().trim(),
            demoUrl = binding.demoInput.text.toString().trim()
        )
    }

    override fun checkInputs(): Boolean {
        val form = wizard.form
        // Check every field first, so all errors show at the same time
        val techOk = checkList(binding.techLayout, form.techStack, ProjectForm.MAX_TECH, ProjectForm.MAX_TAG_LENGTH)
        val tagsOk = checkList(binding.tagsLayout, form.tags, ProjectForm.MAX_TAGS, ProjectForm.MAX_TAG_LENGTH)
        val rolesOk = checkList(binding.rolesLayout, form.rolesNeeded, ProjectForm.MAX_ROLES, ProjectForm.MAX_ROLE_LENGTH)
        val repoOk = checkLink(binding.repoLayout, form.repoUrl)
        val demoOk = checkLink(binding.demoLayout, form.demoUrl)
        return techOk && tagsOk && rolesOk && repoOk && demoOk
    }

    private fun checkList(layout: TextInputLayout, items: List<String>, maxItems: Int, maxLength: Int): Boolean {
        val isOk = ProjectForm.isListOk(items, maxItems, maxLength)
        layout.error = if (isOk) null else getString(R.string.error_list, maxItems, maxLength)
        return isOk
    }

    private fun checkLink(layout: TextInputLayout, link: String): Boolean {
        val isOk = ProjectForm.isLinkOk(link)
        layout.error = if (isOk) null else getString(R.string.error_link)
        return isOk
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
