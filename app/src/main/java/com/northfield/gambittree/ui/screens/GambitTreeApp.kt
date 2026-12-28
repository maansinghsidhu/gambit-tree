package com.northfield.gambittree.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountTree
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.FileOpen
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.northfield.gambittree.R
import com.northfield.gambittree.ui.GambitTreeUiState
import com.northfield.gambittree.ui.GambitTreeViewModel
import com.northfield.gambittree.ui.WorkspaceMode
import com.northfield.gambittree.ui.components.ChessBoardCanvas
import com.northfield.gambittree.ui.theme.GambitTreeTheme

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun GambitTreeApp(viewModel: GambitTreeViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    val messageToShow = state.snackbarMessage ?: state.billingState.statusMessage
    LaunchedEffect(messageToShow) {
        if (!messageToShow.isNullOrBlank()) {
            snackbarHostState.showSnackbar(messageToShow)
            viewModel.consumeSnackbar()
        }
    }

    LaunchedEffect(state.pendingShareIntent) {
        val intent = state.pendingShareIntent ?: return@LaunchedEffect
        runCatching { context.startActivity(intent) }
        viewModel.consumeShareIntent()
    }

    GambitTreeTheme(
        themeMode = state.userPrefs.themeMode,
        useDynamicColor = state.userPrefs.useDynamicColor,
    ) {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .semantics { testTagsAsResourceId = true },
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                GambitTopBar(
                    state = state,
                    onOpenBookSwitcher = { viewModel.setSheetVisibility(bookSwitcher = true) },
                    onModeSelected = { viewModel.setWorkspaceMode(it) },
                    onOpenImport = { viewModel.setSheetVisibility(importPgn = true) },
                    onOpenExport = { viewModel.setSheetVisibility(export = true) },
                    onOpenPaywall = { viewModel.setSheetVisibility(paywall = true) },
                    onOpenSettings = { viewModel.setSheetVisibility(settings = true) },
                )
            },
        ) { innerPadding ->
            SplitPaneWorkspace(
                state = state,
                viewModel = viewModel,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            )

            if (state.showBookSwitcher) {
                BookSwitcherSheet(state = state, viewModel = viewModel)
            }
            if (state.showNewBookDialog) {
                NewBookDialog(viewModel = viewModel)
            }
            if (state.showImportPgnSheet) {
                ImportPgnSheet(state = state, viewModel = viewModel)
            }
            if (state.showExportSheet) {
                ExportSheet(state = state, viewModel = viewModel)
            }
            if (state.showPaywallSheet) {
                PaywallSheet(state = state, viewModel = viewModel)
            }
            if (state.showSettingsSheet) {
                SettingsSheet(state = state, viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun GambitTopBar(
    state: GambitTreeUiState,
    onOpenBookSwitcher: () -> Unit,
    onModeSelected: (WorkspaceMode) -> Unit,
    onOpenImport: () -> Unit,
    onOpenExport: () -> Unit,
    onOpenPaywall: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    shape = RoundedCornerShape(10.dp),
                    onClick = onOpenBookSwitcher,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("btn_book_switcher"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            Icons.Outlined.AccountTree,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = state.selectedBook?.title ?: stringResource(R.string.app_name),
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        Icon(
                            Icons.Outlined.ExpandMore,
                            contentDescription = stringResource(R.string.cd_switch_book),
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onOpenImport, modifier = Modifier.testTag("btn_import_pgn")) {
                        Icon(Icons.Outlined.FileOpen, contentDescription = stringResource(R.string.cd_import_pgn))
                    }
                    IconButton(onClick = onOpenExport, modifier = Modifier.testTag("btn_export_pgn")) {
                        Icon(Icons.Outlined.Share, contentDescription = stringResource(R.string.cd_export_pgn))
                    }
                    IconButton(onClick = onOpenPaywall, modifier = Modifier.testTag("btn_pro_badge")) {
                        Icon(
                            Icons.Outlined.WorkspacePremium,
                            contentDescription = stringResource(R.string.cd_pro_upgrade),
                            tint = if (state.billingState.isPro) {
                                MaterialTheme.colorScheme.secondary
                            } else {
                                MaterialTheme.colorScheme.primary
                            },
                        )
                    }
                    IconButton(onClick = onOpenSettings, modifier = Modifier.testTag("btn_settings")) {
                        Icon(Icons.Outlined.Tune, contentDescription = stringResource(R.string.cd_settings))
                    }
                }
            }

            WorkspaceModePillBar(
                selectedMode = state.workspaceMode,
                onModeSelected = onModeSelected,
            )
        }
    }
}

