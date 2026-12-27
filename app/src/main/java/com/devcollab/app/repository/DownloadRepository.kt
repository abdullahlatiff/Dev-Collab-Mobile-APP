// Downloads a file from the server and writes it to the phone.
package com.devcollab.app.repository

import com.devcollab.app.models.UiState
import com.devcollab.app.network.ApiClient
import com.devcollab.app.network.ApiService
import com.devcollab.app.network.ErrorParser
import java.io.IOException
import java.io.OutputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class DownloadRepository(private val api: ApiService = ApiClient.service) {

    // address is the path after "/api/". openFile opens the empty file on the phone.
    suspend fun download(address: String, openFile: () -> OutputStream?): UiState<Unit> {
        return try {
            val body = api.download(address)
            // Dispatchers.IO: background threads for slow work with files and the network
            withContext(Dispatchers.IO) {
                val output = openFile() ?: throw IOException("The file can't be opened")
                // use { } closes both streams at the end, also after an error
                body.byteStream().use { input ->
                    // copyTo moves a few KB at a time, so a large file never fills the memory
                    output.use { input.copyTo(output) }
                }
            }
            UiState.Success(Unit)
        } catch (e: Exception) {
            ErrorParser.parse(e)
        }
    }
}
