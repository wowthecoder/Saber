package org.wowthecoder.saber.pose

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Matrix
import androidx.camera.core.ImageProxy
import com.google.mediapipe.framework.image.BitmapImageBuilder
import com.google.mediapipe.tasks.core.BaseOptions
import com.google.mediapipe.tasks.core.Delegate
import com.google.mediapipe.tasks.vision.core.RunningMode
import com.google.mediapipe.tasks.vision.poselandmarker.PoseLandmarker
import com.google.mediapipe.tasks.vision.poselandmarker.PoseLandmarkerResult

class PoseLandmarkerHelper(
    private val context: Context,
    private val onResult: (PoseFrame) -> Unit,
    private val onError: (String) -> Unit
) {
    private var poseLandmarker: PoseLandmarker? = null

    fun setup() {
        try {
            val baseOptions = BaseOptions.builder()
                .setModelAssetPath("pose_landmarker_lite.task")
                .setDelegate(Delegate.CPU)
                .build()

            val options = PoseLandmarker.PoseLandmarkerOptions.builder()
                .setBaseOptions(baseOptions)
                .setRunningMode(RunningMode.LIVE_STREAM)
                .setNumPoses(1)
                .setMinPoseDetectionConfidence(0.5f)
                .setMinPosePresenceConfidence(0.5f)
                .setMinTrackingConfidence(0.5f)
                .setResultListener { result: PoseLandmarkerResult, _ ->
                    val poseFrame = result.toPoseFrame()
                    if (poseFrame != null) onResult(poseFrame)
                }
                .setErrorListener { error ->
                    onError(error.message ?: "Unknown MediaPipe error")
                }
                .build()

            poseLandmarker = PoseLandmarker.createFromOptions(context, options)
        } catch (e: Exception) {
            onError("Failed to initialize PoseLandmarker: ${e.message}")
        }
    }

    fun detectAsync(imageProxy: ImageProxy) {
        val bitmap = imageProxy.toBitmap().rotateBitmap(imageProxy.imageInfo.rotationDegrees.toFloat())
        val mpImage = BitmapImageBuilder(bitmap).build()
        poseLandmarker?.detectAsync(mpImage, imageProxy.imageInfo.timestamp)
        imageProxy.close()
    }

    fun close() {
        poseLandmarker?.close()
        poseLandmarker = null
    }

    private fun PoseLandmarkerResult.toPoseFrame(): PoseFrame? {
        val poseLandmarks = landmarks().firstOrNull() ?: return null
        val points = poseLandmarks.map { lm ->
            PoseLandmarkPoint(
                x = lm.x(),
                y = lm.y(),
                z = lm.z(),
                visibility = lm.visibility().orElse(0f)
            )
        }
        return PoseFrame(landmarks = points, timestampMs = System.currentTimeMillis())
    }

    private fun Bitmap.rotateBitmap(rotationDegrees: Float): Bitmap {
        if (rotationDegrees == 0f) return this
        val matrix = Matrix().apply { postRotate(rotationDegrees) }
        return Bitmap.createBitmap(this, 0, 0, width, height, matrix, true)
    }
}
