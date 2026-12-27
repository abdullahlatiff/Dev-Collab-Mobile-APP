// Tests that a 401 ends the session everywhere except on the login call.
package com.devcollab.app.network

import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class UnauthorizedInterceptorTest {

    private lateinit var server: MockWebServer
    private lateinit var client: OkHttpClient
    private var sessionEndedCount = 0

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
        client = OkHttpClient.Builder()
            .addInterceptor(UnauthorizedInterceptor { sessionEndedCount++ })
            .build()
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun status401_endsSession() {
        call("/api/auth/me", 401)
        assertEquals(1, sessionEndedCount)
    }

    @Test
    fun status401_onLogin_doesNotEndSession() {
        call("/api/auth/login", 401)
        assertEquals(0, sessionEndedCount)
    }

    @Test
    fun otherAnswers_doNotEndSession() {
        call("/api/auth/me", 200)
        call("/api/auth/me", 403)
        assertEquals(0, sessionEndedCount)
    }

    // Makes one request that the fake server answers with the given code
    private fun call(path: String, code: Int) {
        server.enqueue(MockResponse().setResponseCode(code))
        val request = Request.Builder().url(server.url(path)).build()
        client.newCall(request).execute().close()
    }
}
