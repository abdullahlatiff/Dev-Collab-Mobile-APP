// The sign-up screen. Same pattern as LoginFragment, with more fields.
package com.devcollab.app.ui.register

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.devcollab.app.R
import com.devcollab.app.databinding.FragmentRegisterBinding
import com.devcollab.app.models.RegisterRequest
import com.devcollab.app.models.UiState
import com.devcollab.app.models.User
import com.devcollab.app.ui.auth.AuthActivity

class RegisterFragment : Fragment() {

    private var _binding: FragmentRegisterBinding? = null
    private val binding get() = _binding!!
    private val viewModel: RegisterViewModel by viewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentRegisterBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.registerButton.setOnClickListener { onRegisterClicked() }
        binding.loginLink.setOnClickListener {
            findNavController().navigate(R.id.action_register_to_login)
        }
        viewModel.state.observe(viewLifecycleOwner) { state -> showState(state) }
    }

    private fun onRegisterClicked() {
        val request = RegisterRequest(
            name = binding.nameInput.text.toString().trim(),
            username = binding.usernameInput.text.toString().trim(),
            email = binding.emailInput.text.toString().trim(),
            password = binding.passwordInput.text.toString(),
            kind = selectedKind()
        )
        viewModel.register(request)
    }

    // Turns the chosen button into the word the server expects
    private fun selectedKind(): String {
        return when (binding.kindGroup.checkedButtonId) {
            R.id.designerButton -> "designer"
            R.id.creatorButton -> "creator"
            else -> "developer"
        }
    }

    private fun showState(state: UiState<User>) {
        val isLoading = state is UiState.Loading
        binding.progressBar.isVisible = isLoading
        binding.registerButton.isEnabled = !isLoading

        when (state) {
            is UiState.Loading -> showError("", emptyMap())
            is UiState.Success -> (requireActivity() as AuthActivity).openMain()
            is UiState.Error -> showError(state.message, state.fieldErrors)
        }
    }

    // A taken username or email has no field from the server, so it shows above the button
    private fun showError(message: String, fieldErrors: Map<String, String>) {
        binding.nameLayout.error = fieldErrors["name"]
        binding.usernameLayout.error = fieldErrors["username"]
        binding.emailLayout.error = fieldErrors["email"]
        binding.passwordLayout.error = fieldErrors["password"]

        binding.errorText.text = message
        binding.errorText.isVisible = message.isNotEmpty() && fieldErrors.isEmpty()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
