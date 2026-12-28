package com.northfield.gambittree.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.outlined.FolderZip
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.northfield.gambittree.R
import com.northfield.gambittree.domain.BranchAccuracyStat
import com.northfield.gambittree.domain.TranspositionGroup
import com.northfield.gambittree.ui.GambitTreeUiState

@Composable
fun MatrixWorkspacePane(
    state: GambitTreeUiState,
    onSelectNode: (String) -> Unit,
    onOpenPaywall: () -> Unit,
    onExportPdf: () -> Unit,
    onExportZip: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isPro = state.billingState.isPro

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (!isPro) {
            MatrixProBanner(onOpenPaywall = onOpenPaywall)
        }
        TranspositionsCard(transpositions = state.transpositions)
        MatrixExportRow(onExportPdf = onExportPdf, onExportZip = onExportZip)
        AccuracyHeatmapCard(
            stats = if (isPro) state.branchStats else state.branchStats.take(6),
            onSelectNode = onSelectNode,
        )
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun MatrixProBanner(onOpenPaywall: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Outlined.Lock, contentDescription = null)
                Text(text = stringResource(R.string.matrix_pro_title), style = MaterialTheme.typography.titleMedium)
            }
            Text(text = stringResource(R.string.matrix_pro_subtitle), style = MaterialTheme.typography.bodySmall)
            Button(
                onClick = onOpenPaywall,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("btn_unlock_pro_matrix"),
            ) {
                Text(stringResource(R.string.action_unlock_pro))
            }
        }
    }
}

@Composable
private fun TranspositionsCard(transpositions: List<TranspositionGroup>) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = stringResource(R.string.matrix_transpositions_title, transpositions.size),
                style = MaterialTheme.typography.titleMedium,
            )
            if (transpositions.isEmpty()) {
                Text(
                    text = stringResource(R.string.matrix_no_transpositions),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                transpositions.take(8).forEach { group ->
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.weight(1f),
                            ) {
                                Icon(
                                    Icons.Outlined.SwapHoriz,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = group.nodes.joinToString(" / ") { "${(it.ply + 1) / 2}.${it.san}" },
                                    style = MaterialTheme.typography.labelLarge,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Text(
                                text = stringResource(R.string.matrix_paths_count, group.nodes.size),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AccuracyHeatmapCard(
    stats: List<BranchAccuracyStat>,
    onSelectNode: (String) -> Unit,
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(text = stringResource(R.string.matrix_heatmap_title), style = MaterialTheme.typography.titleMedium)
            stats.forEach { stat ->
                val heatColor = when {
                    stat.attempts == 0 -> MaterialTheme.colorScheme.surfaceContainerHigh
                    stat.accuracyPercent >= 80 -> MaterialTheme.colorScheme.secondaryContainer
                    stat.accuracyPercent >= 50 -> MaterialTheme.colorScheme.primaryContainer
                    else -> MaterialTheme.colorScheme.errorContainer
                }
                Surface(
                    color = heatColor,
                    shape = RoundedCornerShape(8.dp),
                    onClick = { onSelectNode(stat.nodeId) },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(text = "${(stat.ply + 1) / 2}.${stat.san}", style = MaterialTheme.typography.labelLarge)
                        Text(
                            text = if (stat.attempts == 0) {
                                stringResource(R.string.matrix_unreviewed)
                            } else {
                                stringResource(R.string.matrix_accuracy_format, stat.accuracyPercent, stat.intervalDays)
                            },
                            style = MaterialTheme.typography.labelMedium,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MatrixExportRow(onExportPdf: () -> Unit, onExportZip: () -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(
            onClick = onExportPdf,
            modifier = Modifier
                .weight(1f)
                .testTag("btn_export_pdf_booklet"),
        ) {
            Icon(Icons.Outlined.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(stringResource(R.string.action_export_pdf), maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        OutlinedButton(
            onClick = onExportZip,
            modifier = Modifier
                .weight(1f)
                .testTag("btn_export_batch_zip"),
        ) {
            Icon(Icons.Outlined.FolderZip, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(stringResource(R.string.action_export_zip), maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}
