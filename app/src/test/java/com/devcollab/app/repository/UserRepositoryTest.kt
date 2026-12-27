// Tests changes to my own profile against a fake server.
package com.devcollab.app.repository

import com.devcollab.app.models.Links
import com.devcollab.app.models.ProfileForm
import com.devcollab.app.models.UiState
import com.devcollab.app.network.ApiClient
import kotlinx.coroutines.test.runTest
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class UserRepositoryTest {

    private lateinit var server: MockWebServer
    private lateinit var repository: UserRepository

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
        val url = server.url("/api/").toString()
        repository = UserRepository(ApiClient.createService(url, OkHttpClient()))
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    private val form = ProfileForm(
        name = "Ali", kind = "developer", headline = "", bio = "", location = "", availability = "open",
        skills = listOf("Kotlin"), links = Links(github = "github.com/ali"), experience = emptyList()
    )

    // The form shows this message under the GitHub field
    @Test
    fun updateProfile_returnsTheErrorOfALink() = runTest {
        server.enqueue(
            MockResponse().setResponseCode(400).setBody(
                """{ "message": "Check the form", "details": [{ "field": "links.github", "message": "Use a full link" }] }"""
            )
        )

        val result = repository.updateProfile(form) as UiState.Error

        val request = server.takeRequest()
        assertEquals("PATCH", request.method)
        assertEquals("/api/users/me", request.path)
        assertEquals("Use a full link", result.fieldErrors["links.github"])
    }

    @Test
    fun uploadPicture_usesTheNameTheServerExpects() = runTest {
        server.enqueue(MockResponse().setBody("""{ "user": { "_id": "u1", "avatar": "img1" } }"""))

        val result = repository.uploadPicture("avatar", byteArrayOf(1, 2, 3)) as UiState.Success

        val request = server.takeRequest()
        val body = request.body.readUtf8()
        assertEquals("/api/users/me/avatar", request.path)
        assertTrue(body.contains("name=\"avatar\""))
        assertTrue(body.contains("image/jpeg"))
        assertEquals("img1", result.data.avatar)
    }

    @Test
    fun setFollowing_usesPostToFollowAndDeleteToUnfollow() = runTest {
        server.enqueue(MockResponse().setBody("""{ "following": true }"""))
        server.enqueue(MockResponse().setBody("""{ "following": false }"""))

        repository.setFollowing("u2", true)
        repository.setFollowing("u2", false)

        val first = server.takeRequest()
        assertEquals("POST", first.method)
        assertEquals("/api/users/u2/follow", first.path)
        assertEquals("DELETE", server.takeRequest().method)
    }
}
