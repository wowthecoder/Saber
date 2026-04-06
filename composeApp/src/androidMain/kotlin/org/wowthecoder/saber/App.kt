package org.wowthecoder.saber

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.navigation.compose.rememberNavController
import org.wowthecoder.saber.navigation.SaberNavGraph

@Composable
fun App() {
    MaterialTheme {
        val navController = rememberNavController()
        SaberNavGraph(navController = navController)
    }
}
