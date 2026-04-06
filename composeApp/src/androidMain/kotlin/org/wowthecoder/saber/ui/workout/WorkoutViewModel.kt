package org.wowthecoder.saber.ui.workout

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.wowthecoder.saber.engine.FormWarning
import org.wowthecoder.saber.engine.PushupPhase
import org.wowthecoder.saber.engine.PushupStateEngine
import org.wowthecoder.saber.pose.PoseLandmarkPoint
import org.wowthecoder.saber.pose.PoseFrame

class WorkoutViewModel : ViewModel() {

    private val stateEngine = PushupStateEngine()

    private val _repCount = MutableStateFlow(0)
    val repCount: StateFlow<Int> = _repCount.asStateFlow()

    private val _phase = MutableStateFlow(PushupPhase.IDLE)
    val phase: StateFlow<PushupPhase> = _phase.asStateFlow()

    private val _formWarning = MutableStateFlow<FormWarning?>(null)
    val formWarning: StateFlow<FormWarning?> = _formWarning.asStateFlow()

    private val _landmarks = MutableStateFlow<List<PoseLandmarkPoint>>(emptyList())
    val landmarks: StateFlow<List<PoseLandmarkPoint>> = _landmarks.asStateFlow()

    private val _elbowAngle = MutableStateFlow(0f)
    val elbowAngle: StateFlow<Float> = _elbowAngle.asStateFlow()

    fun onPoseResult(frame: PoseFrame) {
        _landmarks.value = frame.landmarks
        val event = stateEngine.processFrame(frame)
        _repCount.value = event.repCount
        _phase.value = event.phase
        _formWarning.value = event.formWarning
        _elbowAngle.value = event.elbowAngle
    }

    fun resetWorkout() {
        stateEngine.reset()
        _repCount.value = 0
        _phase.value = PushupPhase.IDLE
        _formWarning.value = null
        _elbowAngle.value = 0f
    }
}
