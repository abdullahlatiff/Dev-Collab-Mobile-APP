// Tests that the Explore filters become the right query for the server.
package com.devcollab.app.models

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class ProjectFilterTest {

    @Test
    fun emptyFilter_sendsOnlySortAndPage() {
        assertEquals(mapOf("sort" to "new", "page" to "1"), ProjectFilter().toQuery(1))
    }

    @Test
    fun listsAreJoinedWithCommas() {
        val query = ProjectFilter(statuses = listOf("idea", "abandoned"), tech = listOf("React", "Node")).toQuery(2)

        assertEquals("idea,abandoned", query["status"])
        assertEquals("React,Node", query["tech"])
        assertEquals("2", query["page"])
    }

    // Without forSale the server would also return projects that aren't for sale
    @Test
    fun anythingAboutPrice_addsForSale() {
        assertEquals("true", ProjectFilter(sort = "price-asc").toQuery(1)["forSale"])
        assertEquals("true", ProjectFilter(maxPrice = 20).toQuery(1)["forSale"])
        assertFalse(ProjectFilter(sort = "trending").toQuery(1).containsKey("forSale"))
    }
}
