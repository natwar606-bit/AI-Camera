package com.imagecapture.feature.camera

import android.widget.Toast
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.GridOff
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.imagecapture.core.designsystem.component.CameraControlButton
import com.imagecapture.core.designsystem.component.RuleOfThirdsGrid
import com.imagecapture.core.designsystem.component.ShutterButton
import com.imagecapture.feature.camera.permission.CameraPermissionRationale
import com.imagecapture.feature.camera.permission.rememberCameraPermissionState

/**
 * Stateful entry point for the camera feature.
 *
 * Manages the runtime permission gate and delegates rendering of the granted state to
 * [CameraContent]. One-off [CaptureFeedback] events are surfaced as toasts.
 */
@Composable
fun CameraScreen(
    modifier: Modifier = Modifier,
    viewModel: CameraViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val permissionState = rememberCameraPermissionState()

    LaunchedEffect(Unit) {
        if (!permissionState.isGranted) {
            permissionState.requestPermission()
        }
    }

    LaunchedEffect(Unit) {
        viewModel.feedback.collect { feedback ->
            val message = when (feedback) {
                is CaptureFeedback.Saved -> "Photo saved: ${feedback.image.displayName}"
                is CaptureFeedback.Failed -> "Capture failed: ${feedback.error}"
            }
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
        }
    }

    if (permissionState.isGranted) {
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()
        CameraContent(
            uiState = uiState,
            onBindPreview = viewModel::bindCamera,
            onToggleLens = viewModel::toggleLens,
            onToggleGrid = viewModel::toggleGrid,
            onCapture = viewModel::capturePhoto,
            onShutterFlashShown = viewModel::onShutterFlashShown,
            modifier = modifier,
        )
    } else {
        CameraPermissionRationale(
            permanentlyDenied = permissionState.isPermanentlyDenied,
            onRequestPermission = permissionState.requestPermission,
            modifier = modifier,
        )
    }
}

/**
 * Stateless camera UI: preview viewport, grid overlay, shutter flash and controls.
 *
 * All state is hoisted; callbacks report user intent upward following UDF.
 */
@Composable
internal fun CameraContent(
    uiState: CameraUiState,
    onBindPreview: (androidx.lifecycle.LifecycleOwner, androidx.camera.core.Preview.SurfaceProvider) -> Unit,
    onToggleLens: (androidx.lifecycle.LifecycleOwner, androidx.camera.core.Preview.SurfaceProvider) -> Unit,
    onToggleGrid: () -> Unit,
    onCapture: () -> Unit,
    onShutterFlashShown: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    var previewView by remember { mutableStateOf<PreviewView?>(null) }

    Box(modifier = modifier.fillMaxSize().background(Color.Black)) {
        CameraPreview(
            modifier = Modifier.fillMaxSize(),
            onPreviewReady = { view ->
                previewView = view
                onBindPreview(lifecycleOwner, view.surfaceProvider)
            },
        )

        if (uiState.isGridVisible) {
            RuleOfThirdsGrid(modifier = Modifier.fillMaxSize())
        }

        ShutterFlashOverlay(
            visible = uiState.showShutterFlash,
            onFlashShown = onShutterFlashShown,
        )

        CameraControlButton(
            icon = if (uiState.isGridVisible) Icons.Filled.GridOn else Icons.Filled.GridOff,
            contentDescription = "Toggle grid overlay",
            onClick = onToggleGrid,
            selected = uiState.isGridVisible,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(16.dp),
        )

        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 32.dp, vertical = 40.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            // Spacer to keep the shutter centered opposite the switch button.
            Box(modifier = Modifier.size(48.dp))

            ShutterButton(
                onClick = onCapture,
                isCapturing = uiState.isCapturing,
            )

            CameraControlButton(
                icon = Icons.Filled.Cameraswitch,
                contentDescription = "Switch camera",
                onClick = {
                    previewView?.let { onToggleLens(lifecycleOwner, it.surfaceProvider) }
                },
            )
        }
    }
}

@Composable
private fun ShutterFlashOverlay(
    visible: Boolean,
    onFlashShown: () -> Unit,
) {
    val alpha by animateFloatAsState(
        targetValue = if (visible) 0.8f else 0f,
        animationSpec = tween(durationMillis = 120),
        label = "shutterFlashAlpha",
    )
    if (visible) {
        LaunchedEffect(Unit) { onFlashShown() }
    }
    if (alpha > 0f) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White.copy(alpha = alpha)),
        )
    }
}
