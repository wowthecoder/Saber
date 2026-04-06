package org.wowthecoder.saber.ui.workout

import android.content.Context
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import org.wowthecoder.saber.pose.PoseLandmarkerHelper
import org.wowthecoder.saber.ui.permission.CameraPermissionScreen

@Composable
fun WorkoutScreen(onBack: () -> Unit) {
    val view = LocalView.current
    DisposableEffect(Unit) {
        val window = (view.context as android.app.Activity).window
        val controller = WindowInsetsControllerCompat(window, view)
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())
        onDispose {
            controller.show(WindowInsetsCompat.Type.systemBars())
        }
    }
    CameraPermissionScreen {
        WorkoutContent(onBack = onBack)
    }
}

@Composable
private fun WorkoutContent(onBack: () -> Unit) {
    val context: Context = LocalContext.current
    val viewModel: WorkoutViewModel = viewModel()

    val repCount by viewModel.repCount.collectAsStateWithLifecycle()
    val phase by viewModel.phase.collectAsStateWithLifecycle()
    val formWarning by viewModel.formWarning.collectAsStateWithLifecycle()
    val landmarks by viewModel.landmarks.collectAsStateWithLifecycle()
    val elbowAngle by viewModel.elbowAngle.collectAsStateWithLifecycle()

    var useFrontCamera by remember { mutableStateOf(false) }

    val poseLandmarkerHelper = remember {
        PoseLandmarkerHelper(
            context = context,
            onResult = { frame -> viewModel.onPoseResult(frame) },
            onError = { /* TODO: surface error to UI */ }
        ).also { it.setup() }
    }

    DisposableEffect(Unit) {
        onDispose { poseLandmarkerHelper.close() }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        CameraPreview(
            modifier = Modifier.fillMaxSize(),
            useFrontCamera = useFrontCamera,
            poseLandmarkerHelper = poseLandmarkerHelper
        )
        PoseOverlay(
            landmarks = landmarks,
            hasFormWarning = formWarning != null,
            modifier = Modifier.fillMaxSize()
        )
        WorkoutHud(
            repCount = repCount,
            phase = phase,
            formWarning = formWarning,
            elbowAngle = elbowAngle,
            onReset = { viewModel.resetWorkout() },
            onBack = onBack,
            onFlipCamera = { useFrontCamera = !useFrontCamera }
        )
    }
}
