// Tests the SQLite code. It runs on a phone or emulator, because the computer has no Android SQLite.
// It uses a database in memory, so the data of the real app isn't touched.
package com.devcollab.app

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.devcollab.app.database.LocalData
import com.devcollab.app.models.Post
import com.devcollab.app.models.UserCard
import com.devcollab.app.repository.DraftRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LocalDataTest {

    @Before
    fun setUp() {
        LocalData.init(ApplicationProvider.getApplicationContext(), null)
    }

    @Test
    fun posts_comeBackInTheSameOrder() = runBlocking {
        val first = Post(id = "z", text = "First", author = UserCard(id = "u1", name = "Ali"))
        val second = Post(id = "a", text = "Second")
        LocalData.savePosts("tab:for-you", listOf(first), isFirstPage = true)
        LocalData.savePosts("tab:for-you", listOf(second), isFirstPage = false)

        val saved = LocalData.readList("posts", "tab:for-you", Post::class.java)

        assertEquals(listOf(first, second), saved)
    }

    @Test
    fun firstPage_replacesTheOldList() = runBlocking {
        LocalData.savePosts("tab:for-you", listOf(Post(id = "old")), isFirstPage = true)
        LocalData.savePosts("tab:for-you", listOf(Post(id = "new")), isFirstPage = true)

        val saved = LocalData.readList("posts", "tab:for-you", Post::class.java)

        assertEquals(1, saved.size)
        assertEquals("new", saved[0].id)
    }

    @Test
    fun clear_deletesTheCopiesButKeepsDrafts() = runBlocking {
        LocalData.savePosts("tab:for-you", listOf(Post(id = "p1")), isFirstPage = true)
        DraftRepository().add("u1", "My draft")

        LocalData.clear()

        assertTrue(LocalData.readList("posts", "tab:for-you", Post::class.java).isEmpty())
        assertEquals(1, DraftRepository().getAll("u1").size)
    }

    @Test
    fun drafts_canBeAddedChangedAndDeleted() = runBlocking {
        val drafts = DraftRepository()
        drafts.add("u1", "Hello")
        drafts.add("u2", "Not mine")

        val draft = drafts.getAll("u1").single()
        drafts.update(draft.id, "Hello again")
        assertEquals("Hello again", drafts.getAll("u1").single().text)

        drafts.delete(draft.id)
        assertTrue(drafts.getAll("u1").isEmpty())
        assertEquals(1, drafts.getAll("u2").size)
    }
}
