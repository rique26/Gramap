package com.rique.gramap.features.learning.presentation.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.rique.gramap.features.learning.presentation.screens.LearningHomeRoot
import com.rique.gramap.features.learning.presentation.screens.LessonPracticeRoot
import kotlinx.serialization.Serializable

@Serializable
data object LearningHomeRoute

@Serializable
data class LessonPracticeRoute(val lessonId: String)

fun NavGraphBuilder.learningGraph(navController: NavController) {
    composable<LearningHomeRoute> {
        LearningHomeRoot(
            onOpenLesson = { lessonId ->
                navController.navigate(LessonPracticeRoute(lessonId)) {
                    launchSingleTop = true
                }
            },
        )
    }
    composable<LessonPracticeRoute> { backStackEntry ->
        val route = backStackEntry.toRoute<LessonPracticeRoute>()
        LessonPracticeRoot(
            lessonId = route.lessonId,
            onBack = { navController.navigateUp() },
        )
    }
}
