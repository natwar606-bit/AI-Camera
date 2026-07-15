package com.imagecapture.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.imagecapture.core.designsystem.theme.CameraOnDark

/**
 * A circular, semi-transparent icon control used for secondary camera actions such as
 * switching the lens or toggling the grid overlay.
 *
 * @param icon The vector icon to display.
 * @param contentDescription Accessibility description of the action.
 * @param onClick Invoked on the main thread when tapped.
 * @param selected When true the control is rendered with an accented background to
 * communicate an active/toggled state.
 */
@Composable
fun CameraControlButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
) {
    val background = if (selected) {
        Color.White.copy(alpha = 0.30f)
    } else {
        Color.Black.copy(alpha = 0.35f)
    }
    IconButton(
        onClick = onClick,
        modifier = modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(background),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = CameraOnDark,
        )
    }
}
