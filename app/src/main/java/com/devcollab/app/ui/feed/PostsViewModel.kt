// Holds a list of posts and handles like, bookmark and delete.
// Three screens use it: the feed (a tab), a profile (one author) and the post page (one post).
package com.devcollab.app.ui.feed

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.devcollab.app.models.Post
import com.devcollab.app.models.UiState
import com.devcollab.app.repository.PostRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class PostsViewModel : ViewModel() {

    private val repository = PostRepository()

    private val _state = MutableLiveData<UiState<List<Post>>>()
    val state: LiveData<UiState<List<Post>>> = _state

    // A short error to show once, for example when a like fails
    private val _message = MutableLiveData<String?>()
    val message: LiveData<String?> = _message

    // What this list shows. Only one of the three is set.
    var tab: String? = null
        private set
    private var author: String? = null
    private var postId: String? = null

    // Set when a post is opened, so it can be refreshed when the person comes back
    var openedPostId: String? = null

    private val posts = mutableListOf<Post>()
    private var nextCursor: String? = null
    private var loadJob: Job? = null

    // Likes and bookmarks that wait for the server, so a double tap can't send two at once
    private val waiting = mutableSetOf<String>()

    // Always loads again, so tapping the open tab refreshes it
    fun openTab(newTab: String) {
        tab = newTab
        load()
    }

    fun openAuthor(username: String) {
        if (_state.value != null) return
        author = username
        load()
    }

    fun openPost(id: String) {
        if (_state.value != null) return
        postId = id
        load()
    }

    // Also called by the Retry button
    fun load() {
        loadJob?.cancel()
        // Otherwise a like that is still on its way would show the posts of the old tab again
        posts.clear()
        nextCursor = null
        _state.value = UiState.Loading
        loadJob = viewModelScope.launch {
            val id = postId
            if (id != null) loadOnePost(id) else loadFirstPage()
        }
    }

    private suspend fun loadOnePost(id: String) {
        val result = repository.getPost(id)
        if (result is UiState.Success) {
            posts.clear()
            posts.add(result.data)
            showPosts()
        } else if (result is UiState.Error) {
            _state.value = result
        }
    }

    private suspend fun loadFirstPage() {
        val result = repository.getPosts(tab, author, null)
        if (result is UiState.Success) {
            posts.clear()
            posts.addAll(result.data.items)
            nextCursor = result.data.nextCursor
            showPosts()
        } else if (result is UiState.Error) {
            _state.value = result
        }
    }

    fun hasMore(): Boolean = nextCursor != null

    // Called when the list is scrolled to its end
    fun loadNextPage() {
        val isLoading = loadJob?.isActive == true
        if (isLoading || !hasMore()) return

        loadJob = viewModelScope.launch {
            val result = repository.getPosts(tab, author, nextCursor)
            // If this fails the list stays as it is, and scrolling tries again
            if (result is UiState.Success) {
                posts.addAll(result.data.items)
                nextCursor = result.data.nextCursor
                showPosts()
            }
        }
    }

    // Changes the heart at once, and changes it back if the server refuses
    fun toggleLike(post: Post) {
        if (!waiting.add("like" + post.id)) return
        val liked = !post.likedByMe
        val count = if (liked) post.likesCount + 1 else post.likesCount - 1
        showLike(post.id, liked, count)

        viewModelScope.launch {
            val result = repository.setLiked(post.id, liked)
            if (result is UiState.Success) {
                showLike(post.id, liked, result.data)
            } else if (result is UiState.Error) {
                showLike(post.id, post.likedByMe, post.likesCount)
                _message.value = result.message
            }
            waiting.remove("like" + post.id)
        }
    }

    // Works the same way as toggleLike
    fun toggleBookmark(post: Post) {
        if (!waiting.add("bookmark" + post.id)) return
        val bookmarked = !post.bookmarkedByMe
        showBookmark(post.id, bookmarked)

        viewModelScope.launch {
            val result = repository.setBookmarked(post.id, bookmarked)
            if (result is UiState.Error) {
                showBookmark(post.id, post.bookmarkedByMe)
                _message.value = result.message
            }
            waiting.remove("bookmark" + post.id)
        }
    }

    fun deletePost(post: Post) {
        viewModelScope.launch {
            val result = repository.deletePost(post.id)
            if (result is UiState.Success) {
                removePost(post.id)
            } else if (result is UiState.Error) {
                _message.value = result.message
            }
        }
    }

    fun removePost(id: String) {
        val index = indexOf(id)
        if (index == -1) return
        posts.removeAt(index)
        showPosts()
    }

    // Puts a post the person has just written at the top
    fun addNewPost(id: String) {
        viewModelScope.launch {
            val result = repository.getPost(id)
            if (result is UiState.Success && indexOf(id) == -1) {
                posts.add(0, result.data)
                showPosts()
            }
        }
    }

    // Likes and comments may have changed on the post page
    fun refreshOpenedPost() {
        val id = openedPostId ?: return
        openedPostId = null
        refreshPost(id)
    }

    fun refreshPost(id: String) {
        viewModelScope.launch {
            val result = repository.getPost(id)
            if (result is UiState.Success) replacePost(result.data)
        }
    }

    fun onMessageShown() {
        _message.value = null
    }

    private fun showLike(id: String, liked: Boolean, count: Int) {
        val index = indexOf(id)
        if (index != -1) replacePost(posts[index].copy(likedByMe = liked, likesCount = count))
    }

    private fun showBookmark(id: String, bookmarked: Boolean) {
        val index = indexOf(id)
        if (index != -1) replacePost(posts[index].copy(bookmarkedByMe = bookmarked))
    }

    private fun replacePost(post: Post) {
        val index = indexOf(post.id)
        if (index == -1) return
        posts[index] = post
        showPosts()
    }

    // -1 when the post isn't in the list
    private fun indexOf(id: String): Int {
        for (index in posts.indices) {
            if (posts[index].id == id) return index
        }
        return -1
    }

    // toList() makes a copy, so the adapter can compare the old list with the new one
    private fun showPosts() {
        _state.value = UiState.Success(posts.toList())
    }
}
