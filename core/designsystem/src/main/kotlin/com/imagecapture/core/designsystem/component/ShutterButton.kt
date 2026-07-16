package com.imagecapture.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.imagecapture.core.designsystem.theme.ShutterRing
import com.imagecapture.core.designsystem.theme.ShutterWhite

/**
 * The primary camera shutter control.
 *
 * Renders the familiar concentric-ring shutter. When [isCapturing] is true the inner
 * disc is replaced with a progress indicator and clicks are ignored so that a capture
 * in progress cannot be re-triggered.
 *
 * @param onClick Invoked on the main thread when the user taps the shutter.
 * @param isCapturing Whether a capture is currently in flight.
 * @param enabled Whether the control accepts input.
 */
@Composable
fun ShutterButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isCapturing: Boolean = false,
    enabled: Boolean = true,
) {
    val clickable = enabled && !isCapturing
    Box(
        modifier = modifier
            .size(76.dp)
            .clip(CircleShape)
            .border(width = 4.dp, color = ShutterRing, shape = CircleShape)
            .clickable(
                enabled = clickable,
                role = Role.Button,
                onClickLabel = "Capture photo",
                onClick = onClick,
            )
            .padding(6.dp)
            .semantics { contentDescription = "Capture photo" },
        contentAlignment = Alignment.Center,
    ) {
        if (isCapturing) {
            CircularProgressIndicator(
                modifier = Modifier.size(40.dp),
                color = ShutterWhite,
                strokeWidth = 4.dp,
            )
        } else {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(if (clickable) ShutterWhite else Color.Gray),
            )
        }
    }
}
