package com.imagecapture.feature.camera.permission

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat

/**
 * Reactive holder describing the state of the runtime camera permission.
 *
 * @property isGranted Whether the CAMERA permission is currently granted.
 * @property hasRequested Whether a permission request has been dispatched at least once
 * during this composition's lifetime; used to distinguish "not yet asked" from "denied".
 * @property requestPermission Launches the system permission dialog.
 */
class CameraPermissionState internal constructor(
    isGrantedState: State<Boolean>,
    hasRequestedState: State<Boolean>,
    val requestPermission: () -> Unit,
) {
    val isGranted: Boolean by isGrantedState
    val hasRequested: Boolean by hasRequestedState
}

/**
 * Remembers a [CameraPermissionState] wired to the Activity Result APIs.
 *
 * The granted flag is re-evaluated whenever the permission dialog returns, giving the UI
 * a reactive signal it can observe to switch between the rationale screen and the camera.
 */
@Composable
fun rememberCameraPermissionState(): CameraPermissionState {
    val context = LocalContext.current
    val isGranted = remember { mutableStateOf(context.hasCameraPermission()) }
    val hasRequested = remember { mutableStateOf(false) }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        isGranted.value = granted
    }

    return remember {
        CameraPermissionState(
            isGrantedState = isGranted,
            hasRequestedState = hasRequested,
            requestPermission = {
                hasRequested.value = true
                launcher.launch(Manifest.permission.CAMERA)
            },
        )
    }
}

/** Returns true when the CAMERA runtime permission is currently granted. */
fun Context.hasCameraPermission(): Boolean =
    ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) ==
        PackageManager.PERMISSION_GRANTED
