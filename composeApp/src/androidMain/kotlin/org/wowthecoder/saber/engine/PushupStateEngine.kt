package org.wowthecoder.saber.engine

import org.wowthecoder.saber.pose.PoseFrame
import org.wowthecoder.saber.pose.PoseLandmarkPoint
import org.wowthecoder.saber.pose.PoseLandmarks

class PushupStateEngine {

    companion object {
        private const val DOWN_THRESHOLD = 90f
        private const val UP_THRESHOLD = 150f
        private const val EMA_ALPHA = 0.3f
        private const val MIN_VISIBILITY = 0.5f
        private const val MIN_FRAMES_BETWEEN_REPS = 10
    }

    private var phase = PushupPhase.IDLE
    private var repCount = 0
    private var smoothedElbowAngle = 180f
    private var smoothedBodyAngle = 180f
    private var framesSinceLastRep = MIN_FRAMES_BETWEEN_REPS

    fun processFrame(frame: PoseFrame): PushupEvent {
        framesSinceLastRep++

        val landmarks = frame.landmarks
        if (landmarks.size < 29) {
            return PushupEvent(repCount, phase, smoothedElbowAngle, smoothedBodyAngle, null)
        }

        // Pick the side with higher average visibility
        val leftAvgVis = avgVisibility(landmarks, listOf(
            PoseLandmarks.LEFT_SHOULDER, PoseLandmarks.LEFT_ELBOW,
            PoseLandmarks.LEFT_WRIST, PoseLandmarks.LEFT_HIP, PoseLandmarks.LEFT_ANKLE
        ))
        val rightAvgVis = avgVisibility(landmarks, listOf(
            PoseLandmarks.RIGHT_SHOULDER, PoseLandmarks.RIGHT_ELBOW,
            PoseLandmarks.RIGHT_WRIST, PoseLandmarks.RIGHT_HIP, PoseLandmarks.RIGHT_ANKLE
        ))

        val (shoulder, elbow, wrist, hip, ankle) = if (leftAvgVis >= rightAvgVis) {
            listOf(
                landmarks[PoseLandmarks.LEFT_SHOULDER],
                landmarks[PoseLandmarks.LEFT_ELBOW],
                landmarks[PoseLandmarks.LEFT_WRIST],
                landmarks[PoseLandmarks.LEFT_HIP],
                landmarks[PoseLandmarks.LEFT_ANKLE]
            )
        } else {
            listOf(
                landmarks[PoseLandmarks.RIGHT_SHOULDER],
                landmarks[PoseLandmarks.RIGHT_ELBOW],
                landmarks[PoseLandmarks.RIGHT_WRIST],
                landmarks[PoseLandmarks.RIGHT_HIP],
                landmarks[PoseLandmarks.RIGHT_ANKLE]
            )
        }

        // Require minimum visibility on critical landmarks
        if (shoulder.visibility < MIN_VISIBILITY || elbow.visibility < MIN_VISIBILITY || wrist.visibility < MIN_VISIBILITY) {
            return PushupEvent(repCount, phase, smoothedElbowAngle, smoothedBodyAngle, null)
        }

        val rawElbowAngle = AngleCalculator.calculateAngle(shoulder, elbow, wrist)
        val rawBodyAngle = AngleCalculator.calculateAngle(shoulder, hip, ankle)

        smoothedElbowAngle = AngleCalculator.ema(rawElbowAngle, smoothedElbowAngle, EMA_ALPHA)
        smoothedBodyAngle = AngleCalculator.ema(rawBodyAngle, smoothedBodyAngle, EMA_ALPHA)

        // State machine with hysteresis
        when (phase) {
            PushupPhase.IDLE -> {
                if (smoothedElbowAngle < DOWN_THRESHOLD) {
                    phase = PushupPhase.DOWN
                }
            }
            PushupPhase.DOWN -> {
                if (smoothedElbowAngle > UP_THRESHOLD && framesSinceLastRep >= MIN_FRAMES_BETWEEN_REPS) {
                    phase = PushupPhase.UP
                    repCount++
                    framesSinceLastRep = 0
                }
            }
            PushupPhase.UP -> {
                if (smoothedElbowAngle < DOWN_THRESHOLD) {
                    phase = PushupPhase.DOWN
                }
            }
        }

        val formWarning = if (hip.visibility >= MIN_VISIBILITY && ankle.visibility >= MIN_VISIBILITY) {
            FormAnalyzer.analyzeForm(smoothedBodyAngle)
        } else null

        return PushupEvent(repCount, phase, smoothedElbowAngle, smoothedBodyAngle, formWarning)
    }

    fun reset() {
        phase = PushupPhase.IDLE
        repCount = 0
        smoothedElbowAngle = 180f
        smoothedBodyAngle = 180f
        framesSinceLastRep = MIN_FRAMES_BETWEEN_REPS
    }

    private fun avgVisibility(landmarks: List<PoseLandmarkPoint>, indices: List<Int>): Float {
        return indices.map { landmarks[it].visibility }.average().toFloat()
    }
}
