// Finds out what kind of file the person chose.
package com.devcollab.app.utils

import android.content.ContentResolver
import android.net.Uri
import android.provider.OpenableColumns

// Reads the name and the size in bytes of a chosen file
fun readFileInfo(resolver: ContentResolver, file: Uri): Pair<String, Long> {
    var name = "file"
    var size = 0L
    val columns = arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE)
    resolver.query(file, columns, null, null, null)?.use { cursor ->
        if (cursor.moveToFirst()) {
            name = cursor.getString(0) ?: name
            size = cursor.getLong(1)
        }
    }
    return Pair(name, size)
}

// Files the server accepts in a chat, next to pictures
private val CHAT_FILES = listOf(
    "pdf", "doc", "docx", "ppt", "pptx", "xls", "xlsx", "csv", "txt", "md", "zip", "rar", "7z", "tar", "gz"
)

fun isChatFile(name: String): Boolean {
    return name.substringAfterLast(".", "").lowercase() in CHAT_FILES
}

// The type the server wants for a project file, or null if it doesn't accept the file.
// Android has other names for some types, so we decide by the end of the file name.
fun projectFileType(name: String): String? {
    return when (name.substringAfterLast(".", "").lowercase()) {
        "zip" -> "application/zip"
        "tar" -> "application/x-tar"
        "gz", "tgz" -> "application/gzip"
        "pdf" -> "application/pdf"
        "txt" -> "text/plain"
        "md" -> "text/markdown"
        "jpg", "jpeg" -> "image/jpeg"
        "png" -> "image/png"
        "webp" -> "image/webp"
        "gif" -> "image/gif"
        "rar", "7z" -> "application/octet-stream"
        else -> null
    }
}
