package com.imagecapture.core.camera.internal

import androidx.camera.core.CameraSelector
import com.imagecapture.core.model.LensFacing

/** Maps the framework-agnostic [LensFacing] domain model to a CameraX [CameraSelector]. */
internal fun LensFacing.toCameraSelector(): CameraSelector = when (this) {
    LensFacing.BACK -> CameraSelector.DEFAULT_BACK_CAMERA
    LensFacing.FRONT -> CameraSelector.DEFAULT_FRONT_CAMERA
}
