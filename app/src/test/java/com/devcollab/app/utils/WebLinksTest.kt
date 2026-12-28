// Tests which screen opens for the link of a notification.
package com.devcollab.app.utils

import com.devcollab.app.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class WebLinksTest {

    @Test
    fun screenFor_findsTheScreenAndItsValue() {
        assertEquals(AppScreen(R.id.profileFragment, "username", "ayesha"), screenFor("/u/ayesha"))
        assertEquals(AppScreen(R.id.postDetailFragment, "postId", "p1"), screenFor("/feed/post/p1"))
        assertEquals(AppScreen(R.id.projectDetailFragment, "projectId", "p1"), screenFor("/projects/p1"))
        assertEquals(AppScreen(R.id.workspaceFragment, "projectId", "p1"), screenFor("/workspace/p1?tab=meetings"))
        assertEquals(AppScreen(R.id.chatFragment, "chatId", "c1"), screenFor("/messages/c1"))
        assertEquals(AppScreen(R.id.requestsFragment), screenFor("/requests?box=incoming"))
        assertEquals(AppScreen(R.id.ordersFragment, "tab", "sales"), screenFor("/orders?tab=sales"))
        assertEquals(AppScreen(R.id.ordersFragment, "tab", "purchases"), screenFor("/orders"))
    }

    // Ask AI answers with links like these
    @Test
    fun screenFor_findsThePagesWithoutAValue() {
        assertEquals(AppScreen(R.id.peopleFragment), screenFor("/people"))
        assertEquals(AppScreen(R.id.settingsFragment), screenFor("/settings?tab=account"))
        assertEquals(AppScreen(R.id.notificationsFragment), screenFor("/notifications"))
        assertEquals(AppScreen(R.id.wizardFragment), screenFor("/projects/new"))
        assertEquals(AppScreen(R.id.adminFragment), screenFor("/admin?tab=reports"))
    }

    @Test
    fun screenFor_returnsNullForUnknownPages() {
        assertNull(screenFor("/unknown"))
        assertNull(screenFor(""))
    }
}
