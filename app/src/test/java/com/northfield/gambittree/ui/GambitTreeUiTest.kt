package com.northfield.gambittree.ui

import android.app.Application
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.test.core.app.ApplicationProvider
import com.northfield.gambittree.data.local.UserPreferencesRepository
import com.northfield.gambittree.ui.screens.GambitTreeApp
import com.northfield.gambittree.ui.screens.PaywallSheet
import com.northfield.gambittree.ui.theme.GambitTreeTheme
import kotlinx.coroutines.runBlocking
import org.junit.Before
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

    @Before
    fun resetPreferences() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        runBlocking {
            UserPreferencesRepository(app).setDebugProPreview(false)
        }
    }

    @Test
    fun rendersTreeWorkspaceAndSavesNoveltyNote() {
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
        composeRule.onNodeWithTag("input_novelty_note").performScrollTo().performTextReplacement("Novelty check")
        composeRule.onNodeWithTag("btn_save_note").performScrollTo().performClick()
    }

    @Test
    fun navigatesDrillAndMatrixModesCleanly() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val vm = GambitTreeViewModel(app)

        composeRule.setContent {
            GambitTreeApp(viewModel = vm)
        }

        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("tree_node_0").fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithTag("tab_drill").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("drill_due_count").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("drill_due_count").assertIsDisplayed()
        composeRule.onNodeWithTag("btn_drill_hint").performClick()

        composeRule.onNodeWithTag("tab_matrix").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("btn_export_pdf_booklet").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("btn_unlock_pro_matrix").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("btn_export_pdf_booklet").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("btn_export_batch_zip").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun paywallSheetRendersPlansAndRestoreButton() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val vm = GambitTreeViewModel(app)

        composeRule.setContent {
            GambitTreeTheme {
                PaywallSheet(state = GambitTreeUiState(), viewModel = vm)
            }
        }

        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("btn_plan_yearly").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("btn_plan_yearly").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("btn_plan_monthly").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("btn_plan_lifetime").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("btn_restore_purchases").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("switch_debug_pro_preview").performScrollTo().assertIsDisplayed()
    }
}
