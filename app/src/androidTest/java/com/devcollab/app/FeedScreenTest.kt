// UI test (Espresso): the Home screen shows the posts the server sends.
// A fake server runs on the phone, so the test needs no login and never touches the real data.
package com.devcollab.app

import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.NoMatchingViewException
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.devcollab.app.database.LocalData
import com.devcollab.app.network.ApiClient
import com.devcollab.app.ui.main.MainActivity
import okhttp3.mockwebserver.Dispatcher
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.RecordedRequest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class FeedScreenTest {

    private val server = MockWebServer()

    @Before
    fun setUp() {
        server.dispatcher = FakeAnswers()
        server.start()
        // A database in memory, so the test doesn't change the data saved on this phone
        LocalData.init(ApplicationProvider.getApplicationContext(), null)
        ApiClient.useTestServer(server.url("/api/").toString())
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun feed_showsThePostsFromTheServer() {
        val screen = ActivityScenario.launch(MainActivity::class.java)

        waitForText("Hello from the test")
        onView(withText("Ayesha Khan")).check(matches(isDisplayed()))
        onView(withText("A second post")).check(matches(isDisplayed()))

        screen.close()
    }

    // The posts arrive a moment later, so try again for up to 10 seconds
    private fun waitForText(text: String) {
        for (attempt in 1..50) {
            try {
                onView(withText(text)).check(matches(isDisplayed()))
                return
            } catch (e: NoMatchingViewException) {
                Thread.sleep(200)
            }
        }
        onView(withText(text)).check(matches(isDisplayed()))
    }

    // Decides what the fake server answers to each request
    class FakeAnswers : Dispatcher() {
        override fun dispatch(request: RecordedRequest): MockResponse {
            val path = request.path ?: ""
            val body = when {
                path.startsWith("/api/auth/me") -> """{ "user": { "_id": "u1", "name": "Ali", "username": "ali" } }"""
                path.startsWith("/api/feed") -> POSTS
                else -> "{}"
            }
            return MockResponse().setBody(body)
        }
    }

    companion object {
        private const val POSTS = """{ "items": [
            { "_id": "p1", "text": "Hello from the test", "author": { "_id": "u2", "name": "Ayesha Khan", "username": "ayesha" } },
            { "_id": "p2", "text": "A second post", "author": { "_id": "u3", "name": "Sara Ali", "username": "sara" } }
        ], "nextCursor": null }"""
    }
}
