package com.imagecapture.core.model

/**
 * Immutable description of a photo that was successfully persisted to device storage.
 *
 * @property uri String representation of the content/file URI where the JPEG was saved.
 * @property displayName Human readable file name of the saved image.
 * @property timestampMillis Epoch milliseconds at which the capture completed.
 */
data class CapturedImage(
    val uri: String,
    val displayName: String,
    val timestampMillis: Long,
)
