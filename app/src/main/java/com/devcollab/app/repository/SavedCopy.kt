// The rule for every screen: ask the server and save the answer in SQLite.
// If the server can't be reached, use the saved answer.
package com.devcollab.app.repository

import com.devcollab.app.database.LocalData
import java.io.IOException

// For the answer of one screen, such as a project page. "askServer" is the call to the server
suspend fun <T : Any> withSavedCopy(name: String, type: Class<T>, askServer: suspend () -> T): T {
    try {
        val answer = askServer()
        LocalData.savePage(name, answer)
        return answer
    } catch (e: IOException) {
        // Offline and nothing saved: the screen shows the error with "Try again"
        return LocalData.readPage(name, type) ?: throw e
    }
}

// For lists that have their own table. Gives the saved list, or the error if there is none
suspend fun <T> readSavedList(error: IOException, table: String, listName: String, type: Class<T>): List<T> {
    val saved = LocalData.readList(table, listName, type)
    if (saved.isEmpty()) throw error
    return saved
}
