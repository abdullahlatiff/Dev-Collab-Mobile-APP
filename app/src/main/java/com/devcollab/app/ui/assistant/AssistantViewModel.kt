// Holds the conversation with Ask AI and sends the questions.
package com.devcollab.app.ui.assistant

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.devcollab.app.models.AssistantMessage
import com.devcollab.app.models.Project
import com.devcollab.app.models.UiState
import com.devcollab.app.repository.AssistantRepository
import kotlinx.coroutines.launch

// One bubble on the screen
data class AssistantLine(val message: AssistantMessage, val isBasicAnswer: Boolean = false)

class AssistantViewModel : ViewModel() {

    private val repository = AssistantRepository()

    private val _lines = MutableLiveData<List<AssistantLine>>(emptyList())
    val lines: LiveData<List<AssistantLine>> = _lines

    // Projects that fit the last answer
    private val _projects = MutableLiveData<List<Project>>(emptyList())
    val projects: LiveData<List<Project>> = _projects

    // Loading while the AI thinks. null before the first question
    private val _askState = MutableLiveData<UiState<Unit>?>()
    val askState: LiveData<UiState<Unit>?> = _askState

    // The web path of the project that was open, or empty
    var page = ""

    // Returns false if the last answer is still on its way
    fun ask(question: String): Boolean {
        if (_askState.value is UiState.Loading) return false
        addLine(AssistantLine(AssistantMessage("user", question)))
        send()
        return true
    }

    // Also called by the Retry button. The question is already in the conversation then
    fun send() {
        _askState.value = UiState.Loading
        _projects.value = emptyList()
        viewModelScope.launch {
            val result = repository.ask(lastMessages(_lines.value.orEmpty()), page)
            if (result is UiState.Success) {
                val answer = AssistantMessage("assistant", result.data.reply)
                addLine(AssistantLine(answer, isBasicAnswer = result.data.mode == "mock"))
                _projects.value = result.data.projects
                _askState.value = UiState.Success(Unit)
            } else if (result is UiState.Error) {
                _askState.value = result
            }
        }
    }

    private fun addLine(line: AssistantLine) {
        _lines.value = _lines.value.orEmpty() + line
    }

    companion object {
        const val MAX_MESSAGES = 12
        const val MAX_LENGTH = 2000

        // The server takes a limited number of messages, each up to 2000 characters
        fun lastMessages(lines: List<AssistantLine>): List<AssistantMessage> {
            val messages = mutableListOf<AssistantMessage>()
            for (line in lines.takeLast(MAX_MESSAGES)) {
                messages.add(line.message.copy(text = line.message.text.take(MAX_LENGTH)))
            }
            return messages
        }
    }
}
