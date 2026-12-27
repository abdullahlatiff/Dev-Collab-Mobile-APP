// The Settings screen: edit profile, dark mode, change password, delete account.
package com.devcollab.app.ui.settings

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.devcollab.app.R
import com.devcollab.app.databinding.DialogDeleteAccountBinding
import com.devcollab.app.databinding.FragmentSettingsBinding
import com.devcollab.app.models.UiState
import com.devcollab.app.ui.main.MainViewModel
import com.devcollab.app.utils.isDarkTheme
import com.devcollab.app.utils.saveTheme
import com.devcollab.app.utils.showMessage
import com.devcollab.app.utils.showTextOrHide
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!
    private val viewModel: SettingsViewModel by viewModels()
    // The Activity's ViewModel knows who is logged in
    private val mainViewModel: MainViewModel by activityViewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.editProfileButton.setOnClickListener { openEditProfile() }
        binding.passwordButton.setOnClickListener { onChangePasswordClicked() }
        binding.deleteButton.setOnClickListener { askDeleteAccount() }

        mainViewModel.user.observe(viewLifecycleOwner) { user ->
            if (user != null) {
                binding.accountText.text = getString(R.string.signed_in_as, user.email, user.username)
            }
        }
        viewModel.passwordState.observe(viewLifecycleOwner) { state -> showPasswordState(state) }
        viewModel.deleteState.observe(viewLifecycleOwner) { state -> showDeleteState(state) }
    }

    // Runs after Android has put back the switch, so restoring it doesn't count as a tap
    override fun onViewStateRestored(savedInstanceState: Bundle?) {
        super.onViewStateRestored(savedInstanceState)
        binding.darkSwitch.isChecked = isDarkTheme(requireContext())
        binding.darkSwitch.setOnCheckedChangeListener { _, isChecked ->
            saveTheme(requireContext(), isChecked)
        }
    }

    private fun openEditProfile() {
        if (mainViewModel.user.value == null) {
            // Not loaded yet, for example because the server was off
            showMessage(requireContext(), getString(R.string.still_loading))
            mainViewModel.loadUser()
        } else {
            findNavController().navigate(R.id.editProfileFragment)
        }
    }

    private fun onChangePasswordClicked() {
        val current = binding.currentInput.text.toString()
        val new = binding.newInput.text.toString()
        val isSame = new == binding.repeatInput.text.toString()

        binding.currentLayout.error = if (current.isEmpty()) getString(R.string.error_current_password) else null
        binding.repeatLayout.error = if (isSame) null else getString(R.string.error_repeat_password)
        if (current.isEmpty() || !isSame) return

        // The old cookie stops working now. A badge request with it would log the person out
        mainViewModel.stopPolling()
        viewModel.changePassword(current, new)
    }

    private fun showPasswordState(state: UiState<Unit>?) {
        if (state == null) return
        binding.passwordButton.isEnabled = state !is UiState.Loading
        if (state is UiState.Loading) return

        mainViewModel.startPolling()
        if (state is UiState.Error) {
            // A rule for the new password shows under its field, any other message above the button
            val newError = state.fieldErrors["newPassword"]
            binding.newLayout.error = newError
            showTextOrHide(binding.errorText, if (newError == null) state.message else "")
        } else {
            binding.newLayout.error = null
            showTextOrHide(binding.errorText, "")
            binding.currentInput.text?.clear()
            binding.newInput.text?.clear()
            binding.repeatInput.text?.clear()
            showMessage(requireContext(), getString(R.string.password_changed))
        }
        viewModel.onPasswordResultShown()
    }

    // The password and the word DELETE make sure this doesn't happen by accident
    private fun askDeleteAccount() {
        val dialog = DialogDeleteAccountBinding.inflate(layoutInflater)
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.delete_account_question)
            .setMessage(R.string.delete_account_explanation)
            .setView(dialog.root)
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.delete_forever) { _, _ ->
                viewModel.deleteAccount(
                    password = dialog.passwordInput.text.toString(),
                    confirm = dialog.confirmInput.text.toString().trim()
                )
            }
            .show()
    }

    private fun showDeleteState(state: UiState<Unit>?) {
        binding.deleteButton.isEnabled = state !is UiState.Loading
        if (state is UiState.Success) {
            // Removes the cookie and opens the start screen
            mainViewModel.logout()
        } else if (state is UiState.Error) {
            showMessage(requireContext(), state.message)
            viewModel.onDeleteResultShown()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        // In case the person left while the password was being changed
        if (viewModel.passwordState.value is UiState.Loading) mainViewModel.startPolling()
        _binding = null
    }
}
