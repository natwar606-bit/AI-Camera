package com.imagecapture.feature.camera

import com.imagecapture.core.model.CameraError
import com.imagecapture.core.model.CapturedImage
import com.imagecapture.core.model.LensFacing

/**
 * Immutable UI state for the camera screen, observed by the composable layer.
 *
 * @property lensFacing Currently selected camera lens.
 * @property isGridVisible Whether the rule-of-thirds overlay is shown.
 * @property isCapturing Whether a capture is currently in flight (drives the shutter
 * loading indicator).
 * @property showShutterFlash Transient flag that triggers the shutter flash animation.
 */
data class CameraUiState(
    val lensFacing: LensFacing = LensFacing.BACK,
    val isGridVisible: Boolean = false,
    val isCapturing: Boolean = false,
    val showShutterFlash: Boolean = false,
)

/**
 * One-off feedback events emitted after a capture attempt.
 *
 * These are delivered via a [kotlinx.coroutines.flow.SharedFlow] rather than held in
 * [CameraUiState] so that they are consumed exactly once (e.g. a single toast) and are
 * not re-emitted on recomposition or configuration change.
 */
sealed interface CaptureFeedback {

    /** A photo was captured and saved successfully. */
    data class Saved(val image: CapturedImage) : CaptureFeedback

    /** The capture failed with the given [error] and optional [message]. */
    data class Failed(val error: CameraError, val message: String?) : CaptureFeedback
}
