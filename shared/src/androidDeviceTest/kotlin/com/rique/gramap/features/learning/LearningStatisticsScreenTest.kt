package com.rique.gramap.features.learning

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import com.rique.gramap.features.learning.domain.model.LearningStatistics
import com.rique.gramap.features.learning.presentation.screens.LearningStatisticsScreen
import com.rique.gramap.features.learning.presentation.viewmodel.LearningStatisticsState
import kotlin.test.Test

/** Break vectors: zero and nonzero percentages keep one symbol and expose the progress description. */
class LearningStatisticsScreenTest {
    @OptIn(ExperimentalTestApi::class)
    @Test
    fun zeroProgressShowsOnePercentSignAndAnAccessibleDescription() = runComposeUiTest {
        setContent {
            MaterialTheme {
                LearningStatisticsScreen(
                    state = LearningStatisticsState(
                        isLoading = false,
                        statistics = LearningStatistics(0, 3, 0, emptyList()),
                    ),
                    onAction = {},
                    onBack = {},
                )
            }
        }

        onNodeWithText("0%").assertIsDisplayed()
        onAllNodesWithText("0%%").assertCountEquals(0)
        onNodeWithContentDescription("Progresso: 0 de 3 lições concluídas").assertIsDisplayed()
    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun nonzeroProgressShowsOnePercentSign() = runComposeUiTest {
        setContent {
            MaterialTheme {
                LearningStatisticsScreen(
                    state = LearningStatisticsState(
                        isLoading = false,
                        statistics = LearningStatistics(1, 3, 30, emptyList()),
                    ),
                    onAction = {},
                    onBack = {},
                )
            }
        }

        onNodeWithText("33%").assertIsDisplayed()
        onAllNodesWithText("33%%").assertCountEquals(0)
    }
}
