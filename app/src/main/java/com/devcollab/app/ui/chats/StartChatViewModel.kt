// Starts a chat with one person or a new group. Used by New chat, profiles and the project page.
package com.devcollab.app.ui.chats

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.devcollab.app.models.Conversation
import com.devcollab.app.models.UiState
import com.devcollab.app.models.UserCard
import com.devcollab.app.repository.ChatRepository
import kotlinx.coroutines.launch

class StartChatViewModel : ViewModel() {

    private val repository = ChatRepository()

    // The people chosen for a new group
    private val _members = MutableLiveData<List<UserCard>>(emptyList())
    val members: LiveData<List<UserCard>> = _members

    // The id of the chat to open. null when there is nothing to do
    private val _state = MutableLiveData<UiState<String>?>()
    val state: LiveData<UiState<String>?> = _state

    // Tapping a person a second time takes them out again
    fun addOrRemove(person: UserCard) {
        val members = _members.value.orEmpty()
        if (person in members) {
            _members.value = members - person
        } else if (members.size < MAX_MEMBERS) {
            _members.value = members + person
        }
    }

    fun openDirect(userId: String) {
        // Ignores a second tap while the first is on its way
        if (_state.value is UiState.Loading) return
        _state.value = UiState.Loading
        viewModelScope.launch {
            showResult(repository.openDirect(userId))
        }
    }

    fun createGroup(title: String) {
        if (_state.value is UiState.Loading) return
        val ids = mutableListOf<String>()
        for (person in _members.value.orEmpty()) {
            ids.add(person.id)
        }
        _state.value = UiState.Loading
        viewModelScope.launch {
            showResult(repository.createGroup(title, ids))
        }
    }

    private fun showResult(result: UiState<Conversation>) {
        if (result is UiState.Success) {
            _state.value = UiState.Success(result.data.id)
        } else if (result is UiState.Error) {
            _state.value = result
        }
    }

    fun onResultShown() {
        _state.value = null
    }

    companion object {
        // A group has up to 25 people, and one of them is me
        const val MAX_MEMBERS = 24
    }
}
