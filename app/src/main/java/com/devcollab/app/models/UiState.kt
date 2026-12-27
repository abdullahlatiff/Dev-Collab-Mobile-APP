// The three states every screen can be in: loading, content or error.
// ViewModels put one of these in LiveData and the screen draws it.
package com.devcollab.app.models

sealed class UiState<out T> {

    object Loading : UiState<Nothing>()

    data class Success<T>(val data: T) : UiState<T>()

    // fieldErrors: field name -> message, shown under the form fields
    data class Error(
        val message: String,
        val fieldErrors: Map<String, String> = emptyMap()
    ) : UiState<Nothing>()
}