@Composable
private fun WorkspaceModePillBar(
    selectedMode: WorkspaceMode,
    onModeSelected: (WorkspaceMode) -> Unit,
) {
    val modes = listOf(
        Triple(WorkspaceMode.TREE, stringResource(R.string.mode_tree), "tab_tree"),
        Triple(WorkspaceMode.DRILL, stringResource(R.string.mode_drill), "tab_drill"),
        Triple(WorkspaceMode.MATRIX, stringResource(R.string.mode_matrix), "tab_matrix"),
    )
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            modes.forEach { (mode, label, tag) ->
                val isSelected = selectedMode == mode
                Surface(
                    onClick = { onModeSelected(mode) },
                    shape = RoundedCornerShape(8.dp),
                    color = if (isSelected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerHigh
                    },
                    contentColor = if (isSelected) {
                        MaterialTheme.colorScheme.onPrimary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 38.dp)
                        .testTag(tag)
                        .semantics {
                            selected = isSelected
                            role = Role.Tab
                        },
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SplitPaneWorkspace(
    state: GambitTreeUiState,
    viewModel: GambitTreeViewModel,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(modifier = modifier) {
        val isWide = maxWidth >= 600.dp
        val availableHeight = maxHeight
        if (isWide) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                ChessBoardCanvas(
                    position = state.currentPosition,
                    isFlipped = state.isFlipped,
                    showCoordinates = state.userPrefs.showCoordinates,
                    selectedSquare = state.selectedSquare,
                    legalTargets = state.legalTargets,
                    lastMoveFrom = state.lastMoveFrom,
                    lastMoveTo = state.lastMoveTo,
                    arrows = state.activeArrows,
                    isArrowDrawMode = state.isArrowDrawMode,
                    onSquareTap = viewModel::onSquareTap,
                    onDragAction = viewModel::onBoardDragAction,
                    modifier = Modifier
                        .weight(0.48f)
                        .align(Alignment.CenterVertically),
                )
                ModeDetailPane(
                    state = state,
                    viewModel = viewModel,
                    modifier = Modifier
                        .weight(0.52f)
                        .fillMaxHeight(),
                )
            }
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                val maxBoardHeight = (availableHeight * 0.44f).coerceAtLeast(220.dp).coerceAtMost(350.dp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.Center,
                ) {
                    ChessBoardCanvas(
                        position = state.currentPosition,
                        isFlipped = state.isFlipped,
                        showCoordinates = state.userPrefs.showCoordinates,
                        selectedSquare = state.selectedSquare,
                        legalTargets = state.legalTargets,
                        lastMoveFrom = state.lastMoveFrom,
                        lastMoveTo = state.lastMoveTo,
                        arrows = state.activeArrows,
                        isArrowDrawMode = state.isArrowDrawMode,
                        onSquareTap = viewModel::onSquareTap,
                        onDragAction = viewModel::onBoardDragAction,
                        modifier = Modifier.size(maxBoardHeight),
                    )
                }
                ModeDetailPane(
                    state = state,
                    viewModel = viewModel,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun ModeDetailPane(
    state: GambitTreeUiState,
    viewModel: GambitTreeViewModel,
    modifier: Modifier = Modifier,
) {
    when (state.workspaceMode) {
        WorkspaceMode.TREE -> TreeWorkspacePane(
            state = state,
            viewModel = viewModel,
            modifier = modifier,
        )
        WorkspaceMode.DRILL -> DrillWorkspacePane(
            state = state,
            onRequestHint = viewModel::showDrillHint,
            onGradeLine = viewModel::gradeCurrentDrill,
            modifier = modifier,
        )
        WorkspaceMode.MATRIX -> MatrixWorkspacePane(
            state = state,
            onSelectNode = { nodeId ->
                viewModel.selectNode(nodeId)
                viewModel.setWorkspaceMode(WorkspaceMode.TREE)
            },
            onOpenPaywall = { viewModel.setSheetVisibility(paywall = true) },
            onExportPdf = viewModel::exportPdfBookletShare,
            onExportZip = viewModel::exportBatchZipShare,
            modifier = modifier,
        )
    }
}
