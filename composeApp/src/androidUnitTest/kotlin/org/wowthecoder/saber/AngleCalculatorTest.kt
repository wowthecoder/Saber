package org.wowthecoder.saber

import org.wowthecoder.saber.engine.AngleCalculator
import org.wowthecoder.saber.pose.PoseLandmarkPoint
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class AngleCalculatorTest {

    private fun point(x: Float, y: Float) = PoseLandmarkPoint(x, y, 0f, 1f)

    @Test
    fun rightAngle() {
        // A above B, C to the right of B — 90 degree angle at B
        val a = point(0f, 0f)
        val b = point(0f, 1f)
        val c = point(1f, 1f)
        val angle = AngleCalculator.calculateAngle(a, b, c)
        assertEquals(90f, angle, 1f)
    }

    @Test
    fun straightLine() {
        // A-B-C collinear → 180 degrees
        val a = point(0f, 0f)
        val b = point(1f, 0f)
        val c = point(2f, 0f)
        val angle = AngleCalculator.calculateAngle(a, b, c)
        assertEquals(180f, angle, 1f)
    }

    @Test
    fun fortyFiveDegrees() {
        val a = point(0f, 1f)
        val b = point(0f, 0f)
        val c = point(1f, 1f)
        val angle = AngleCalculator.calculateAngle(a, b, c)
        assertEquals(45f, angle, 2f)
    }

    @Test
    fun emaConverges() {
        var smoothed = 180f
        repeat(50) {
            smoothed = AngleCalculator.ema(90f, smoothed, 0.3f)
        }
        // After many frames with constant input of 90, should converge near 90
        assertTrue(smoothed < 95f, "EMA should converge near target: was $smoothed")
    }

    @Test
    fun emaInitialResponse() {
        val result = AngleCalculator.ema(100f, 200f, 0.3f)
        assertEquals(170f, result, 1f) // 0.3*100 + 0.7*200 = 30 + 140 = 170
    }
}
