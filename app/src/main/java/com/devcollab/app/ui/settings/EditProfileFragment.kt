// The form to edit my own profile. Pictures are saved at once, everything else with Save.
package com.devcollab.app.ui.settings

import android.net.Uri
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
import com.devcollab.app.databinding.FragmentEditProfileBinding
import com.devcollab.app.models.Experience
import com.devcollab.app.models.Links
import com.devcollab.app.models.ProfileForm
import com.devcollab.app.models.ProjectForm
import com.devcollab.app.models.UiState
import com.devcollab.app.models.User
import com.devcollab.app.ui.main.MainViewModel
import com.devcollab.app.utils.showAvatar
import com.devcollab.app.utils.showCover
import com.devcollab.app.utils.showMessage
import com.devcollab.app.utils.showTextOrHide
import com.google.android.material.chip.Chip

class EditProfileFragment : Fragment() {

    private var _binding: FragmentEditProfileBinding? = null
    private val binding get() = _binding!!
    private val viewModel: EditProfileViewModel by viewModels()
    // The Activity's ViewModel knows who is logged in
    private val mainViewModel: MainViewModel by activityViewModels()

    // Android's photo picker. A chosen photo is uploaded at once
    private val avatarPicker = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { photo ->
        upload("avatar", photo)
    }
    private val coverPicker = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { photo ->
        upload("cover", photo)
    }
    private val onlyImages = PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentEditProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.avatarButton.setOnClickListener { avatarPicker.launch(onlyImages) }
        binding.coverButton.setOnClickListener { coverPicker.launch(onlyImages) }
        binding.removeAvatarButton.setOnClickListener { viewModel.removePicture("avatar") }
        binding.removeCoverButton.setOnClickListener { viewModel.removePicture("cover") }
        binding.addExperienceButton.setOnClickListener { openExperience(EditProfileViewModel.NEW) }
        binding.saveButton.setOnClickListener { onSaveClicked() }

        mainViewModel.user.observe(viewLifecycleOwner) { user ->
            if (user != null) showUser(user)
        }
        viewModel.experience.observe(viewLifecycleOwner) { items -> showExperience(items) }
        viewModel.photoState.observe(viewLifecycleOwner) { state -> showPhotoState(state) }
        viewModel.saveState.observe(viewLifecycleOwner) { state -> showSaveState(state) }
    }

    // Runs again after a new picture, but fills the fields only the first time
    private fun showUser(user: User) {
        showAvatar(binding.avatar, user.name, user.username, user.avatar)
        showCover(binding.coverImage, user.username, user.cover)
        binding.removeAvatarButton.isVisible = user.avatar != null
        binding.removeCoverButton.isVisible = user.cover != null
        if (viewModel.isFilled) return

        viewModel.start(user)
        binding.nameInput.setText(user.name)
        binding.headlineInput.setText(user.headline)
        binding.bioInput.setText(user.bio)
        binding.locationInput.setText(user.location)
        binding.skillsInput.setText(user.skills.joinToString(", "))
        binding.githubInput.setText(user.links.github)
        binding.linkedinInput.setText(user.links.linkedin)
        binding.websiteInput.setText(user.links.website)
        binding.twitterInput.setText(user.links.twitter)
        binding.openSwitch.isChecked = user.availability == "open"
        when (user.kind) {
            "designer" -> binding.kindGroup.check(R.id.designerButton)
            "creator" -> binding.kindGroup.check(R.id.creatorButton)
            else -> binding.kindGroup.check(R.id.developerButton)
        }
    }

    // One chip for each job. Tapping it opens the panel
    private fun showExperience(items: List<Experience>) {
        binding.experienceGroup.removeAllViews()
        for (position in items.indices) {
            val chip = Chip(requireContext())
            chip.text = items[position].title
            chip.setOnClickListener { openExperience(position) }
            binding.experienceGroup.addView(chip)
        }
        binding.addExperienceButton.isVisible = items.size < EditProfileViewModel.MAX_EXPERIENCE
    }

    private fun openExperience(position: Int) {
        viewModel.editedPosition = position
        ExperienceBottomSheet().show(childFragmentManager, "experience")
    }

    private fun onSaveClicked() {
        val form = readForm()
        val isNameOk = form.name.length >= 2
        val areSkillsOk = ProjectForm.isListOk(form.skills, MAX_SKILLS, ProjectForm.MAX_TAG_LENGTH)

        binding.nameLayout.error = if (isNameOk) null else getString(R.string.error_name)
        binding.skillsLayout.error =
            if (areSkillsOk) null else getString(R.string.error_list, MAX_SKILLS, ProjectForm.MAX_TAG_LENGTH)
        if (isNameOk && areSkillsOk) viewModel.save(form)
    }

    private fun readForm(): ProfileForm {
        val kind = when (binding.kindGroup.checkedButtonId) {
            R.id.designerButton -> "designer"
            R.id.creatorButton -> "creator"
            else -> "developer"
        }
        return ProfileForm(
            name = binding.nameInput.text.toString().trim(),
            kind = kind,
            headline = binding.headlineInput.text.toString().trim(),
            bio = binding.bioInput.text.toString().trim(),
            location = binding.locationInput.text.toString().trim(),
            availability = if (binding.openSwitch.isChecked) "open" else "busy",
            skills = ProjectForm.splitList(binding.skillsInput.text.toString()),
            links = Links(
                github = binding.githubInput.text.toString().trim(),
                linkedin = binding.linkedinInput.text.toString().trim(),
                website = binding.websiteInput.text.toString().trim(),
                twitter = binding.twitterInput.text.toString().trim()
            ),
            experience = viewModel.experience.value.orEmpty()
        )
    }

    private fun upload(kind: String, photo: Uri?) {
        // null means the person closed the picker
        if (photo != null) viewModel.uploadPicture(kind, photo)
    }

    private fun showPhotoState(state: UiState<User>?) {
        binding.photoProgress.isVisible = state is UiState.Loading
        binding.avatarButton.isEnabled = state !is UiState.Loading
        binding.coverButton.isEnabled = state !is UiState.Loading
        if (state is UiState.Success) {
            onUserChanged(state.data)
            viewModel.onPhotoResultShown()
        } else if (state is UiState.Error) {
            showMessage(requireContext(), state.message)
            viewModel.onPhotoResultShown()
        }
    }

    // Updates the rest of the app, and the profile page if it is open behind this screen
    private fun onUserChanged(user: User) {
        mainViewModel.setUser(user)
        setFragmentResult("profile-changed", Bundle())
    }

    private fun showSaveState(state: UiState<User>?) {
        binding.saveButton.isEnabled = state !is UiState.Loading
        val errors = if (state is UiState.Error) state.fieldErrors else emptyMap()
        binding.githubLayout.error = errors["links.github"]
        binding.linkedinLayout.error = errors["links.linkedin"]
        binding.websiteLayout.error = errors["links.website"]
        binding.twitterLayout.error = errors["links.twitter"]
        showTextOrHide(binding.errorText, if (state is UiState.Error) state.message else "")

        if (state is UiState.Success) {
            onUserChanged(state.data)
            showMessage(requireContext(), getString(R.string.profile_saved))
            findNavController().popBackStack()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val MAX_SKILLS = 25
    }
}
