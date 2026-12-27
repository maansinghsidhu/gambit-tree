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
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.northfield.gambittree.R
import com.northfield.gambittree.ui.GambitTreeUiState

@Composable
fun DrillWorkspacePane(
    state: GambitTreeUiState,
    onRequestHint: () -> Unit,
    onGradeLine: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val drill = state.drillSession
    val line = drill.activeLine

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            MetricPillCard(
                label = stringResource(R.string.drill_due_label),
                value = drill.dueLinesCount.toString(),
                modifier = Modifier
                    .weight(1f)
                    .testTag("drill_due_count"),
            )
            MetricPillCard(
                label = stringResource(R.string.drill_streak_label),
                value = state.userPrefs.dailyStreak.toString(),
                modifier = Modifier
                    .weight(1f)
                    .testTag("drill_streak_count"),
            )
            MetricPillCard(
                label = stringResource(R.string.drill_done_label),
                value = drill.completedTodayCount.toString(),
                modifier = Modifier.weight(1f),
            )
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        Icons.Outlined.School,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = state.selectedBook?.title ?: stringResource(R.string.app_name),
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                if (line == null) {
                    Text(
                        text = stringResource(R.string.drill_no_lines),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    val progress = (drill.stepIndex.toFloat() / line.path.size.coerceAtLeast(1))
                        .coerceIn(0f, 1f)
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Text(
                        text = stringResource(
                            R.string.drill_step_progress,
                            drill.stepIndex,
                            line.path.size,
                            drill.mistakeCount,
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    val playedText = line.path.take(drill.stepIndex).joinToString(" ") { n ->
                        val num = (n.ply + 1) / 2
                        if (n.ply % 2 == 1) "$num.${n.san}" else n.san
                    }.ifBlank { stringResource(R.string.drill_start_prompt) }

                    Text(
                        text = playedText,
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.testTag("drill_prompt_text"),
                    )

                    if (drill.errorMoveFlash != null) {
                        Text(
                            text = stringResource(R.string.drill_wrong_move, drill.errorMoveFlash),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                    if (drill.lastGradeMessage != null) {
                        Text(
                            text = drill.lastGradeMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.secondary,
                        )
                    }

                    if (!drill.isLineComplete) {
                        val expectedSan = line.path.getOrNull(drill.stepIndex)?.san.orEmpty()
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            OutlinedButton(
                                onClick = onRequestHint,
                                modifier = Modifier.testTag("btn_drill_hint"),
                            ) {
                                Icon(
                                    Icons.Outlined.Lightbulb,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(stringResource(R.string.action_hint))
                            }
                            if (drill.hintActive && expectedSan.isNotBlank()) {
                                Surface(
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                    shape = RoundedCornerShape(8.dp),
                                ) {
                                    Text(
                                        text = stringResource(R.string.drill_hint_move, expectedSan),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    )
                                }
                            }
                        }
                    } else {
                        Text(
                            text = stringResource(R.string.drill_line_complete),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.secondary,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Button(
                                onClick = { onGradeLine(1) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.error,
                                    contentColor = MaterialTheme.colorScheme.onError,
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("btn_grade_again"),
                            ) {
                                Text(stringResource(R.string.grade_again), maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = { onGradeLine(3) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("btn_grade_hard"),
                            ) {
                                Text(stringResource(R.string.grade_hard), maxLines = 1)
                            }
                            Button(
                                onClick = { onGradeLine(4) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.secondary,
                                    contentColor = MaterialTheme.colorScheme.onSecondary,
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("btn_grade_good"),
                            ) {
                                Text(stringResource(R.string.grade_good), maxLines = 1)
                            }
                            Button(
                                onClick = { onGradeLine(5) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("btn_grade_easy"),
                            ) {
                                Text(stringResource(R.string.grade_easy), maxLines = 1)
                            }
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun MetricPillCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
