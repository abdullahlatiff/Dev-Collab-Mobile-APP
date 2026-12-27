// Tests the rules of the project form.
package com.devcollab.app.models

import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ProjectFormTest {

    @Test
    fun splitList_removesSpacesEmptyPartsAndDoubles() {
        assertEquals(listOf("React", "Node"), ProjectForm.splitList(" React, Node,, React ,"))
        assertEquals(emptyList<String>(), ProjectForm.splitList("  "))
    }

    @Test
    fun isLinkOk_wantsFullAddresses() {
        assertTrue(ProjectForm.isLinkOk(""))
        assertTrue(ProjectForm.isLinkOk("https://github.com/me/app"))
        assertFalse(ProjectForm.isLinkOk("github.com/me/app"))
    }

    @Test
    fun isSaleOk_wantsAPriceWhenForSale() {
        assertTrue(ProjectForm.isSaleOk(Sale("none", 0.0)))
        assertFalse(ProjectForm.isSaleOk(Sale("copy", 0.0)))
        assertTrue(ProjectForm.isSaleOk(Sale("copy", 15.0)))
    }

    // Gson must leave out everything that didn't change
    @Test
    fun changesSince_sendsOnlyChangedFields() {
        val old = ProjectForm(title = "Old", status = "idea")
        val new = old.copy(title = "New")

        assertEquals("""{"title":"New"}""", Gson().toJson(new.changesSince(old)))
    }

    @Test
    fun withoutMistakes_keepsTheLastSavedValue() {
        val saved = ProjectForm(title = "App", repoUrl = "https://a.com")
        val form = saved.copy(title = "", summary = "New", repoUrl = "wrong", sale = Sale("copy", 0.0))

        assertEquals(saved.copy(summary = "New"), form.withoutMistakes(saved))
    }
}
