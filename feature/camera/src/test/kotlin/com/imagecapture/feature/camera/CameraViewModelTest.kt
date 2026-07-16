package com.imagecapture.feature.camera

import androidx.camera.core.Preview
import androidx.lifecycle.LifecycleOwner
import app.cash.turbine.test
import com.imagecapture.core.model.CameraError
import com.imagecapture.core.model.CaptureResult
import com.imagecapture.core.model.CapturedImage
import com.imagecapture.core.model.LensFacing
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CameraViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val lifecycleOwner = mockk<LifecycleOwner>(relaxed = true)
    private val surfaceProvider = mockk<Preview.SurfaceProvider>(relaxed = true)

    private val successResult = CaptureResult.Success(
        CapturedImage(uri = "content://media/1", displayName = "IMG_1.jpg", timestampMillis = 1L),
    )

    private fun viewModel(result: CaptureResult = successResult): Pair<CameraViewModel, FakeCameraController> {
        val controller = FakeCameraController(result)
        return CameraViewModel(controller) to controller
    }

    @Test
    fun `initial state has back lens, hidden grid, and idle capture`() {
        val (vm, _) = viewModel()
        val state = vm.uiState.value
        assertEquals(LensFacing.BACK, state.lensFacing)
        assertFalse(state.isGridVisible)
        assertFalse(state.isCapturing)
        assertFalse(state.showShutterFlash)
    }

    @Test
    fun `toggleGrid flips grid visibility`() {
        val (vm, _) = viewModel()
        vm.toggleGrid()
        assertTrue(vm.uiState.value.isGridVisible)
        vm.toggleGrid()
        assertFalse(vm.uiState.value.isGridVisible)
    }

    @Test
    fun `toggleLens switches facing and rebinds with new lens`() = runTest(mainDispatcherRule.testDispatcher) {
        val (vm, controller) = viewModel()
        vm.toggleLens(lifecycleOwner, surfaceProvider)
        advanceUntilIdle()
        assertEquals(LensFacing.FRONT, vm.uiState.value.lensFacing)
        assertEquals(LensFacing.FRONT, controller.lastBoundLens)
        assertEquals(1, controller.bindCount)
    }

    @Test
    fun `bindCamera binds with current lens`() = runTest(mainDispatcherRule.testDispatcher) {
        val (vm, controller) = viewModel()
        vm.bindCamera(lifecycleOwner, surfaceProvider)
        advanceUntilIdle()
        assertEquals(1, controller.bindCount)
        assertEquals(LensFacing.BACK, controller.lastBoundLens)
    }

    @Test
    fun `capturePhoto sets capturing then clears and emits Saved feedback`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val (vm, controller) = viewModel(successResult)
            vm.feedback.test {
                vm.capturePhoto()
                assertTrue(vm.uiState.value.isCapturing)
                assertTrue(vm.uiState.value.showShutterFlash)

                advanceUntilIdle()

                val event = awaitItem()
                assertTrue(event is CaptureFeedback.Saved)
                assertEquals(1, controller.captureCount)
                assertFalse(vm.uiState.value.isCapturing)
                cancelAndConsumeRemainingEvents()
            }
        }

    @Test
    fun `capturePhoto emits Failed feedback on failure`() = runTest(mainDispatcherRule.testDispatcher) {
        val failure = CaptureResult.Failure(CameraError.STORAGE_ERROR, "disk full")
        val (vm, _) = viewModel(failure)
        vm.feedback.test {
            vm.capturePhoto()
            advanceUntilIdle()
            val event = awaitItem()
            assertTrue(event is CaptureFeedback.Failed)
            assertEquals(CameraError.STORAGE_ERROR, (event as CaptureFeedback.Failed).error)
            cancelAndConsumeRemainingEvents()
        }
        assertFalse(vm.uiState.value.isCapturing)
    }

    @Test
    fun `capturePhoto ignores re-entrant calls while capturing`() = runTest(mainDispatcherRule.testDispatcher) {
        val (vm, controller) = viewModel()
        vm.capturePhoto()
        vm.capturePhoto()
        advanceUntilIdle()
        assertEquals(1, controller.captureCount)
    }

    @Test
    fun `onShutterFlashShown clears the flash flag`() = runTest(mainDispatcherRule.testDispatcher) {
        val (vm, _) = viewModel()
        vm.capturePhoto()
        assertTrue(vm.uiState.value.showShutterFlash)
        vm.onShutterFlashShown()
        assertFalse(vm.uiState.value.showShutterFlash)
        advanceUntilIdle()
    }
}
