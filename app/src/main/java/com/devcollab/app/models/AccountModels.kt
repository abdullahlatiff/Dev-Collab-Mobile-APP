// What the app sends when the person changes their own profile or account.
package com.devcollab.app.models

data class ProfileForm(
    val name: String,
    // "developer", "designer" or "creator"
    val kind: String,
    val headline: String,
    val bio: String,
    val location: String,
    // "open" or "busy"
    val availability: String,
    val skills: List<String>,
    val links: Links,
    val experience: List<Experience>
)

data class PasswordChange(val currentPassword: String, val newPassword: String)

// confirm must be the word DELETE
data class AccountDeletion(val password: String, val confirm: String)
