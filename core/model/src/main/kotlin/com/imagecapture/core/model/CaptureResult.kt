package com.imagecapture.core.model

/**
 * Result of an image capture request.
 *
 * Using an explicit sealed hierarchy (rather than throwing) keeps the capture pipeline
 * non-blocking and forces callers to handle both success and failure at the type level.
 */
sealed interface CaptureResult {

    /** The photo was captured and persisted successfully. */
    data class Success(val image: CapturedImage) : CaptureResult

    /**
     * The capture failed.
     *
     * @property error Domain classification of what went wrong.
     * @property message Optional human-readable detail for logging or UI display.
     */
    data class Failure(
        val error: CameraError,
        val message: String? = null,
    ) : CaptureResult
}
