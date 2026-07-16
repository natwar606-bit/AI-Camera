package com.imagecapture.feature.camera

import androidx.camera.view.PreviewView
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView

/**
 * Renders the CameraX [PreviewView] inside Compose via [AndroidView].
 *
 * The [PreviewView] instance is remembered across recompositions so its surface is stable,
 * and [onPreviewReady] is invoked once with that instance so the caller can obtain the
 * [androidx.camera.core.Preview.SurfaceProvider] for binding. Using
 * [PreviewView.ScaleType.FILL_CENTER] fills the viewport while preserving the sensor
 * aspect ratio.
 */
@Composable
fun CameraPreview(
    onPreviewReady: (PreviewView) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val previewView = remember {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
        }
    }
    AndroidView(
        modifier = modifier,
        factory = {
            onPreviewReady(previewView)
            previewView
        },
    )
}
