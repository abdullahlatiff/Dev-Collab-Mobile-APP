// The shape of every error from the server. ErrorParser reads it.
package com.devcollab.app.models

data class ErrorResponse(
    val message: String? = null,
    // Only sent when a form field is wrong
    val details: List<FieldError>? = null
)

data class FieldError(
    val field: String = "",
    val message: String = ""
)
