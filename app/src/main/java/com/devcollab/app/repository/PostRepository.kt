// Everything about posts: the feed, likes, bookmarks, comments and writing a post.
package com.devcollab.app.repository

import com.devcollab.app.database.LocalData
import com.devcollab.app.models.Comment
import com.devcollab.app.models.CommentList
import com.devcollab.app.models.CommentRequest
import com.devcollab.app.models.Post
import com.devcollab.app.models.PostPage
import com.devcollab.app.models.PostResponse
import com.devcollab.app.models.UiState
import com.devcollab.app.network.ApiClient
import com.devcollab.app.network.ApiService
import com.devcollab.app.network.ErrorParser
import java.io.IOException
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

class PostRepository(private val api: ApiService = ApiClient.service) {

    // Give a tab ("for-you", "following", "saved") or an author's username. The other is null.
    suspend fun getPosts(tab: String?, author: String?, cursor: String?): UiState<PostPage> {
        return try {
            UiState.Success(loadPosts(tab, author, cursor))
        } catch (e: Exception) {
            ErrorParser.parse(e)
        }
    }

    // From the server, or the saved list when offline. The saved list has everything on one page
    private suspend fun loadPosts(tab: String?, author: String?, cursor: String?): PostPage {
        val listName = if (tab != null) "tab:$tab" else "author:$author"
        try {
            val page = api.getPosts(tab, author, cursor)
            LocalData.savePosts(listName, page.items, isFirstPage = cursor == null)
            return page
        } catch (e: IOException) {
            if (cursor != null) throw e
            return PostPage(readSavedList(e, "posts", listName, Post::class.java))
        }
    }

    suspend fun getPost(id: String): UiState<Post> {
        return try {
            val response = withSavedCopy("post:$id", PostResponse::class.java) { api.getPost(id) }
            UiState.Success(response.post)
        } catch (e: Exception) {
            ErrorParser.parse(e)
        }
    }

    // Each photo is the bytes of a JPEG file
    suspend fun createPost(text: String, photos: List<ByteArray>): UiState<Post> {
        val parts = mutableListOf<MultipartBody.Part>()
        for (photo in photos) {
            val body = photo.toRequestBody("image/jpeg".toMediaType())
            // The server expects the field name "images" for every picture
            parts.add(MultipartBody.Part.createFormData("images", "photo.jpg", body))
        }
        return try {
            val textPart = text.toRequestBody("text/plain".toMediaType())
            UiState.Success(api.createPost(textPart, parts).post)
        } catch (e: Exception) {
            ErrorParser.parse(e)
        }
    }

    suspend fun deletePost(id: String): UiState<Unit> {
        return try {
            api.deletePost(id)
            LocalData.deletePost(id)
            UiState.Success(Unit)
        } catch (e: Exception) {
            ErrorParser.parse(e)
        }
    }

    // Returns the new number of likes
    suspend fun setLiked(id: String, liked: Boolean): UiState<Int> {
        return try {
            val response = if (liked) api.like(id) else api.unlike(id)
            UiState.Success(response.likesCount)
        } catch (e: Exception) {
            ErrorParser.parse(e)
        }
    }

    suspend fun setBookmarked(id: String, bookmarked: Boolean): UiState<Unit> {
        return try {
            if (bookmarked) api.addBookmark(id) else api.removeBookmark(id)
            UiState.Success(Unit)
        } catch (e: Exception) {
            ErrorParser.parse(e)
        }
    }

    suspend fun getComments(postId: String): UiState<List<Comment>> {
        return try {
            val list = withSavedCopy("comments:$postId", CommentList::class.java) { api.getComments(postId) }
            UiState.Success(list.items)
        } catch (e: Exception) {
            ErrorParser.parse(e)
        }
    }

    suspend fun addComment(postId: String, text: String): UiState<Comment> {
        return try {
            UiState.Success(api.addComment(postId, CommentRequest(text)).comment)
        } catch (e: Exception) {
            ErrorParser.parse(e)
        }
    }

    suspend fun deleteComment(id: String): UiState<Unit> {
        return try {
            api.deleteComment(id)
            UiState.Success(Unit)
        } catch (e: Exception) {
            ErrorParser.parse(e)
        }
    }
}
