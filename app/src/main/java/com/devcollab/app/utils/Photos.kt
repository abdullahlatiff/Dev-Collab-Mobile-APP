// Makes a photo from the gallery small enough to upload.
package com.devcollab.app.utils

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import coil3.SingletonImageLoader
import coil3.request.ImageRequest
import coil3.request.SuccessResult
import coil3.request.allowHardware
import coil3.size.Precision
import coil3.toBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream

// The website uses the same size
private const val LONGEST_SIDE = 1600
private const val JPEG_QUALITY = 85

// Returns the photo as a small JPEG, or null if it can't be read.
// Coil opens every format the phone knows, turns the photo the right way up and shrinks it.
suspend fun shrinkPhoto(context: Context, photo: Uri): ByteArray? {
    val request = ImageRequest.Builder(context)
        .data(photo)
        .size(LONGEST_SIDE)
        // INEXACT: smaller photos keep their own size
        .precision(Precision.INEXACT)
        // A "hardware" bitmap lives in the graphics chip, and we need to read this one
        .allowHardware(false)
        .build()
    val result = SingletonImageLoader.get(context).execute(request)
    if (result !is SuccessResult) return null

    // Making the JPEG is slow work, so it runs outside the main thread
    return withContext(Dispatchers.Default) {
        val output = ByteArrayOutputStream()
        result.image.toBitmap().compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, output)
        output.toByteArray()
    }
}
