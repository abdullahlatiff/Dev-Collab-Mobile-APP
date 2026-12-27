// A report about a person, project, post or comment. Admins see it on the Admin screen.
package com.devcollab.app.models

data class NewReport(
    // "user", "project", "post" or "comment"
    val targetType: String,
    val targetId: String,
    // "spam", "abuse", "scam", "copyright", "inappropriate" or "other"
    val reason: String,
    val details: String
)
