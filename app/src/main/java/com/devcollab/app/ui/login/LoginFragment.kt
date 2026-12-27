// The login screen. Sends what was typed to LoginViewModel and draws the state it gets back.
package com.devcollab.app.ui.login

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.devcollab.app.R
import com.devcollab.app.databinding.FragmentLoginBinding
import com.devcollab.app.models.UiState
import com.devcollab.app.models.User
import com.devcollab.app.ui.auth.AuthActivity

class LoginFragment : Fragment() {

    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!
    private val viewModel: LoginViewModel by viewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.loginButton.setOnClickListener { onLoginClicked() }
        binding.registerLink.setOnClickListener {
            findNavController().navigate(R.id.action_login_to_register)
        }
        viewModel.state.observe(viewLifecycleOwner) { state -> showState(state) }
    }

    private fun onLoginClicked() {
        val login = binding.loginInput.text.toString().trim()
        val password = binding.passwordInput.text.toString()
        viewModel.login(login, password)
    }

    private fun showState(state: UiState<User>) {
        val isLoading = state is UiState.Loading
        binding.progressBar.isVisible = isLoading
        // Stops a second tap while the first login is still running
        binding.loginButton.isEnabled = !isLoading

        when (state) {
            is UiState.Loading -> showError("", emptyMap())
            is UiState.Success -> (requireActivity() as AuthActivity).openMain()
            is UiState.Error -> showError(state.message, state.fieldErrors)
        }
    }

    // Field errors go under their field, any other message above the button
    private fun showError(message: String, fieldErrors: Map<String, String>) {
        binding.loginLayout.error = fieldErrors["login"]
        binding.passwordLayout.error = fieldErrors["password"]

        binding.errorText.text = message
        binding.errorText.isVisible = message.isNotEmpty() && fieldErrors.isEmpty()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
