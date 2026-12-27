// Tests WorkspaceRepository against a fake server.
package com.devcollab.app.repository

import com.devcollab.app.models.TaskForm
import com.devcollab.app.models.UiState
import com.devcollab.app.network.ApiClient
import kotlinx.coroutines.test.runTest
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

class WorkspaceRepositoryTest {

    private lateinit var server: MockWebServer
    private lateinit var repository: WorkspaceRepository

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
        val url = server.url("/api/").toString()
        repository = WorkspaceRepository(ApiClient.createService(url, OkHttpClient()))
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    // The server resets every field that is missing, so all 7 must be there, also the empty ones
    @Test
    fun updateTask_sendsAllSevenFields() = runTest {
        server.enqueue(MockResponse().setBody("""{ "task": { "_id": "t", "assignee": null } }"""))

        val result = repository.updateTask("p", "t", TaskForm(title = "Login")) as UiState.Success

        val request = server.takeRequest()
        assertEquals("PATCH", request.method)
        assertEquals("/api/workspace/p/tasks/t", request.path)
        assertEquals(
            """{"title":"Login","description":"","status":"todo","priority":"medium","label":"","assignee":null,"dueDate":null}""",
            request.body.readUtf8()
        )
        assertNull(result.data.assignee)
    }

    @Test
    fun saveColumn_sendsTheIdsInOrder() = runTest {
        server.enqueue(MockResponse().setBody("""{ "ok": true }"""))

        repository.saveColumn("p", "done", listOf("b", "a"))

        val request = server.takeRequest()
        assertEquals("/api/workspace/p/tasks/reorder", request.path)
        assertEquals("""{"status":"done","ids":["b","a"]}""", request.body.readUtf8())
    }

    @Test
    fun getWorkspace_showsTheServersMessageToOutsiders() = runTest {
        server.enqueue(MockResponse().setResponseCode(403).setBody("""{ "message": "Only for members" }"""))

        val result = repository.getWorkspace("p") as UiState.Error

        assertEquals("Only for members", result.message)
    }
}
