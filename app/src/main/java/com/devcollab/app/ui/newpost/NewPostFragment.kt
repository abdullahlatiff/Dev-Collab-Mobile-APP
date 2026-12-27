// The New post screen: text, up to 4 photos, and drafts of the text.
package com.devcollab.app.ui.newpost

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.setFragmentResult
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.devcollab.app.R
import com.devcollab.app.databinding.FragmentNewPostBinding
import com.devcollab.app.models.Draft
import com.devcollab.app.models.Post
import com.devcollab.app.models.UiState
import com.devcollab.app.ui.main.MainViewModel
import com.devcollab.app.utils.argument
import com.devcollab.app.utils.showMessage
import com.devcollab.app.utils.showTextOrHide

class NewPostFragment : Fragment() {

    private var _binding: FragmentNewPostBinding? = null
    private val binding get() = _binding!!
    private val viewModel: NewPostViewModel by viewModels()
    private val draftsViewModel: DraftsViewModel by viewModels()
    private val mainViewModel: MainViewModel by activityViewModels()
    private val draftAdapter = DraftAdapter(
        onDraftClick = { draft -> openDraft(draft) },
        onDeleteClick = { draft -> draftsViewModel.delete(draft) }
    )
    private val adapter = PhotoAdapter { photo -> viewModel.removePhoto(photo) }

    // Android's own photo picker. It needs no permission, because the app only
    // gets the photos the person chooses.
    private val photoPicker = registerForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia(NewPostViewModel.MAX_PHOTOS)
    ) { photos -> viewModel.addPhotos(photos) }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentNewPostBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.photoList.adapter = adapter
        binding.addPhotoButton.setOnClickListener { openPhotoPicker() }
        binding.sendButton.setOnClickListener {
            viewModel.send(binding.textInput.text.toString().trim())
        }

        viewModel.photos.observe(viewLifecycleOwner) { photos ->
            adapter.submitList(photos)
            binding.photoList.isVisible = photos.isNotEmpty()
        }
        viewModel.state.observe(viewLifecycleOwner) { state -> showState(state) }
        setUpDrafts()
    }

    private fun setUpDrafts() {
        binding.draftList.adapter = draftAdapter
        binding.saveDraftButton.setOnClickListener { saveDraft() }
        mainViewModel.user.observe(viewLifecycleOwner) { user ->
            binding.saveDraftButton.isEnabled = user != null
            if (user != null) draftsViewModel.load(user.id)
        }
        draftsViewModel.drafts.observe(viewLifecycleOwner) { drafts ->
            draftAdapter.submitList(drafts)
            binding.draftsHeading.isVisible = drafts.isNotEmpty()
        }
    }

    // Only the text is saved. Photos stay in the gallery and are chosen again
    private fun saveDraft() {
        val text = binding.textInput.text.toString().trim()
        if (text.isEmpty()) {
            showMessage(requireContext(), getString(R.string.draft_empty))
            return
        }
        draftsViewModel.save(text)
        binding.textInput.text?.clear()
        showMessage(requireContext(), getString(R.string.draft_saved))
    }

    private fun openDraft(draft: Draft) {
        if (draftsViewModel.isOpen(draft)) return
        draftsViewModel.open(draft, binding.textInput.text.toString().trim())
        binding.textInput.setText(draft.text)
    }

    private fun openPhotoPicker() {
        val onlyImages = ActivityResultContracts.PickVisualMedia.ImageOnly
        photoPicker.launch(PickVisualMediaRequest(onlyImages))
    }

    private fun showState(state: UiState<Post>) {
        val isLoading = state is UiState.Loading
        binding.progressBar.isVisible = isLoading
        binding.sendButton.isEnabled = !isLoading
        binding.addPhotoButton.isEnabled = !isLoading
        binding.saveDraftButton.isEnabled = !isLoading
        showTextOrHide(binding.errorText, if (state is UiState.Error) state.message else "")

        if (state is UiState.Success) {
            draftsViewModel.onPosted()
            // Tell the feed about the new post and go back to it
            setFragmentResult("post-added", argument("postId", state.data.id))
            findNavController().popBackStack()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding.photoList.adapter = null
        binding.draftList.adapter = null
        _binding = null
    }
}
