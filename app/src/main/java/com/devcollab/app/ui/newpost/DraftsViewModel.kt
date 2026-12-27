// The drafts on the New post screen: shows, saves, opens and deletes them.
package com.devcollab.app.ui.newpost

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.devcollab.app.models.Draft
import com.devcollab.app.repository.DraftRepository
import kotlinx.coroutines.launch

class DraftsViewModel : ViewModel() {

    private val repository = DraftRepository()

    private val _drafts = MutableLiveData<List<Draft>>(emptyList())
    val drafts: LiveData<List<Draft>> = _drafts

    private var userId = ""
    // The draft that is in the text field now. null for a new text
    private var openDraftId: Long? = null

    fun load(myId: String) {
        userId = myId
        viewModelScope.launch { showDrafts() }
    }

    fun save(text: String) {
        val id = openDraftId
        openDraftId = null
        viewModelScope.launch {
            store(id, text)
            showDrafts()
        }
    }

    // Saves the text that was in the field first, so opening a draft never loses it
    fun open(draft: Draft, currentText: String) {
        val oldId = openDraftId
        openDraftId = draft.id
        viewModelScope.launch {
            if (currentText.isNotEmpty()) store(oldId, currentText)
            showDrafts()
        }
    }

    fun isOpen(draft: Draft): Boolean = draft.id == openDraftId

    fun delete(draft: Draft) {
        if (isOpen(draft)) openDraftId = null
        viewModelScope.launch {
            repository.delete(draft.id)
            showDrafts()
        }
    }

    // The draft has become a real post
    fun onPosted() {
        val id = openDraftId ?: return
        openDraftId = null
        viewModelScope.launch { repository.delete(id) }
    }

    private suspend fun store(id: Long?, text: String) {
        if (id == null) repository.add(userId, text) else repository.update(id, text)
    }

    private suspend fun showDrafts() {
        _drafts.value = repository.getAll(userId)
    }
}
