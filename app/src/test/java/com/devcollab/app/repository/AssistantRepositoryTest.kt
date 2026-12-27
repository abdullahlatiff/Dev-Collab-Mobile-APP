// Tests Ask AI against a fake server.
package com.devcollab.app.repository

import com.devcollab.app.models.AssistantMessage
import com.devcollab.app.models.UiState
import com.devcollab.app.network.ApiClient
import kotlinx.coroutines.test.runTest
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class AssistantRepositoryTest {

    private lateinit var server: MockWebServer
    private lateinit var repository: AssistantRepository

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
        val url = server.url("/api/").toString()
        repository = AssistantRepository(ApiClient.createService(url, OkHttpClient()))
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun ask_sendsTheConversationAndReadsTheAnswer() = runTest {
        server.enqueue(
            MockResponse().setBody(
                """{ "reply": "Try **StudySync**", "projects": [{ "_id": "p1", "title": "StudySync" }], "mode": "mock" }"""
            )
        )

        val result = repository.ask(listOf(AssistantMessage("user", "Hi")), "/projects/p1") as UiState.Success

        assertEquals(
            """{"messages":[{"role":"user","text":"Hi"}],"page":"/projects/p1"}""",
            server.takeRequest().body.readUtf8()
        )
        assertEquals("mock", result.data.mode)
        assertEquals("StudySync", result.data.projects[0].title)
    }
}
