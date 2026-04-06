package org.wowthecoder.saber.engine

import org.wowthecoder.saber.pose.PoseLandmarkPoint
import kotlin.math.*

object AngleCalculator {

    /**
     * Calculates the angle (in degrees) at point [b] formed by vectors b->a and b->c.
     * Returns a value in [0, 180].
     */
    fun calculateAngle(
        a: PoseLandmarkPoint,
        b: PoseLandmarkPoint,
        c: PoseLandmarkPoint
    ): Float {
        val radians = atan2(c.y - b.y, c.x - b.x) - atan2(a.y - b.y, a.x - b.x)
        var angle = abs(radians * 180f / PI.toFloat())
        if (angle > 180f) angle = 360f - angle
        return angle
    }

    /**
     * Exponential moving average filter.
     * [alpha] in (0, 1]: higher = less smoothing / more responsive.
     */
    fun ema(currentValue: Float, previousSmoothed: Float, alpha: Float): Float {
        return alpha * currentValue + (1f - alpha) * previousSmoothed
    }
}
