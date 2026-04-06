package org.wowthecoder.saber.engine

enum class PushupPhase {
    IDLE,
    DOWN,
    UP
}

enum class FormWarning(val message: String) {
    SAGGING_HIPS("Keep your hips up!"),
    PIKING_HIPS("Lower your hips!")
}

data class PushupEvent(
    val repCount: Int,
    val phase: PushupPhase,
    val elbowAngle: Float,
    val bodyAngle: Float,
    val formWarning: FormWarning?
)
