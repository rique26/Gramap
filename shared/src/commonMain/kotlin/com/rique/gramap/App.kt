package com.rique.gramap

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import com.rique.gramap.core.designsystem.theme.GramapTheme
import com.rique.gramap.features.learning.presentation.navigation.LearningHomeRoute
import com.rique.gramap.features.learning.presentation.navigation.learningGraph

@Composable
fun App() {
    val navController = rememberNavController()
    GramapTheme {
        NavHost(
            navController = navController,
            startDestination = LearningHomeRoute,
        ) {
            learningGraph(navController)
        }
    }
}
