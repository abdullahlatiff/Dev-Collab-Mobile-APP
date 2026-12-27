// Sends a file from the phone straight to the server, piece by piece.
// Project files can be 25 MB, and loading them into memory first could crash the app.
package com.devcollab.app.network

import android.content.ContentResolver
import android.net.Uri
import okhttp3.MediaType
import okhttp3.RequestBody
import okio.BufferedSink
import okio.source
import java.io.IOException

class UriRequestBody(
    private val resolver: ContentResolver,
    private val file: Uri,
    private val type: MediaType
) : RequestBody() {

    override fun contentType(): MediaType = type

    // OkHttp calls this when it is ready to send
    override fun writeTo(sink: BufferedSink) {
        val input = resolver.openInputStream(file) ?: throw IOException("Can't open the file")
        // use {} closes the file afterwards, also when something fails
        input.source().use { source -> sink.writeAll(source) }
    }
}
