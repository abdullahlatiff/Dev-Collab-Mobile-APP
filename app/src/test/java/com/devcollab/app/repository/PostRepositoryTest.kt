// Tests PostRepository against a fake server.
package com.devcollab.app.repository

import com.devcollab.app.models.UiState
import com.devcollab.app.network.ApiClient
import kotlinx.coroutines.test.runTest
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class PostRepositoryTest {

    private lateinit var server: MockWebServer
    private lateinit var repository: PostRepository

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
        val url = server.url("/api/").toString()
        repository = PostRepository(ApiClient.createService(url, OkHttpClient()))
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun getPosts_sendsCursorAndReadsNextOne() = runTest {
        server.enqueue(MockResponse().setBody("""{ "items": [{ "_id": "a", "project": null }], "nextCursor": "a" }"""))

        val result = repository.getPosts("for-you", null, "b") as UiState.Success

        assertEquals("/api/feed?tab=for-you&cursor=b", server.takeRequest().path)
        assertEquals("a", result.data.nextCursor)
        assertNull(result.data.items[0].project)
    }

    @Test
    fun setLiked_usesPostToLikeAndDeleteToUnlike() = runTest {
        server.enqueue(MockResponse().setBody("""{ "liked": true, "likesCount": 5 }"""))
        server.enqueue(MockResponse().setBody("""{ "liked": false, "likesCount": 4 }"""))

        val liked = repository.setLiked("a", true) as UiState.Success
        val unliked = repository.setLiked("a", false) as UiState.Success

        assertEquals(5, liked.data)
        assertEquals("POST", server.takeRequest().method)
        assertEquals(4, unliked.data)
        assertEquals("DELETE", server.takeRequest().method)
    }

    // A wrong field name or image type is refused by the server
    @Test
    fun createPost_sendsTextAndPhotosWithTheRightNames() = runTest {
        server.enqueue(MockResponse().setResponseCode(201).setBody("""{ "post": { "_id": "new" } }"""))

        val result = repository.createPost("Hello", listOf(byteArrayOf(1), byteArrayOf(2))) as UiState.Success
        val body = server.takeRequest().body.readUtf8()

        assertEquals("new", result.data.id)
        assertTrue(body.contains("name=\"text\""))
        assertEquals(2, body.split("name=\"images\"; filename=\"photo.jpg\"").size - 1)
        assertTrue(body.contains("Content-Type: image/jpeg"))
    }
}
