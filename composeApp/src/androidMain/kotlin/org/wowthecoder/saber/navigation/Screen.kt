package org.wowthecoder.saber.navigation

sealed class Screen(val route: String) {
    data object Home : Screen("home")
    data object Workout : Screen("workout")
}
