package com.imagecapture.core.camera.storage

import android.content.ContentValues
import android.content.Context
import android.os.Build
import android.provider.MediaStore
import androidx.camera.core.ImageCapture
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

/**
 * [ImageStorage] backed by [MediaStore] on API 29+ and by the app's scoped external
 * media directory on older releases.
 *
 * Images are written under the shared `Pictures/ImageCapture` collection so they are
 * visible in the device gallery on modern Android versions.
 *
 * Thread-safety: stateless; safe to call from any thread.
 */
@Singleton
class MediaStoreImageStorage @Inject constructor(
    @ApplicationContext private val context: Context,
) : ImageStorage {

    override fun newOutputOptions(): PendingOutput {
        val displayName = "IMG_${timestamp()}.jpg"
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            mediaStoreOutput(displayName)
        } else {
            fileOutput(displayName)
        }
    }

    private fun mediaStoreOutput(displayName: String): PendingOutput {
        val values = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, displayName)
            put(MediaStore.MediaColumns.MIME_TYPE, JPEG_MIME_TYPE)
            put(MediaStore.MediaColumns.RELATIVE_PATH, "${android.os.Environment.DIRECTORY_PICTURES}/$ALBUM")
        }
        val options = ImageCapture.OutputFileOptions.Builder(
            context.contentResolver,
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            values,
        ).build()
        return PendingOutput(options = options, displayName = displayName, fallbackUri = null)
    }

    private fun fileOutput(displayName: String): PendingOutput {
        val directory = File(context.getExternalFilesDir(null), ALBUM).apply { mkdirs() }
        val file = File(directory, displayName)
        val options = ImageCapture.OutputFileOptions.Builder(file).build()
        return PendingOutput(
            options = options,
            displayName = displayName,
            fallbackUri = file.toURI().toString(),
        )
    }

    private fun timestamp(): String =
        SimpleDateFormat(FILE_NAME_PATTERN, Locale.US).format(System.currentTimeMillis())

    private companion object {
        const val ALBUM = "ImageCapture"
        const val JPEG_MIME_TYPE = "image/jpeg"
        const val FILE_NAME_PATTERN = "yyyyMMdd_HHmmss_SSS"
    }
}
