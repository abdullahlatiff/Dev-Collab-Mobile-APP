// Tests sending a report against a fake server.
package com.devcollab.app.repository

import com.devcollab.app.models.NewReport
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

class ReportRepositoryTest {

    private lateinit var server: MockWebServer
    private lateinit var repository: ReportRepository

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
        val url = server.url("/api/").toString()
        repository = ReportRepository(ApiClient.createService(url, OkHttpClient()))
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun send_sendsWhatIsReportedAndWhy() = runTest {
        server.enqueue(MockResponse().setResponseCode(201).setBody("""{ "ok": true }"""))

        val result = repository.send(NewReport("comment", "c1", "spam", "Ads"))

        assertTrue(result is UiState.Success)
        val request = server.takeRequest()
        assertEquals("/api/reports", request.path)
        assertEquals(
            """{"targetType":"comment","targetId":"c1","reason":"spam","details":"Ads"}""",
            request.body.readUtf8()
        )
    }
}
