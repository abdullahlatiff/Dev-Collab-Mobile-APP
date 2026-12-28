// The five Admin lists look the same. These functions turn a user, project, order,
// report or log entry into the same kind of row, so one screen and one adapter are enough.
package com.devcollab.app.ui.admin

import com.devcollab.app.R
import com.devcollab.app.models.AdminOrder
import com.devcollab.app.models.AdminUser
import com.devcollab.app.models.AuditEntry
import com.devcollab.app.models.Paged
import com.devcollab.app.models.Project
import com.devcollab.app.models.Report
import com.devcollab.app.models.UiState
import com.devcollab.app.utils.label
import com.devcollab.app.utils.money
import com.devcollab.app.utils.saleLabel
import com.devcollab.app.utils.timeAgo

data class AdminRow(
    val id: String,
    val title: String,
    val subtitle: String,
    val details: String = "",
    val status: String = "",
    // Red instead of green
    val isStatusBad: Boolean = false,
    // The website's path of this thing. Tapping the row opens it
    val link: String = "",
    // What an admin can do with it
    val actions: List<AdminAction> = emptyList()
)

// textId is the text of the button in strings.xml
enum class AdminAction(val textId: Int) {
    BAN(R.string.admin_ban),
    UNBAN(R.string.admin_unban),
    MAKE_ADMIN(R.string.admin_make_admin),
    REMOVE_ADMIN(R.string.admin_remove_admin),
    REMOVE_PROJECT(R.string.admin_remove_project),
    RESTORE_PROJECT(R.string.admin_restore_project),
    REFUND(R.string.admin_refund),
    REPORT_DISMISS(R.string.admin_report_dismiss),
    REPORT_RESOLVE(R.string.admin_report_resolve),
    REPORT_HIDE(R.string.admin_report_hide),
    REPORT_REMOVE(R.string.admin_remove_project),
    REPORT_BAN(R.string.admin_report_ban)
}

fun userRow(user: AdminUser): AdminRow {
    val actions = listOf(
        if (user.isBanned) AdminAction.UNBAN else AdminAction.BAN,
        if (user.role == "admin") AdminAction.REMOVE_ADMIN else AdminAction.MAKE_ADMIN
    )
    return AdminRow(
        id = user.id,
        title = user.name,
        subtitle = "@${user.username} · ${label(user.role)} · joined ${timeAgo(user.createdAt)}",
        details = user.email,
        status = if (user.isBanned) "Banned" else "Active",
        isStatusBad = user.isBanned,
        link = "/u/${user.username}",
        actions = actions
    )
}

fun projectRow(project: Project): AdminRow {
    val isRemoved = project.deletedAt != null
    val sale = project.sale
    val status = when {
        isRemoved -> "Removed"
        project.isDraft -> "Draft"
        else -> "Live"
    }
    return AdminRow(
        id = project.id,
        title = project.title,
        subtitle = "${username(project.owner?.username)} · ${label(project.status)} · ${project.views} views",
        details = if (sale.mode == "none") "" else "${money(sale.price)} · ${saleLabel(sale.mode)}",
        status = status,
        isStatusBad = isRemoved,
        link = "/projects/${project.id}",
        actions = listOf(if (isRemoved) AdminAction.RESTORE_PROJECT else AdminAction.REMOVE_PROJECT)
    )
}

fun orderRow(order: AdminOrder): AdminRow {
    val isPaid = order.status == "paid"
    return AdminRow(
        id = order.id,
        title = order.projectTitle,
        subtitle = "${username(order.buyer?.username)} bought from ${username(order.seller?.username)}",
        details = "${money(order.amount)} · ${saleLabel(order.mode)} · ${timeAgo(order.createdAt)}",
        status = label(order.status),
        isStatusBad = !isPaid,
        actions = if (isPaid) listOf(AdminAction.REFUND) else emptyList()
    )
}

fun reportRow(report: Report): AdminRow {
    val target = report.target
    var details = report.details
    if (report.status != "open") {
        details = "${label(report.status)} by ${report.resolvedBy?.name ?: "an admin"}: ${report.resolution ?: ""}"
    }
    return AdminRow(
        id = report.id,
        title = "${label(report.reason)}: ${target?.label ?: "deleted content"}",
        subtitle = "${label(report.targetType)} · by ${username(report.reporter?.username)} · ${timeAgo(report.createdAt)}",
        details = details,
        status = label(target?.state ?: ""),
        isStatusBad = target?.state in listOf("banned", "removed", "hidden"),
        link = target?.link ?: "",
        actions = if (report.status == "open") reportActions(report.targetType) else emptyList()
    )
}

// Posts and comments can be hidden, projects removed
private fun reportActions(targetType: String): List<AdminAction> {
    val actions = mutableListOf(AdminAction.REPORT_DISMISS, AdminAction.REPORT_RESOLVE)
    if (targetType == "post" || targetType == "comment") actions.add(AdminAction.REPORT_HIDE)
    if (targetType == "project") actions.add(AdminAction.REPORT_REMOVE)
    actions.add(AdminAction.REPORT_BAN)
    return actions
}

fun auditRow(entry: AuditEntry): AdminRow {
    return AdminRow(
        id = entry.id,
        // "ban_user" -> "Ban user"
        title = label(entry.action.replace("_", " ")),
        subtitle = "${username(entry.admin?.username)} · ${entry.targetType} · ${timeAgo(entry.createdAt)}",
        details = entry.details
    )
}

// Deleted accounts have no username
private fun username(name: String?): String {
    return if (name.isNullOrEmpty()) "deleted user" else "@$name"
}

// Turns an answer of the server into rows. toRow is the function for one item
fun <T> toRows(result: UiState<Paged<T>>, toRow: (T) -> AdminRow): UiState<AdminPage> {
    return when (result) {
        is UiState.Success -> {
            val rows = mutableListOf<AdminRow>()
            for (item in result.data.items) {
                rows.add(toRow(item))
            }
            UiState.Success(AdminPage(rows, result.data.pages))
        }
        is UiState.Error -> result
        is UiState.Loading -> UiState.Loading
    }
}
