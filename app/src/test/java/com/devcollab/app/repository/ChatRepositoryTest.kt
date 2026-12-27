// Tests ChatRepository against a fake server.
package com.devcollab.app.repository

import com.devcollab.app.models.UiState
import com.devcollab.app.network.ApiClient
import kotlinx.coroutines.test.runTest
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class ChatRepositoryTest {

    private lateinit var server: MockWebServer
    private lateinit var repository: ChatRepository

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
        val url = server.url("/api/").toString()
        repository = ChatRepository(ApiClient.createService(url, OkHttpClient()))
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun getMessages_asksOnlyForNewerOnes() = runTest {
        server.enqueue(
            MockResponse().setBody(
                """{ "items": [{ "_id": "m2", "sender": null, "text": "Ali left the group", "createdAt": "2026-12-27T10:00:00.000Z" }],
                    "readMarks": [{ "user": "u2", "lastReadAt": "2026-12-27T10:00:00.000Z" }], "hasMore": false }"""
            )
        )

        val result = repository.getMessages("c", "m1", null) as UiState.Success

        assertEquals("/api/chat/conversations/c/messages?after=m1", server.takeRequest().path)
        assertNull(result.data.items[0].sender)
        assertEquals(1, result.data.readMarks.size)
    }

    // After starting a chat the server sends the members as ids only
    @Test
    fun openDirect_readsMembersWithoutDetails() = runTest {
        server.enqueue(
            MockResponse().setBody("""{ "conversation": { "_id": "c", "type": "direct", "project": null, "members": [{ "user": "u1" }] } }""")
        )

        val result = repository.openDirect("u2") as UiState.Success

        assertEquals("""{"userId":"u2"}""", server.takeRequest().body.readUtf8())
        assertEquals("c", result.data.id)
        assertEquals("u1", result.data.members[0].user?.id)
    }

    @Test
    fun sendFiles_usesTheFieldNameFiles() = runTest {
        server.enqueue(MockResponse().setResponseCode(201).setBody("""{ "message": {} }"""))
        val part = MultipartBody.Part.createFormData("files", "notes.pdf", "abc".toRequestBody())

        val result = repository.sendFiles("c", "Hello", listOf(part))

        val body = server.takeRequest().body.readUtf8()
        assertTrue(result is UiState.Success)
        assertTrue(body.contains("""name="files"; filename="notes.pdf""""))
        assertTrue(body.contains("Hello"))
    }
}
