package com.northfield.gambittree.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.FirstPage
import androidx.compose.material.icons.outlined.FlipCameraAndroid
import androidx.compose.material.icons.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.LastPage
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.NorthEast
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.VerticalAlignTop
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.northfield.gambittree.R
import com.northfield.gambittree.data.ai.OpeningPlanInsight
import com.northfield.gambittree.domain.ParsedPgnNode
import com.northfield.gambittree.domain.PgnCodec
import com.northfield.gambittree.ui.GambitTreeUiState
import com.northfield.gambittree.ui.components.VariationTreeCanvas

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TreeWorkspacePane(
    state: GambitTreeUiState,
    onStepStart: () -> Unit,
    onStepBack: () -> Unit,
    onStepForward: () -> Unit,
    onStepEnd: () -> Unit,
    onToggleFlip: () -> Unit,
    onToggleArrowMode: () -> Unit,
    onToggleGraph: () -> Unit,
    onSelectNode: (String?) -> Unit,
    onToggleCollapse: (String) -> Unit,
    onSaveAnnotation: (String, String) -> Unit,
    onPromoteLine: () -> Unit,
    onDeleteBranch: () -> Unit,
    onRequestAiPlan: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val selectedNode = state.nodes.firstOrNull { it.id == state.selectedNodeId }
    val transpositionIds = remember(state.transpositions) {
        state.transpositions.flatMap { it.nodes }.map { it.id }.toSet()
    }
    var commentDraft by remember(selectedNode?.id) {
        mutableStateOf(selectedNode?.comment.orEmpty())
    }
    var nagDraft by remember(selectedNode?.id) {
        mutableStateOf(selectedNode?.nag.orEmpty())
    }
    LaunchedEffect(selectedNode?.id, selectedNode?.comment, selectedNode?.nag) {
        commentDraft = selectedNode?.comment.orEmpty()
        nagDraft = selectedNode?.nag.orEmpty()
    }

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        BoardNavigationToolbar(
            isArrowDrawMode = state.isArrowDrawMode,
            showGraphCanvas = state.showGraphCanvas,
            onStepStart = onStepStart,
            onStepBack = onStepBack,
            onStepForward = onStepForward,
            onStepEnd = onStepEnd,
            onToggleFlip = onToggleFlip,
            onToggleArrowMode = onToggleArrowMode,
            onToggleGraph = onToggleGraph,
        )

        AnimatedVisibility(visible = state.showGraphCanvas) {
            VariationTreeCanvas(
                nodes = state.nodes,
                selectedNodeId = state.selectedNodeId,
                collapsedNodeIds = state.collapsedNodeIds,
                transpositionNodeIds = transpositionIds,
                srsStats = state.srsStats,
                onSelectNode = { onSelectNode(it) },
            )
        }

        VariationLedgerCard(
            nodes = state.nodes,
            selectedNodeId = state.selectedNodeId,
            collapsedIds = state.collapsedNodeIds,
            transpositionIds = transpositionIds,
            onSelectNode = { onSelectNode(it) },
            onToggleCollapse = onToggleCollapse,
        )

        if (selectedNode != null) {
            NodeNoveltyInspectorCard(
                node = selectedNode,
                commentDraft = commentDraft,
                nagDraft = nagDraft,
                transpositionCount = state.transpositions.count { g ->
                    g.nodes.any { it.id == selectedNode.id }
                },
                isPro = state.billingState.isPro,
                isLoadingAi = state.isLoadingAi,
                aiInsight = state.aiInsight,
                onCommentChange = { commentDraft = it },
                onNagChange = { nagDraft = it },
                onSave = { onSaveAnnotation(commentDraft, nagDraft) },
                onPromoteLine = onPromoteLine,
                onDeleteBranch = onDeleteBranch,
                onRequestAiPlan = onRequestAiPlan,
            )
        } else {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = stringResource(R.string.tree_root_hint),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(14.dp),
                )
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun BoardNavigationToolbar(
    isArrowDrawMode: Boolean,
    showGraphCanvas: Boolean,
    onStepStart: () -> Unit,
    onStepBack: () -> Unit,
    onStepForward: () -> Unit,
    onStepEnd: () -> Unit,
    onToggleFlip: () -> Unit,
    onToggleArrowMode: () -> Unit,
    onToggleGraph: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 4.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onStepStart, modifier = Modifier.testTag("btn_step_start")) {
                Icon(Icons.Outlined.FirstPage, contentDescription = stringResource(R.string.cd_step_start))
            }
            IconButton(onClick = onStepBack, modifier = Modifier.testTag("btn_step_back")) {
                Icon(Icons.Outlined.KeyboardArrowLeft, contentDescription = stringResource(R.string.cd_step_back))
            }
            IconButton(onClick = onStepForward, modifier = Modifier.testTag("btn_step_forward")) {
                Icon(Icons.Outlined.KeyboardArrowRight, contentDescription = stringResource(R.string.cd_step_forward))
            }
            IconButton(onClick = onStepEnd, modifier = Modifier.testTag("btn_step_end")) {
                Icon(Icons.Outlined.LastPage, contentDescription = stringResource(R.string.cd_step_end))
            }
            IconButton(onClick = onToggleFlip, modifier = Modifier.testTag("btn_flip_board")) {
                Icon(Icons.Outlined.FlipCameraAndroid, contentDescription = stringResource(R.string.cd_flip_board))
            }
            FilterChip(
                selected = isArrowDrawMode,
                onClick = onToggleArrowMode,
                label = { Text(stringResource(R.string.chip_arrows)) },
                leadingIcon = {
                    Icon(
                        Icons.Outlined.NorthEast,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                },
                modifier = Modifier
                    .padding(horizontal = 4.dp)
                    .testTag("btn_arrow_mode"),
            )
            TextButton(onClick = onToggleGraph, modifier = Modifier.testTag("btn_toggle_graph")) {
                Text(
                    if (showGraphCanvas) {
                        stringResource(R.string.action_hide_graph)
                    } else {
                        stringResource(R.string.action_show_graph)
                    },
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun VariationLedgerCard(
    nodes: List<ParsedPgnNode>,
    selectedNodeId: String?,
    collapsedIds: Set<String>,
    transpositionIds: Set<String>,
    onSelectNode: (String) -> Unit,
    onToggleCollapse: (String) -> Unit,
) {
    val childrenMap = remember(nodes) {
        nodes.groupBy { it.parentId }
            .mapValues { (_, list) ->
                list.sortedWith(compareByDescending<ParsedPgnNode> { it.isMainline }.thenBy { it.sortOrder })
            }
    }
    val orderedRows = remember(nodes, collapsedIds) {
        buildLedgerRows(childrenMap, collapsedIds)
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.tree_moves_header, nodes.size),
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = stringResource(R.string.tree_pinch_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            if (orderedRows.isEmpty()) {
                Text(
                    text = stringResource(R.string.tree_empty_moves),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    orderedRows.forEachIndexed { idx, row ->
                        val node = row.node
                        val isSelected = node.id == selectedNodeId
                        val moveNum = (node.ply + 1) / 2
                        val prefix = if (node.ply % 2 == 1) "$moveNum." else "$moveNum..."
                        val nagStr = PgnCodec.formatNagDisplay(node.nag)
                        val bg = when {
                            isSelected -> MaterialTheme.colorScheme.primary
                            node.isMainline -> MaterialTheme.colorScheme.surfaceContainerHigh
                            else -> MaterialTheme.colorScheme.secondaryContainer
                        }
                        val fg = when {
                            isSelected -> MaterialTheme.colorScheme.onPrimary
                            node.isMainline -> MaterialTheme.colorScheme.onSurface
                            else -> MaterialTheme.colorScheme.onSecondaryContainer
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(bg)
                                .border(
                                    width = 1.dp,
                                    color = if (isSelected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                                    },
                                    shape = RoundedCornerShape(8.dp),
                                )
                                .clickable { onSelectNode(node.id) }
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                                .testTag("tree_node_$idx"),
                        ) {
                            Text(
                                text = "$prefix${node.san}$nagStr",
                                style = MaterialTheme.typography.labelLarge,
                                color = fg,
                                maxLines = 1,
                            )
                            if (node.id in transpositionIds) {
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    Icons.Outlined.SwapHoriz,
                                    contentDescription = stringResource(R.string.cd_transposition),
                                    tint = fg,
                                    modifier = Modifier.size(14.dp),
                                )
                            }
                            if (row.hasChildren && row.hasVariations) {
                                Icon(
                                    imageVector = if (node.id in collapsedIds) {
                                        Icons.Outlined.ChevronRight
                                    } else {
                                        Icons.Outlined.ExpandMore
                                    },
                                    contentDescription = stringResource(R.string.cd_toggle_branch),
                                    tint = fg,
                                    modifier = Modifier
                                        .padding(start = 2.dp)
                                        .size(16.dp)
                                        .clickable { onToggleCollapse(node.id) }
                                        .testTag("btn_toggle_collapse_$idx"),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NodeNoveltyInspectorCard(
    node: ParsedPgnNode,
    commentDraft: String,
    nagDraft: String,
    transpositionCount: Int,
    isPro: Boolean,
    isLoadingAi: Boolean,
    aiInsight: OpeningPlanInsight?,
    onCommentChange: (String) -> Unit,
    onNagChange: (String) -> Unit,
    onSave: () -> Unit,
    onPromoteLine: () -> Unit,
    onDeleteBranch: () -> Unit,
    onRequestAiPlan: () -> Unit,
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(
                        R.string.inspector_move_header,
                        node.san,
                        PgnCodec.formatNagDisplay(node.nag),
                    ),
                    style = MaterialTheme.typography.titleMedium,
                )
                if (transpositionCount > 0) {
                    Surface(
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        shape = RoundedCornerShape(6.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.transposition_badge),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                    }
                }
            }

            Text(
                text = node.fen,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                val nagOptions = listOf(
                    "$1" to "!" to "btn_nag_exclam",
                    "$3" to "!!" to "btn_nag_brilliant",
                    "$5" to "!?" to "btn_nag_interesting",
                    "$6" to "?!" to "btn_nag_dubious",
                    "" to stringResource(R.string.nag_clear) to "btn_nag_clear",
                )
                nagOptions.forEach { (pair, tag) ->
                    val (code, label) = pair
                    FilterChip(
                        selected = nagDraft == code,
                        onClick = { onNagChange(code) },
                        label = { Text(label) },
                        modifier = Modifier.testTag(tag),
                    )
                }
            }

            OutlinedTextField(
                value = commentDraft,
                onValueChange = onCommentChange,
                label = { Text(stringResource(R.string.label_novelty_note)) },
                placeholder = { Text(stringResource(R.string.placeholder_novelty_note)) },
                minLines = 2,
                maxLines = 4,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_novelty_note"),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = onSave,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("btn_save_note"),
                ) {
                    Icon(Icons.Outlined.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.action_save_note), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                if (!node.isMainline) {
                    OutlinedButton(
                        onClick = onPromoteLine,
                        modifier = Modifier.testTag("btn_promote_line"),
                    ) {
                        Icon(
                            Icons.Outlined.VerticalAlignTop,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(stringResource(R.string.action_promote))
                    }
                }
                IconButton(onClick = onDeleteBranch, modifier = Modifier.testTag("btn_delete_branch")) {
                    Icon(
                        Icons.Outlined.DeleteOutline,
                        contentDescription = stringResource(R.string.cd_delete_branch),
                        tint = MaterialTheme.colorScheme.error,
                    )
                }
            }

            OutlinedButton(
                onClick = onRequestAiPlan,
                enabled = !isLoadingAi,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("btn_ai_opening_plan"),
            ) {
                if (isLoadingAi) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                } else {
                    Icon(
                        imageVector = if (isPro) Icons.Outlined.AutoAwesome else Icons.Outlined.Lock,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isPro) {
                        stringResource(R.string.action_ai_opening_plan)
                    } else {
                        stringResource(R.string.action_ai_opening_plan_pro)
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            if (aiInsight != null) {
                AiInsightCard(insight = aiInsight)
            }
        }
    }
}

@Composable
private fun AiInsightCard(insight: OpeningPlanInsight) {
    Surface(
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ai_insight_card"),
    ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = if (insight.isLiveAi) {
                    stringResource(R.string.ai_badge_gemini)
                } else {
                    stringResource(R.string.ai_badge_offline)
                },
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = insight.strategicSummary,
                style = MaterialTheme.typography.bodySmall,
            )
            if (insight.pawnBreaks.isNotEmpty()) {
                Text(
                    text = stringResource(R.string.ai_pawn_breaks, insight.pawnBreaks.joinToString(" • ")),
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            if (insight.tacticalMotifs.isNotEmpty()) {
                Text(
                    text = stringResource(R.string.ai_motifs, insight.tacticalMotifs.joinToString(" • ")),
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            if (insight.trapWarnings.isNotEmpty()) {
                Text(
                    text = stringResource(R.string.ai_traps, insight.trapWarnings.joinToString(" • ")),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }
        }
    }
}

private data class LedgerRow(
    val node: ParsedPgnNode,
    val hasChildren: Boolean,
    val hasVariations: Boolean,
)

private fun buildLedgerRows(
    childrenMap: Map<String?, List<ParsedPgnNode>>,
    collapsedIds: Set<String>,
): List<LedgerRow> {
    val result = mutableListOf<LedgerRow>()
    fun dfs(node: ParsedPgnNode) {
        val kids = childrenMap[node.id].orEmpty()
        result.add(
            LedgerRow(
                node = node,
                hasChildren = kids.isNotEmpty(),
                hasVariations = kids.size > 1 || !node.isMainline,
            ),
        )
        if (node.id in collapsedIds) return
        kids.forEach { dfs(it) }
    }
    childrenMap[null].orEmpty().forEach { dfs(it) }
    return result
}
