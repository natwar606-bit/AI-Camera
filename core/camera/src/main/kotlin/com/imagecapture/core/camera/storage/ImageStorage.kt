package com.imagecapture.core.camera.storage

import androidx.camera.core.ImageCapture

/**
 * Builds the destination for a captured JPEG.
 *
 * Abstracting storage keeps the capture pipeline agnostic of whether images land in the
 * shared [android.provider.MediaStore] (API 29+) or the app's scoped external media
 * directory (API 26-28).
 *
 * Thread-safety: implementations are stateless and safe to call from any thread.
 */
interface ImageStorage {

    /**
     * Creates [ImageCapture.OutputFileOptions] describing where the next photo should be
     * written, along with the resolved display name for user feedback.
     */
    fun newOutputOptions(): PendingOutput
}

/**
 * The output target for a capture together with metadata that the capture callback needs
 * to construct a domain result.
 *
 * @property options CameraX output options passed to `takePicture`.
 * @property displayName File name that will be assigned to the saved image.
 * @property fallbackUri For pre-API-29 file storage, the URI known ahead of time. Null
 * when the platform provides the saved URI in the capture callback.
 */
data class PendingOutput(
    val options: ImageCapture.OutputFileOptions,
    val displayName: String,
    val fallbackUri: String?,
)
