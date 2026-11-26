package com.rique.gramap.features.learning.presentation.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.rique.gramap.features.learning.domain.model.FOUNDATION_WORLD_ID
import com.rique.gramap.features.learning.presentation.screens.LearningHomeRoot
import com.rique.gramap.features.learning.presentation.screens.LearningMapRoot
import com.rique.gramap.features.learning.presentation.screens.LearningStatisticsRoot
import com.rique.gramap.features.learning.presentation.screens.LessonPracticeRoot
import com.rique.gramap.features.learning.presentation.screens.ReviewTopicsRoot
import com.rique.gramap.features.learning.presentation.screens.SpacedReviewQueueRoot
import com.rique.gramap.features.learning.presentation.screens.SpacedReviewSessionRoot
import com.rique.gramap.features.learning.presentation.screens.TextCorrectionRoot
import kotlinx.serialization.Serializable

@Serializable
data object LearningHomeRoute

@Serializable
data class LearningMapRoute(val worldId: String = FOUNDATION_WORLD_ID)

@Serializable
data class LessonPracticeRoute(val lessonId: String)

@Serializable
data object ReviewTopicsRoute

@Serializable
data object SpacedReviewQueueRoute

@Serializable
data class SpacedReviewSessionRoute(val topicId: String? = null, val fromCatalog: Boolean = false)

@Serializable
data object TextCorrectionRoute

@Serializable
data object LearningStatisticsRoute

fun NavGraphBuilder.learningGraph(navController: NavController) {
    composable<LearningHomeRoute> {
        LearningHomeRoot(
            onOpenMap = { worldId -> navController.navigate(LearningMapRoute(worldId)) { launchSingleTop = true } },
            onOpenLesson = { lessonId ->
                navController.navigate(LessonPracticeRoute(lessonId)) {
                    launchSingleTop = true
                }
            },
            onOpenReview = {
                navController.navigate(ReviewTopicsRoute) { launchSingleTop = true }
            },
            onOpenStatistics = {
                navController.navigate(LearningStatisticsRoute) { launchSingleTop = true }
            },
            onOpenTextCorrection = {
                navController.navigate(TextCorrectionRoute) { launchSingleTop = true }
            },
        )
    }
    composable<LearningMapRoute> {
        LearningMapRoot(
            onBack = { navController.navigateUp() },
            onContinue = { lessonId ->
                navController.navigate(LessonPracticeRoute(lessonId)) { launchSingleTop = true }
            },
        )
    }
    composable<LessonPracticeRoute> { backStackEntry ->
        val route = backStackEntry.toRoute<LessonPracticeRoute>()
        LessonPracticeRoot(
            lessonId = route.lessonId,
            onBack = { navController.navigateUp() },
            onOpenReview = { navController.navigate(SpacedReviewQueueRoute) { launchSingleTop = true } },
        )
    }
    composable<ReviewTopicsRoute> {
        ReviewTopicsRoot(
            onBack = { navController.navigateUp() },
            onOpenScheduledReviews = {
                navController.navigate(SpacedReviewQueueRoute) { launchSingleTop = true }
            },
            onStartScheduledReview = {
                navController.navigate(SpacedReviewSessionRoute(fromCatalog = true)) { launchSingleTop = true }
            },
            onSelectTopic = { topicId ->
                navController.navigate(SpacedReviewSessionRoute(topicId)) { launchSingleTop = true }
            },
        )
    }
    composable<SpacedReviewQueueRoute> {
        SpacedReviewQueueRoot(
            onBack = { navController.navigateUp() },
            onStartSession = {
                navController.navigate(SpacedReviewSessionRoute()) { launchSingleTop = true }
            },
        )
    }
    composable<SpacedReviewSessionRoute> { backStackEntry ->
        val route = backStackEntry.toRoute<SpacedReviewSessionRoute>()
        SpacedReviewSessionRoot(
            topicId = route.topicId,
            onBack = { navController.navigateUp() },
            fromCatalog = route.fromCatalog,
        )
    }
    composable<TextCorrectionRoute> {
        TextCorrectionRoot(onBack = { navController.navigateUp() })
    }
    composable<LearningStatisticsRoute> {
        LearningStatisticsRoot(onBack = { navController.navigateUp() })
    }
}
