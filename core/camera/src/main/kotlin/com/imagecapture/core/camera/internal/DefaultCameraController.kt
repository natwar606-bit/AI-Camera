package com.imagecapture.core.camera.internal

import android.content.Context
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import com.imagecapture.core.camera.CameraController
import com.imagecapture.core.camera.di.IoDispatcher
import com.imagecapture.core.camera.di.MainDispatcher
import com.imagecapture.core.camera.log.CameraLogger
import com.imagecapture.core.camera.storage.ImageStorage
import com.imagecapture.core.model.CameraError
import com.imagecapture.core.model.CaptureResult
import com.imagecapture.core.model.CapturedImage
import com.imagecapture.core.model.LensFacing
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume

/**
 * CameraX-backed implementation of [CameraController].
 *
 * A single [Preview] and [ImageCapture] use case are retained across rebinds so that
 * switching lenses only rebinds to the new [androidx.camera.core.CameraSelector] rather
 * than recreating use cases. All CameraX interaction that touches use-case binding runs
 * on the main dispatcher, as required by the library.
 *
 * Thread-safety: public methods may be called from the main thread. [capture] is a
 * suspend function whose completion is delivered on the caller's context.
 */
@Singleton
internal class DefaultCameraController @Inject constructor(
    @ApplicationContext private val context: Context,
    private val imageStorage: ImageStorage,
    @MainDispatcher private val mainDispatcher: CoroutineDispatcher,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : CameraController {

    private val preview: Preview = Preview.Builder().build()
    private val imageCapture: ImageCapture = ImageCapture.Builder()
        .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
        .build()

    private var cameraProvider: ProcessCameraProvider? = null

    override suspend fun bindToLifecycle(
        lifecycleOwner: LifecycleOwner,
        surfaceProvider: Preview.SurfaceProvider,
        lensFacing: LensFacing,
    ): Result<Unit> = withContext(mainDispatcher) {
        runCatching {
            val provider = awaitCameraProvider()
            provider.unbindAll()
            preview.setSurfaceProvider(surfaceProvider)
            provider.bindToLifecycle(
                lifecycleOwner,
                lensFacing.toCameraSelector(),
                preview,
                imageCapture,
            )
            CameraLogger.i(COMPONENT, "Bound camera use cases for lens=$lensFacing")
        }.onFailure { throwable ->
            CameraLogger.e(COMPONENT, "Failed to bind camera use cases", throwable)
        }
    }

    override suspend fun capture(): CaptureResult {
        val pending = withContext(ioDispatcher) { imageStorage.newOutputOptions() }
        return suspendCancellableCoroutine { continuation ->
            imageCapture.takePicture(
                pending.options,
                ContextCompat.getMainExecutor(context),
                object : ImageCapture.OnImageSavedCallback {
                    override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                        val uri = outputFileResults.savedUri?.toString() ?: pending.fallbackUri.orEmpty()
                        CameraLogger.i(COMPONENT, "Image saved: $uri")
                        continuation.resume(
                            CaptureResult.Success(
                                CapturedImage(
                                    uri = uri,
                                    displayName = pending.displayName,
                                    timestampMillis = System.currentTimeMillis(),
                                ),
                            ),
                        )
                    }

                    override fun onError(exception: ImageCaptureException) {
                        CameraLogger.e(COMPONENT, "Capture failed", exception)
                        continuation.resume(
                            CaptureResult.Failure(
                                error = exception.toCameraError(),
                                message = exception.message,
                            ),
                        )
                    }
                },
            )
        }
    }

    override fun unbind() {
        cameraProvider?.unbindAll()
        // Release the surface provider so a Singleton controller never retains a
        // destroyed PreviewView (and its Activity context) after the screen is gone.
        preview.setSurfaceProvider(null)
        CameraLogger.d(COMPONENT, "Unbound all camera use cases")
    }

    private suspend fun awaitCameraProvider(): ProcessCameraProvider {
        cameraProvider?.let { return it }
        return suspendCancellableCoroutine { continuation ->
            val future = ProcessCameraProvider.getInstance(context)
            future.addListener(
                {
                    runCatching { future.get() }
                        .onSuccess { provider ->
                            cameraProvider = provider
                            continuation.resume(provider)
                        }
                        .onFailure { continuation.cancel(it) }
                },
                ContextCompat.getMainExecutor(context),
            )
        }
    }

    private fun ImageCaptureException.toCameraError(): CameraError = when (imageCaptureError) {
        ImageCapture.ERROR_FILE_IO -> CameraError.STORAGE_ERROR
        ImageCapture.ERROR_CAMERA_CLOSED -> CameraError.HARDWARE_UNAVAILABLE
        ImageCapture.ERROR_INVALID_CAMERA -> CameraError.HARDWARE_UNAVAILABLE
        else -> CameraError.UNKNOWN
    }

    private companion object {
        const val COMPONENT = "DefaultCameraController"
    }
}
