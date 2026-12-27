// The Ask AI screen: ideas for questions, the conversation, and the bar to write.
package com.devcollab.app.ui.assistant

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.devcollab.app.R
import com.devcollab.app.databinding.FragmentAssistantBinding
import com.devcollab.app.databinding.ItemStarterBinding
import com.devcollab.app.models.Project
import com.devcollab.app.models.UiState
import com.devcollab.app.utils.openWebLink
import com.google.android.material.chip.Chip
import io.noties.markwon.AbstractMarkwonPlugin
import io.noties.markwon.Markwon
import io.noties.markwon.MarkwonConfiguration

class AssistantFragment : Fragment() {

    private var _binding: FragmentAssistantBinding? = null
    private val binding get() = _binding!!
    private val viewModel: AssistantViewModel by viewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentAssistantBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        viewModel.page = requireArguments().getString("page") ?: ""
        val adapter = AssistantAdapter(createMarkwon())
        binding.lineList.adapter = adapter
        binding.sendButton.setOnClickListener { onSendClicked() }
        binding.retryButton.setOnClickListener { viewModel.send() }
        showStarters()

        viewModel.lines.observe(viewLifecycleOwner) { lines ->
            binding.startScroll.isVisible = lines.isEmpty()
            // The second part runs when the list is ready, and scrolls to the newest line
            adapter.submitList(lines) {
                if (lines.isNotEmpty()) _binding?.lineList?.scrollToPosition(lines.size - 1)
            }
        }
        viewModel.projects.observe(viewLifecycleOwner) { projects -> showProjects(projects) }
        viewModel.askState.observe(viewLifecycleOwner) { state -> showAskState(state) }
    }

    // Links in the answers are paths of the website, so our own code opens them
    private fun createMarkwon(): Markwon {
        val linkPlugin = object : AbstractMarkwonPlugin() {
            override fun configureConfiguration(builder: MarkwonConfiguration.Builder) {
                builder.linkResolver { _, link -> openWebLink(this@AssistantFragment, link) }
            }
        }
        return Markwon.builder(requireContext()).usePlugin(linkPlugin).build()
    }

    // Buttons with questions, for people who don't know what to ask
    private fun showStarters() {
        for (question in resources.getStringArray(R.array.assistant_starters)) {
            // true: the button is added to startBox at once
            val button = ItemStarterBinding.inflate(layoutInflater, binding.startBox, true).root
            button.text = question
            button.setOnClickListener { viewModel.ask(question) }
        }
    }

    private fun onSendClicked() {
        val question = binding.questionInput.text.toString().trim()
        if (question.isNotEmpty() && viewModel.ask(question)) {
            binding.questionInput.text.clear()
        }
    }

    private fun showProjects(projects: List<Project>) {
        binding.projectsScroll.isVisible = projects.isNotEmpty()
        binding.projectsGroup.removeAllViews()
        for (project in projects) {
            val chip = Chip(requireContext())
            chip.text = project.title
            chip.setOnClickListener { openWebLink(this, "/projects/${project.id}") }
            binding.projectsGroup.addView(chip)
        }
    }

    private fun showAskState(state: UiState<Unit>?) {
        binding.thinkingBox.isVisible = state is UiState.Loading
        binding.sendButton.isEnabled = state !is UiState.Loading
        binding.errorBox.isVisible = state is UiState.Error
        if (state is UiState.Error) binding.errorText.text = state.message
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding.lineList.adapter = null
        _binding = null
    }
}
