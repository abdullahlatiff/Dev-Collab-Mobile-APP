// A post in the feed, and a comment under it.
package com.devcollab.app.models

import com.google.gson.annotations.SerializedName

data class Post(
    @SerializedName("_id") val id: String = "",
    // null if the author's account was deleted
    val author: UserCard? = null,
    val text: String = "",
    // Image ids
    val images: List<String> = emptyList(),
    val files: List<FileInfo> = emptyList(),
    // null when no project is shared
    val project: Project? = null,
    val likesCount: Int = 0,
    val commentsCount: Int = 0,
    val likedByMe: Boolean = false,
    val bookmarkedByMe: Boolean = false,
    val createdAt: String? = null
)

data class Comment(
    @SerializedName("_id") val id: String = "",
    val author: UserCard? = null,
    val text: String = "",
    val createdAt: String? = null
)

// One part of the feed. nextCursor asks for the following part, and null means the end.
data class PostPage(
    val items: List<Post> = emptyList(),
    val nextCursor: String? = null
)

data class PostResponse(val post: Post = Post())

data class LikeResponse(val likesCount: Int = 0)

data class CommentList(val items: List<Comment> = emptyList())

data class CommentRequest(val text: String)

data class CommentResponse(val comment: Comment = Comment())
