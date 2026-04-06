package org.wowthecoder.saber.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import org.wowthecoder.saber.ui.home.HomeScreen
import org.wowthecoder.saber.ui.workout.WorkoutScreen

@Composable
fun SaberNavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Screen.Home.route
    ) {
        composable(Screen.Home.route) {
            HomeScreen(onStartWorkout = { navController.navigate(Screen.Workout.route) })
        }
        composable(Screen.Workout.route) {
            WorkoutScreen(onBack = { navController.popBackStack() })
        }
    }
}
