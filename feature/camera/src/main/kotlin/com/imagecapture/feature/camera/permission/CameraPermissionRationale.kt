package com.imagecapture.feature.camera.permission

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

/**
 * Full-screen rationale shown when the camera permission has not been granted.
 *
 * Before the first request it offers a "Grant permission" action that triggers the system
 * dialog. After a denial ([permanentlyDenied] true) it instead deep-links the user to the
 * app's system settings page, since the dialog will no longer appear.
 *
 * @param permanentlyDenied Whether the permission appears to be denied (a request has
 * already been made and the permission is still not granted).
 * @param onRequestPermission Invoked to launch the runtime permission dialog.
 */
@Composable
fun CameraPermissionRationale(
    permanentlyDenied: Boolean,
    onRequestPermission: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = Icons.Filled.PhotoCamera,
            contentDescription = null,
            modifier = Modifier.padding(bottom = 16.dp),
        )
        Text(
            text = "Camera access needed",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
            text = if (permanentlyDenied) {
                "Camera permission is required to take photos. Enable it from system settings to continue."
            } else {
                "We use the camera to let you take photos. Please grant camera permission to continue."
            },
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(vertical = 16.dp),
        )
        Button(
            onClick = {
                if (permanentlyDenied) {
                    context.startActivity(
                        Intent(
                            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                            Uri.fromParts("package", context.packageName, null),
                        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                    )
                } else {
                    onRequestPermission()
                }
            },
        ) {
            Text(text = if (permanentlyDenied) "Open settings" else "Grant permission")
        }
    }
}
