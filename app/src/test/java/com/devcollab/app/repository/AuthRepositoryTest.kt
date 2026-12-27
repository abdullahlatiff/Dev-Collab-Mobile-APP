// Tests AuthRepository against a fake server (MockWebServer), so no real server is needed.
package com.devcollab.app.repository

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

class AuthRepositoryTest {

    private lateinit var server: MockWebServer
    private lateinit var repository: AuthRepository

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
        val url = server.url("/api/").toString()
        repository = AuthRepository(ApiClient.createService(url, OkHttpClient()))
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun login_success_returnsUser() = runTest {
        val json = """{ "user": { "_id": "abc", "name": "Test Person", "username": "tester" } }"""
        server.enqueue(MockResponse().setBody(json))

        val result = repository.login("tester", "secret123") as UiState.Success

        assertEquals("abc", result.data.id)
        assertEquals("Test Person", result.data.name)
    }

    @Test
    fun login_sendsRememberTrue_toTheRightAddress() = runTest {
        server.enqueue(MockResponse().setBody("""{ "user": {} }"""))

        repository.login("tester", "secret123")

        val request = server.takeRequest()
        assertEquals("/api/auth/login", request.path)
        assertTrue(request.body.readUtf8().contains("\"remember\":true"))
    }

    @Test
    fun login_wrongPassword_returnsServerMessage() = runTest {
        val json = """{ "message": "Wrong email/username or password" }"""
        server.enqueue(MockResponse().setResponseCode(401).setBody(json))

        val result = repository.login("tester", "wrong") as UiState.Error

        assertEquals("Wrong email/username or password", result.message)
    }

    @Test
    fun login_serverStopped_returnsOfflineMessage() = runTest {
        server.shutdown()

        val result = repository.login("tester", "secret123") as UiState.Error

        assertTrue(result.message.startsWith("Can't reach the server"))
    }
}
