// Tests ProjectRepository against a fake server.
package com.devcollab.app.repository

import com.devcollab.app.models.ProjectFilter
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

class ProjectRepositoryTest {

    private lateinit var server: MockWebServer
    private lateinit var repository: ProjectRepository

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
        val url = server.url("/api/").toString()
        repository = ProjectRepository(ApiClient.createService(url, OkHttpClient()))
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    // In lists the owner is an object, but each member's user is only an id
    @Test
    fun getProjects_readsPeopleAsObjectOrId() = runTest {
        val json = """
            { "items": [{ "_id": "p1", "title": "StudySync",
                "owner": { "_id": "u1", "name": "Test Owner" },
                "members": [{ "user": "u1", "title": "Owner" }] }],
              "total": 1, "page": 1, "pages": 1 }
        """
        server.enqueue(MockResponse().setBody(json))

        val result = repository.getProjects(ProjectFilter(), 1) as UiState.Success
        val project = result.data.items[0]

        assertEquals("Test Owner", project.owner?.name)
        assertEquals("u1", project.members[0].user?.id)
    }

    @Test
    fun getProject_ownerCanBeNull() = runTest {
        server.enqueue(MockResponse().setBody("""{ "project": { "_id": "p1", "owner": null }, "access": {} }"""))

        val result = repository.getProject("p1") as UiState.Success

        assertNull(result.data.project.owner)
        assertEquals("/api/projects/p1", server.takeRequest().path)
    }

    @Test
    fun getProject_notFound_returnsServerMessage() = runTest {
        server.enqueue(MockResponse().setResponseCode(404).setBody("""{ "message": "Project not found" }"""))

        val result = repository.getProject("missing") as UiState.Error

        assertEquals("Project not found", result.message)
    }
}
