package com.northfield.gambittree.ui

import android.app.Application
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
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
    fun rendersSplitPaneWorkspaceAndNavigatesTreeDrillMatrixAndAi() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val vm = GambitTreeViewModel(app)

        composeRule.setContent {
            GambitTreeApp(viewModel = vm)
        }

        waitForTag("tree_node_0", vm)
        composeRule.onNodeWithTag("chess_board_canvas").assertIsDisplayed()
        composeRule.onNodeWithTag("variation_tree_canvas").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("tree_node_0").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithTag("tab_drill").performClick()
        waitForTag("drill_due_count", vm)
        composeRule.onNodeWithTag("drill_due_count").assertIsDisplayed()
        composeRule.onNodeWithTag("btn_drill_hint").performClick()

        composeRule.onNodeWithTag("tab_matrix").performClick()
        waitForTag("btn_unlock_pro_matrix", vm)
        composeRule.onNodeWithTag("btn_unlock_pro_matrix").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("btn_export_pdf_booklet").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("btn_export_batch_zip").performScrollTo().assertIsDisplayed()

        vm.setDebugProPreview(true)
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("btn_unlock_pro_matrix").fetchSemanticsNodes().isEmpty()
        }

        composeRule.onNodeWithTag("tab_tree").performClick()
        waitForTag("btn_ai_opening_plan", vm)
        composeRule.onNodeWithTag("btn_ai_opening_plan").performScrollTo().performClick()
        waitForTag("ai_insight_card", vm)
        composeRule.onNodeWithTag("ai_insight_card").performScrollTo().assertIsDisplayed()
        vm.setDebugProPreview(false)
    }

    private fun waitForTag(tag: String, vm: GambitTreeViewModel) {
        runCatching {
            composeRule.waitUntil(timeoutMillis = 5_000) {
                composeRule.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()
            }
        }.onFailure { err ->
            val state = vm.uiState.value
            val tags = collectTags(composeRule.onRoot().fetchSemanticsNode())
            val msg = "Missing=$tag mode=${state.workspaceMode} pro=${state.billingState.isPro} tags=$tags"
            println(msg)
            throw AssertionError(msg, err)
        }
    }

    private fun collectTags(root: SemanticsNode): List<String> {
        val result = mutableListOf<String>()
        fun walk(node: SemanticsNode) {
            node.config.getOrNull(SemanticsProperties.TestTag)?.let { result.add(it) }
            node.children.forEach(::walk)
        }
        walk(root)
        return result.filterNot { it.startsWith("board_sq_") }
    }
    }
}
