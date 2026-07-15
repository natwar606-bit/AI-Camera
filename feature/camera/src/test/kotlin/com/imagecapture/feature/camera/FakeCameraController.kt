package com.imagecapture.feature.camera

import androidx.camera.core.Preview
import androidx.lifecycle.LifecycleOwner
import com.imagecapture.core.camera.CameraController
import com.imagecapture.core.model.CaptureResult
import com.imagecapture.core.model.LensFacing

/**
 * Test double for [CameraController] that records interactions and returns a configurable
 * [CaptureResult] without touching any Android/CameraX framework code.
 */
class FakeCameraController(
    var captureResult: CaptureResult,
) : CameraController {

    var bindCount: Int = 0
        private set
    var lastBoundLens: LensFacing? = null
        private set
    var captureCount: Int = 0
        private set
    var unbindCount: Int = 0
        private set

    override suspend fun bindToLifecycle(
        lifecycleOwner: LifecycleOwner,
        surfaceProvider: Preview.SurfaceProvider,
        lensFacing: LensFacing,
    ): Result<Unit> {
        bindCount++
        lastBoundLens = lensFacing
        return Result.success(Unit)
    }

    override suspend fun capture(): CaptureResult {
        captureCount++
        return captureResult
    }

    override fun unbind() {
        unbindCount++
    }
}
