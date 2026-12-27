// The first screen. Shows the logo while SplashViewModel checks the session,
// then opens MainActivity or AuthActivity. Offline it still opens, if the data of an earlier login is saved.
package com.devcollab.app.ui.splash

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import com.devcollab.app.databinding.ActivitySplashBinding
import com.devcollab.app.models.UiState
import com.devcollab.app.ui.auth.AuthActivity
import com.devcollab.app.ui.main.MainActivity

class SplashActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashBinding
    private val viewModel: SplashViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.retryButton.setOnClickListener { viewModel.checkSession() }
        viewModel.state.observe(this) { state -> showState(state) }
    }

    private fun showState(state: UiState<Boolean>) {
        binding.progressBar.isVisible = state is UiState.Loading
        binding.errorGroup.isVisible = state is UiState.Error

        when (state) {
            is UiState.Loading -> {}
            is UiState.Success -> openNextScreen(state.data)
            is UiState.Error -> binding.errorText.text = state.message
        }
    }

    private fun openNextScreen(isLoggedIn: Boolean) {
        if (isLoggedIn) {
            startActivity(Intent(this, MainActivity::class.java))
        } else {
            startActivity(Intent(this, AuthActivity::class.java))
        }
        // Removes the splash screen, so Back doesn't return to it
        finish()
    }
}
