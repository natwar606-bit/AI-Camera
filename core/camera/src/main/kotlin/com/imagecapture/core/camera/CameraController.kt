package com.imagecapture.core.camera

import androidx.camera.core.Preview
import androidx.lifecycle.LifecycleOwner
import com.imagecapture.core.model.CaptureResult
import com.imagecapture.core.model.LensFacing

/**
 * Abstraction over the CameraX pipeline.
 *
 * The interface lives in the core module so that presentation code depends only on this
 * contract and never directly on CameraX types, keeping the feature layer testable and
 * decoupled from the camera infrastructure.
 *
 * Thread-safety: implementations must be safe to call from the main thread. Binding and
 * capture perform their heavy work off the main thread and marshal results back.
 */
interface CameraController {

    /**
     * Binds the [Preview] (and [androidx.camera.core.ImageCapture]) use cases to the
     * given [lifecycleOwner], rendering frames into [surfaceProvider].
     *
     * Any previously bound use cases are unbound first, making this safe to call again
     * when the lens facing changes or the surface is recreated after a configuration
     * change. Must be invoked from the main thread.
     *
     * @return [Result.success] when binding succeeded, otherwise [Result.failure] with
     * the originating exception.
     */
    suspend fun bindToLifecycle(
        lifecycleOwner: LifecycleOwner,
        surfaceProvider: Preview.SurfaceProvider,
        lensFacing: LensFacing,
    ): Result<Unit>

    /**
     * Captures a single still image and persists it to device storage.
     *
     * The call suspends until the JPEG has been written or the attempt fails. It never
     * throws for expected camera/storage failures; those are returned as
     * [CaptureResult.Failure].
     */
    suspend fun capture(): CaptureResult

    /**
     * Releases all bound use cases. Should be called when the camera screen is torn down
     * to avoid holding the hardware. Safe to call multiple times.
     */
    fun unbind()
}
