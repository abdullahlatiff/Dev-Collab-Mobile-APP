// Tests how users, orders and reports become rows, and what an admin can do with them.
package com.devcollab.app.ui.admin

import com.devcollab.app.models.AdminOrder
import com.devcollab.app.models.AdminUser
import com.devcollab.app.models.Project
import com.devcollab.app.models.Report
import com.devcollab.app.models.ReportTarget
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AdminRowsTest {

    @Test
    fun userRow_offersTheOppositeOfTheStateNow() {
        val normal = userRow(AdminUser(id = "u1", username = "ali"))
        val banned = userRow(AdminUser(id = "u2", role = "admin", isBanned = true))

        assertEquals(listOf(AdminAction.BAN, AdminAction.MAKE_ADMIN), normal.actions)
        assertEquals("/u/ali", normal.link)
        assertEquals(listOf(AdminAction.UNBAN, AdminAction.REMOVE_ADMIN), banned.actions)
        assertTrue(banned.isStatusBad)
    }

    @Test
    fun projectRow_canBeRemovedOrRestored() {
        assertEquals(listOf(AdminAction.REMOVE_PROJECT), projectRow(Project(id = "p1")).actions)
        val removed = projectRow(Project(id = "p1", deletedAt = "2026-12-01T00:00:00.000Z"))
        assertEquals(listOf(AdminAction.RESTORE_PROJECT), removed.actions)
        assertEquals("Removed", removed.status)
    }

    @Test
    fun orderRow_refundsOnlyPaidOrders() {
        assertEquals(listOf(AdminAction.REFUND), orderRow(AdminOrder(status = "paid")).actions)
        assertTrue(orderRow(AdminOrder(status = "refunded")).actions.isEmpty())
        assertEquals("deleted user bought from deleted user", orderRow(AdminOrder()).subtitle)
    }

    @Test
    fun reportRow_offersWhatFitsTheTarget() {
        val post = reportRow(Report(targetType = "post", reason = "spam", target = ReportTarget("Buy now", "/feed/post/1", "visible")))
        val project = reportRow(Report(targetType = "project", reason = "scam"))
        val closed = reportRow(Report(targetType = "post", reason = "spam", status = "resolved", resolution = "hide"))

        assertTrue(AdminAction.REPORT_HIDE in post.actions)
        assertEquals("Spam: Buy now", post.title)
        assertTrue(AdminAction.REPORT_REMOVE in project.actions)
        assertEquals("Scam: deleted content", project.title)
        assertTrue(closed.actions.isEmpty())
        assertEquals("Resolved by an admin: hide", closed.details)
    }
}
