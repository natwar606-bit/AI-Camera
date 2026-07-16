package com.imagecapture.feature.camera

import androidx.camera.core.Preview
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.imagecapture.core.camera.CameraController
import com.imagecapture.core.camera.log.CameraLogger
import com.imagecapture.core.model.CaptureResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Presentation-layer holder for the camera screen.
 *
 * Owns the observable [CameraUiState] and orchestrates the [CameraController]. Follows
 * Unidirectional Data Flow: the UI renders [uiState]/[feedback] and pushes user intent
 * through the public event functions; no UI framework types are stored beyond the scope
 * of a single call, so no [LifecycleOwner] or surface is retained across rebinds.
 *
 * Thread-safety: all public functions are main-safe. State updates use atomic
 * [MutableStateFlow.update] and heavy work runs inside [viewModelScope].
 */
@HiltViewModel
class CameraViewModel @Inject constructor(
    private val cameraController: CameraController,
) : ViewModel() {

    private val _uiState = MutableStateFlow(CameraUiState())

    /** Observable UI state for the camera screen. */
    val uiState: StateFlow<CameraUiState> = _uiState.asStateFlow()

    private val _feedback = MutableSharedFlow<CaptureFeedback>(extraBufferCapacity = 1)

    /** One-off capture result events (e.g. for showing a toast). */
    val feedback: SharedFlow<CaptureFeedback> = _feedback.asSharedFlow()

    /**
     * Binds the camera preview to [lifecycleOwner], rendering into [surfaceProvider] using
     * the currently selected lens. Called by the UI on first composition and whenever the
     * surface is (re)created.
     */
    fun bindCamera(lifecycleOwner: LifecycleOwner, surfaceProvider: Preview.SurfaceProvider) {
        viewModelScope.launch {
            cameraController.bindToLifecycle(
                lifecycleOwner = lifecycleOwner,
                surfaceProvider = surfaceProvider,
                lensFacing = _uiState.value.lensFacing,
            )
        }
    }

    /** Toggles between the front and back lens and rebinds the preview. */
    fun toggleLens(lifecycleOwner: LifecycleOwner, surfaceProvider: Preview.SurfaceProvider) {
        val newLens = _uiState.value.lensFacing.toggled()
        _uiState.update { it.copy(lensFacing = newLens) }
        viewModelScope.launch {
            cameraController.bindToLifecycle(
                lifecycleOwner = lifecycleOwner,
                surfaceProvider = surfaceProvider,
                lensFacing = newLens,
            )
        }
    }

    /** Toggles the rule-of-thirds grid overlay. */
    fun toggleGrid() {
        _uiState.update { it.copy(isGridVisible = !it.isGridVisible) }
    }

    /**
     * Captures a photo asynchronously. Sets the capturing flag and triggers the shutter
     * flash immediately, then emits a [CaptureFeedback] event when the result arrives.
     * Re-entrant calls while a capture is in flight are ignored.
     */
    fun capturePhoto() {
        if (_uiState.value.isCapturing) return
        _uiState.update { it.copy(isCapturing = true, showShutterFlash = true) }
        viewModelScope.launch {
            when (val result = cameraController.capture()) {
                is CaptureResult.Success -> {
                    CameraLogger.i(COMPONENT, "Capture succeeded: ${result.image.displayName}")
                    _feedback.emit(CaptureFeedback.Saved(result.image))
                }

                is CaptureResult.Failure -> {
                    CameraLogger.w(COMPONENT, "Capture failed: ${result.error} ${result.message}")
                    _feedback.emit(CaptureFeedback.Failed(result.error, result.message))
                }
            }
            _uiState.update { it.copy(isCapturing = false) }
        }
    }

    /** Clears the shutter flash flag once the UI has rendered the animation. */
    fun onShutterFlashShown() {
        _uiState.update { it.copy(showShutterFlash = false) }
    }

    override fun onCleared() {
        cameraController.unbind()
        super.onCleared()
    }

    private companion object {
        const val COMPONENT = "CameraViewModel"
    }
}
