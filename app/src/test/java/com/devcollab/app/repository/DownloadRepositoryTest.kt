// Tests DownloadRepository against a fake server.
package com.devcollab.app.repository

import com.devcollab.app.models.UiState
import com.devcollab.app.network.ApiClient
import java.io.ByteArrayOutputStream
import kotlinx.coroutines.test.runTest
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class DownloadRepositoryTest {

    private lateinit var server: MockWebServer
    private lateinit var repository: DownloadRepository

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
        val url = server.url("/api/").toString()
        repository = DownloadRepository(ApiClient.createService(url, OkHttpClient()))
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun download_writesTheBytesOfTheFile() = runTest {
        server.enqueue(MockResponse().setBody("hello"))
        val file = ByteArrayOutputStream()

        val result = repository.download("projects/p1/files/f1") { file }

        assertTrue(result is UiState.Success)
        assertEquals("/api/projects/p1/files/f1", server.takeRequest().path)
        assertEquals("hello", file.toString())
    }

    @Test
    fun download_showsTheMessageOfTheServer() = runTest {
        server.enqueue(MockResponse().setResponseCode(403).setBody("""{ "message": "Buy this project first" }"""))
        val file = ByteArrayOutputStream()

        val result = repository.download("projects/p1/files/f1") { file } as UiState.Error

        assertEquals("Buy this project first", result.message)
        assertEquals(0, file.size())
    }
}
