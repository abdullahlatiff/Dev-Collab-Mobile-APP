// The panel to ask for a place in a team. It shares ProjectDetailViewModel with the project page.
package com.devcollab.app.ui.project

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import com.devcollab.app.R
import com.devcollab.app.databinding.SheetJoinBinding
import com.devcollab.app.models.UiState
import com.devcollab.app.utils.openFullHeight
import com.devcollab.app.utils.showMessage
import com.devcollab.app.utils.showTextOrHide
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class JoinRequestBottomSheet : BottomSheetDialogFragment() {

    private var _binding: SheetJoinBinding? = null
    private val binding get() = _binding!!
    private val viewModel: ProjectDetailViewModel by viewModels({ requireParentFragment() })

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = SheetJoinBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        openFullHeight(this)
        showNeededRoles()
        binding.sendButton.setOnClickListener {
            viewModel.sendJoinRequest(
                role = binding.roleInput.text.toString().trim(),
                message = binding.messageInput.text.toString().trim()
            )
        }
        viewModel.joinState.observe(viewLifecycleOwner) { state -> showJoinState(state) }
    }

    // A hint under the field, such as "Needed: Designer, Tester"
    private fun showNeededRoles() {
        val state = viewModel.state.value
        if (state is UiState.Success && state.data.project.rolesNeeded.isNotEmpty()) {
            val roles = state.data.project.rolesNeeded.joinToString(", ")
            binding.roleLayout.helperText = getString(R.string.roles_wanted, roles)
        }
    }

    private fun showJoinState(state: UiState<Unit>?) {
        binding.sendButton.isEnabled = state !is UiState.Loading
        showTextOrHide(binding.errorText, if (state is UiState.Error) state.message else "")
        if (state is UiState.Success) {
            showMessage(requireContext(), getString(R.string.request_sent))
            dismiss()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
