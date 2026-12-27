// Step 3: cover, screenshots and project files. Each one is uploaded as soon as it is chosen.
package com.devcollab.app.ui.wizard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.view.isVisible
import androidx.fragment.app.viewModels
import com.devcollab.app.databinding.StepMediaBinding
import com.devcollab.app.models.Project
import com.devcollab.app.utils.showCover
import com.devcollab.app.utils.showMessage

class MediaStepFragment : WizardStepFragment() {

    private var _binding: StepMediaBinding? = null
    private val binding get() = _binding!!
    private val media: MediaViewModel by viewModels()
    private val screenshotAdapter = ScreenshotAdapter { image -> media.removeScreenshot(image) }
    private val fileAdapter = FileAdapter { file -> media.removeFile(file) }

    private val onlyImages = PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)

    // The three pickers. The code after each one runs when the person has chosen
    private val coverPicker = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { photo ->
        if (photo != null) media.uploadCover(photo)
    }
    private val screenshotPicker = registerForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia(MAX_SCREENSHOTS)
    ) { photos -> media.uploadScreenshots(photos) }

    private val filePicker = registerForActivityResult(
        ActivityResultContracts.OpenMultipleDocuments()
    ) { files -> media.uploadFiles(files) }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = StepMediaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.screenshotList.adapter = screenshotAdapter
        binding.fileList.adapter = fileAdapter
        binding.coverButton.setOnClickListener { coverPicker.launch(onlyImages) }
        binding.screenshotButton.setOnClickListener { screenshotPicker.launch(onlyImages) }
        // "*/*" means every type of file
        binding.fileButton.setOnClickListener { filePicker.launch(arrayOf("*/*")) }

        media.project.observe(viewLifecycleOwner) { project ->
            showMedia(project)
            wizard.onMediaChanged(project)
        }
        media.isUploading.observe(viewLifecycleOwner) { isUploading -> showUploading(isUploading) }
        media.message.observe(viewLifecycleOwner) { message ->
            if (message != null) {
                showMessage(requireContext(), message)
                media.onMessageShown()
            }
        }

        // The project always exists here, because Next saved it
        val project = wizard.project.value
        if (project != null) media.open(project)
    }

    private fun showMedia(project: Project) {
        showCover(binding.coverImage, project.title, project.cover)
        screenshotAdapter.submitList(project.images)
        fileAdapter.submitList(project.files)
    }

    private fun showUploading(isUploading: Boolean) {
        binding.uploadBar.isVisible = isUploading
        binding.coverButton.isEnabled = !isUploading
        binding.screenshotButton.isEnabled = !isUploading
        binding.fileButton.isEnabled = !isUploading
        // Turns off Back and Next, because leaving would stop the upload
        wizard.setUploading(isUploading)
    }

    // Nothing to copy: uploads are already on the server
    override fun readInputs() {}

    override fun onDestroyView() {
        super.onDestroyView()
        binding.screenshotList.adapter = null
        binding.fileList.adapter = null
        _binding = null
    }

    companion object {
        // The server accepts up to 8 screenshots in a project
        private const val MAX_SCREENSHOTS = 8
    }
}
