// Holds the logged-out screens: Landing, Login and Register.
// The screens are Fragments, and navigation/nav_auth.xml says how they connect.
package com.devcollab.app.ui.auth

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.devcollab.app.databinding.ActivityAuthBinding
import com.devcollab.app.ui.main.MainActivity

class AuthActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = ActivityAuthBinding.inflate(layoutInflater)
        setContentView(binding.root)
    }

    // Called by LoginFragment and RegisterFragment when they succeed
    fun openMain() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}
