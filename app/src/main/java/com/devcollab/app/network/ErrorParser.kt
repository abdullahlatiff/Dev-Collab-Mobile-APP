// Turns any failed call into a UiState.Error with a message a person can read.
// Every repository uses it, so errors look the same on every screen.
package com.devcollab.app.network

import com.devcollab.app.models.ErrorResponse
import com.devcollab.app.models.UiState
import com.google.gson.Gson
import com.google.gson.JsonParseException
import retrofit2.HttpException
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException

object ErrorParser {

    private const val GENERAL_MESSAGE = "Something went wrong. Please try again."
    private const val OFFLINE_MESSAGE = "Can't reach the server. Check your connection and try again."

    fun parse(error: Exception): UiState.Error {
        // Not a real error: a newer search replaced this one, so let the coroutine stop
        if (error is CancellationException) throw error

        if (error is HttpException) {
            // The server answered with an error code such as 400
            val body = error.response()?.errorBody()?.string()
            return parseBody(body)
        }
        if (error is IOException) {
            // No answer at all: offline, server stopped or timeout
            return UiState.Error(OFFLINE_MESSAGE)
        }
        return UiState.Error(GENERAL_MESSAGE)
    }

    // Reads { "message": "...", "details": [{ "field": "...", "message": "..." }] }
    fun parseBody(body: String?): UiState.Error {
        val response = readJson(body)
        val message = response?.message ?: GENERAL_MESSAGE

        val fieldErrors = mutableMapOf<String, String>()
        for (detail in response?.details ?: emptyList()) {
            // Keep only the first error of each field
            if (!fieldErrors.containsKey(detail.field)) {
                fieldErrors[detail.field] = detail.message
            }
        }
        return UiState.Error(message, fieldErrors)
    }

    // Returns null if the body is empty or isn't JSON
    private fun readJson(body: String?): ErrorResponse? {
        return try {
            Gson().fromJson(body, ErrorResponse::class.java)
        } catch (e: JsonParseException) {
            null
        }
    }
}
