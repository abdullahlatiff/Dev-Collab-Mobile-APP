// Tests the Admin requests against a fake server.
package com.devcollab.app.repository

import com.devcollab.app.models.UiState
import com.devcollab.app.models.UserChange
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

class AdminRepositoryTest {

    private lateinit var server: MockWebServer
    private lateinit var repository: AdminRepository

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
        val url = server.url("/api/").toString()
        repository = AdminRepository(ApiClient.createService(url, OkHttpClient()))
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    // A field that is null must be left out, otherwise the server would refuse it
    @Test
    fun changeUser_sendsOnlyWhatChanges() = runTest {
        server.enqueue(MockResponse().setBody("""{ "user": {} }"""))

        val result = repository.changeUser("u1", UserChange(isBanned = true, note = "Spam"))

        assertTrue(result is UiState.Success)
        val request = server.takeRequest()
        assertEquals("/api/admin/users/u1", request.path)
        assertEquals("""{"isBanned":true,"note":"Spam"}""", request.body.readUtf8())
    }

    @Test
    fun removeProject_sendsTheNoteWithDelete() = runTest {
        server.enqueue(MockResponse().setBody("""{ "ok": true }"""))

        repository.removeProject("p1", "Copied")

        val request = server.takeRequest()
        assertEquals("DELETE", request.method)
        assertEquals("""{"note":"Copied"}""", request.body.readUtf8())
    }

    @Test
    fun getOrders_readsAnOrderWhoseProjectIsOnlyAnId() = runTest {
        server.enqueue(
            MockResponse().setBody(
                """{ "items": [{ "_id": "o1", "project": "p1", "projectTitle": "StudySync", "amount": 15,
                    "buyer": null, "seller": { "_id": "u2", "username": "sara" } }], "total": 1, "page": 1, "pages": 1 }"""
            )
        )

        val result = repository.getOrders(1) as UiState.Success

        assertEquals("StudySync", result.data.items[0].projectTitle)
        assertEquals("sara", result.data.items[0].seller?.username)
    }
}
