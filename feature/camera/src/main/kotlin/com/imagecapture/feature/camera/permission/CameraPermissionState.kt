package com.imagecapture.feature.camera.permission

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner

/**
 * Reactive holder describing the state of the runtime camera permission.
 *
 * @property isGranted Whether the CAMERA permission is currently granted.
 * @property hasRequested Whether a permission request has been dispatched at least once.
 * @property shouldShowRationale Whether the system indicates a rationale should be shown
 * (i.e. the user denied once but the permission can still be requested again). When this
 * is false after a request, the permission is effectively "don't ask again" and the user
 * must enable it from system settings.
 * @property requestPermission Launches the system permission dialog.
 */
class CameraPermissionState internal constructor(
    isGrantedState: State<Boolean>,
    hasRequestedState: State<Boolean>,
    shouldShowRationaleState: State<Boolean>,
    val requestPermission: () -> Unit,
) {
    val isGranted: Boolean by isGrantedState
    val hasRequested: Boolean by hasRequestedState
    val shouldShowRationale: Boolean by shouldShowRationaleState

    /** True when the permission was denied and can no longer be requested via the dialog. */
    val isPermanentlyDenied: Boolean
        get() = hasRequested && !isGranted && !shouldShowRationale
}

/**
 * Remembers a [CameraPermissionState] wired to the Activity Result APIs.
 *
 * The granted flag is re-evaluated when the permission dialog returns and again on every
 * `ON_RESUME`, so returning from the system settings screen (or a background permission
 * revocation) updates the UI without any manual refresh.
 */
@Composable
fun rememberCameraPermissionState(): CameraPermissionState {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val activity = remember(context) { context.findActivity() }

    val isGranted = remember { mutableStateOf(context.hasCameraPermission()) }
    val hasRequested = remember { mutableStateOf(false) }
    val shouldShowRationale = remember {
        mutableStateOf(activity?.let { ActivityCompat.shouldShowRequestPermissionRationale(it, Manifest.permission.CAMERA) } ?: false)
    }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        isGranted.value = granted
        shouldShowRationale.value =
            activity?.let { ActivityCompat.shouldShowRequestPermissionRationale(it, Manifest.permission.CAMERA) } ?: false
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                isGranted.value = context.hasCameraPermission()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    return remember {
        CameraPermissionState(
            isGrantedState = isGranted,
            hasRequestedState = hasRequested,
            shouldShowRationaleState = shouldShowRationale,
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

/** Walks the [ContextWrapper] chain to locate the hosting [Activity], if any. */
private fun Context.findActivity(): Activity? {
    var current: Context? = this
    while (current is ContextWrapper) {
        if (current is Activity) return current
        current = current.baseContext
    }
    return null
}
