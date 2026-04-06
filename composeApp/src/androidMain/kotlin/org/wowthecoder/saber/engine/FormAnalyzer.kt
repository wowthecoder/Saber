package org.wowthecoder.saber.engine

object FormAnalyzer {

    private const val BODY_STRAIGHT_MIN = 160f
    private const val BODY_STRAIGHT_MAX = 200f

    fun analyzeForm(bodyAngle: Float): FormWarning? = when {
        bodyAngle < BODY_STRAIGHT_MIN -> FormWarning.SAGGING_HIPS
        bodyAngle > BODY_STRAIGHT_MAX -> FormWarning.PIKING_HIPS
        else -> null
    }
}
