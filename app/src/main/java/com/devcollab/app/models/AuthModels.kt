// What the app sends to and receives from the /auth endpoints.
// Gson turns these classes into JSON and back.
package com.devcollab.app.models

data class LoginRequest(
    // Email address or username
    val login: String,
    val password: String,
    // true gives a 30-day cookie
    val remember: Boolean = true
)

data class RegisterRequest(
    val name: String,
    val username: String,
    val email: String,
    val password: String,
    // "developer", "designer" or "creator"
    val kind: String
)

data class UserResponse(val user: User = User())

data class OkResponse(val ok: Boolean = false)
