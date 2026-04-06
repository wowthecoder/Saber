package org.wowthecoder.saber.ui.workout

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import org.wowthecoder.saber.pose.PoseLandmarkPoint

// Standard MediaPipe pose skeleton connections
private val POSE_CONNECTIONS = listOf(
    // Torso
    11 to 12, 11 to 23, 12 to 24, 23 to 24,
    // Left arm
    11 to 13, 13 to 15,
    // Right arm
    12 to 14, 14 to 16,
    // Left leg
    23 to 25, 25 to 27,
    // Right leg
    24 to 26, 26 to 28,
    // Face connections (simplified)
    0 to 1, 1 to 2, 2 to 3, 3 to 7, 0 to 4, 4 to 5, 5 to 6, 6 to 8
)

@Composable
fun PoseOverlay(
    landmarks: List<PoseLandmarkPoint>,
    hasFormWarning: Boolean,
    modifier: Modifier = Modifier
) {
    if (landmarks.isEmpty()) return

    val jointColor = if (hasFormWarning) Color(0xFFFF5722) else Color(0xFF00E676)
    val boneColor = if (hasFormWarning) Color(0xFFFF8A65) else Color(0xFF69F0AE)

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Draw connections
        for ((startIdx, endIdx) in POSE_CONNECTIONS) {
            if (startIdx >= landmarks.size || endIdx >= landmarks.size) continue
            val start = landmarks[startIdx]
            val end = landmarks[endIdx]
            if (start.visibility < 0.3f || end.visibility < 0.3f) continue

            drawLine(
                color = boneColor.copy(alpha = 0.8f),
                start = Offset(start.x * w, start.y * h),
                end = Offset(end.x * w, end.y * h),
                strokeWidth = 4f,
                cap = StrokeCap.Round
            )
        }

        // Draw landmark dots
        for (landmark in landmarks) {
            if (landmark.visibility < 0.3f) continue
            drawCircle(
                color = jointColor,
                radius = 8f,
                center = Offset(landmark.x * w, landmark.y * h)
            )
        }
    }
}
