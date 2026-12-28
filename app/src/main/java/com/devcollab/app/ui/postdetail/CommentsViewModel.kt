// Loads, adds and deletes the comments of one post.
package com.devcollab.app.ui.postdetail

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.devcollab.app.models.Comment
import com.devcollab.app.models.UiState
import com.devcollab.app.repository.PostRepository
import kotlinx.coroutines.launch

class CommentsViewModel : ViewModel() {

    private val repository = PostRepository()

    private val _state = MutableLiveData<UiState<List<Comment>>>()
    val state: LiveData<UiState<List<Comment>>> = _state

    // null = nothing was sent. Otherwise the progress of the comment being sent
    private val _sendState = MutableLiveData<UiState<Comment>?>()
    val sendState: LiveData<UiState<Comment>?> = _sendState

    // The last comment that was sent, so the page removes only that text from the field
    var sentText = ""
        private set

    // A short error to show once
    private val _message = MutableLiveData<String?>()
    val message: LiveData<String?> = _message

    private val comments = mutableListOf<Comment>()

    fun loadOnce(postId: String) {
        if (_state.value == null) load(postId)
    }

    // Also called by the Retry button
    fun load(postId: String) {
        _state.value = UiState.Loading
        viewModelScope.launch {
            val result = repository.getComments(postId)
            if (result is UiState.Success) {
                comments.clear()
                comments.addAll(result.data)
                _state.value = UiState.Success(comments.toList())
            } else {
                _state.value = result
            }
        }
    }

    fun send(postId: String, text: String) {
        if (text.isEmpty() || _sendState.value is UiState.Loading) return
        sentText = text
        _sendState.value = UiState.Loading
        viewModelScope.launch {
            val result = repository.addComment(postId, text)
            // First the result, so the page knows it must scroll when the new list arrives
            _sendState.value = result
            if (result is UiState.Success) {
                comments.add(result.data)
                _state.value = UiState.Success(comments.toList())
            }
        }
    }

    // Called when the screen has reacted to the result, so it doesn't react again after rotating
    fun onSendResultShown() {
        _sendState.value = null
    }

    fun delete(comment: Comment) {
        viewModelScope.launch {
            val result = repository.deleteComment(comment.id)
            if (result is UiState.Success) {
                comments.remove(comment)
                _state.value = UiState.Success(comments.toList())
            } else if (result is UiState.Error) {
                _message.value = result.message
            }
        }
    }

    fun onMessageShown() {
        _message.value = null
    }
}
