package org.wowthecoder.saber

import org.wowthecoder.saber.engine.PushupPhase
import org.wowthecoder.saber.engine.PushupStateEngine
import org.wowthecoder.saber.pose.PoseFrame
import org.wowthecoder.saber.pose.PoseLandmarkPoint
import kotlin.test.Test
import kotlin.test.assertEquals

class PushupStateEngineTest {

    // Creates a pose frame where the elbow angle will read as approximately the given value.
    // Uses a simple side-view geometry: shoulder at top-left, elbow below, wrist extends at angle.
    private fun makeFrame(elbowAngleDeg: Float, visibility: Float = 1f): PoseFrame {
        // Fixed positions: shoulder at (0,0), elbow at (0,1)
        // Wrist position derived to produce the target angle
        val radians = Math.toRadians(elbowAngleDeg.toDouble())
        val wristX = Math.sin(radians).toFloat()
        val wristY = (1.0 + Math.cos(radians)).toFloat()

        // We need 29+ landmarks; fill most with dummy values, set key ones
        val landmarks = MutableList(33) { PoseLandmarkPoint(0.5f, 0.5f, 0f, visibility) }

        // Left side landmarks (indices 11,13,15,23,25,27) — shoulder, elbow, wrist, hip, knee, ankle
        landmarks[11] = PoseLandmarkPoint(0f, 0f, 0f, visibility)        // shoulder
        landmarks[13] = PoseLandmarkPoint(0f, 1f, 0f, visibility)        // elbow
        landmarks[15] = PoseLandmarkPoint(wristX, wristY, 0f, visibility) // wrist
        landmarks[23] = PoseLandmarkPoint(0.3f, 0.5f, 0f, visibility)   // hip (straight-ish)
        landmarks[25] = PoseLandmarkPoint(0.5f, 0.8f, 0f, visibility)   // knee
        landmarks[27] = PoseLandmarkPoint(0.7f, 1.0f, 0f, visibility)   // ankle

        return PoseFrame(landmarks = landmarks, timestampMs = System.currentTimeMillis())
    }

    @Test
    fun startsWithZeroReps() {
        val engine = PushupStateEngine()
        val event = engine.processFrame(makeFrame(180f))
        assertEquals(0, event.repCount)
        assertEquals(PushupPhase.IDLE, event.phase)
    }

    @Test
    fun fullRepCycleCountsOne() {
        val engine = PushupStateEngine()

        // Start at top (arms extended)
        repeat(10) { engine.processFrame(makeFrame(170f)) }
        // Go down (below 90 threshold)
        repeat(15) { engine.processFrame(makeFrame(70f)) }
        // Come back up (above 150 threshold) — need 10+ frames since last rep
        var event = engine.processFrame(makeFrame(170f))
        repeat(15) { event = engine.processFrame(makeFrame(170f)) }

        assertEquals(1, event.repCount)
    }

    @Test
    fun jitterInDeadZoneNoFalseCount() {
        val engine = PushupStateEngine()

        // Drive into DOWN state
        repeat(15) { engine.processFrame(makeFrame(70f)) }

        // Jitter around 120 degrees (dead zone between 90 and 150) — should not count
        repeat(20) { i ->
            val jitterAngle = if (i % 2 == 0) 100f else 130f
            engine.processFrame(makeFrame(jitterAngle))
        }

        val event = engine.processFrame(makeFrame(100f))
        assertEquals(0, event.repCount)
    }

    @Test
    fun twoFullReps() {
        val engine = PushupStateEngine()

        fun doRep() {
            repeat(15) { engine.processFrame(makeFrame(70f)) }   // down
            repeat(15) { engine.processFrame(makeFrame(170f)) }  // up
        }

        // First rep
        doRep()
        // Second rep
        doRep()

        val event = engine.processFrame(makeFrame(170f))
        assertEquals(2, event.repCount)
    }

    @Test
    fun resetClearsCount() {
        val engine = PushupStateEngine()
        repeat(15) { engine.processFrame(makeFrame(70f)) }
        repeat(15) { engine.processFrame(makeFrame(170f)) }

        engine.reset()

        val event = engine.processFrame(makeFrame(180f))
        assertEquals(0, event.repCount)
        assertEquals(PushupPhase.IDLE, event.phase)
    }

    @Test
    fun lowVisibilityLandmarksIgnored() {
        val engine = PushupStateEngine()
        // Frames with low-visibility landmarks should return current state without crashing
        val event = engine.processFrame(makeFrame(70f, visibility = 0.1f))
        assertEquals(0, event.repCount)
        assertEquals(PushupPhase.IDLE, event.phase)
    }
}
