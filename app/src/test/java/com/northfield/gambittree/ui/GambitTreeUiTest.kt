package com.northfield.gambittree.ui

import android.app.Application
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.northfield.gambittree.ui.screens.GambitTreeApp
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h891dp")
class GambitTreeUiTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun rendersSplitPaneWorkspaceAndNavigatesTreeDrillAndMatrix() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val vm = GambitTreeViewModel(app)

        composeRule.setContent {
            GambitTreeApp(viewModel = vm)
        }

        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("tree_node_0").fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithTag("chess_board_canvas").assertIsDisplayed()
        composeRule.onNodeWithTag("variation_tree_canvas").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("tree_node_0").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithTag("tab_drill").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("drill_due_count").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("drill_due_count").assertIsDisplayed()
        composeRule.onNodeWithTag("btn_drill_hint").performClick()

        composeRule.onNodeWithTag("tab_matrix").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("btn_unlock_pro_matrix").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("btn_unlock_pro_matrix").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("btn_unlock_pro_matrix").performClick()

        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("switch_debug_pro_preview").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("switch_debug_pro_preview").performScrollTo().performClick()
    }
}
