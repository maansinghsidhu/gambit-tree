package com.northfield.gambittree.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.northfield.gambittree.R
import com.northfield.gambittree.domain.ParsedPgnNode
import com.northfield.gambittree.domain.PgnCodec
import com.northfield.gambittree.domain.Sm2State
import com.northfield.gambittree.ui.theme.JetBrainsMono
import kotlin.math.max

private data class PositionedTreeNode(
    val node: ParsedPgnNode,
    val x: Float,
    val y: Float,
    val parentPos: Offset?,
)

@Composable
fun VariationTreeCanvas(
    nodes: List<ParsedPgnNode>,
    selectedNodeId: String?,
    collapsedNodeIds: Set<String>,
    transpositionNodeIds: Set<String>,
    srsStats: Map<String, Sm2State>,
    onSelectNode: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val textMeasurer = rememberTextMeasurer()
    var scale by remember { mutableFloatStateOf(1f) }
    var pan by remember { mutableStateOf(Offset.Zero) }
    val transformState = rememberTransformableState { zoomChange, panChange, _ ->
        scale = (scale * zoomChange).coerceIn(0.65f, 2.2f)
        pan += panChange
    }

    val layoutNodes = remember(nodes, collapsedNodeIds) {
        layoutTree(nodes, collapsedNodeIds)
    }

    val primaryColor = MaterialTheme.colorScheme.primary
    val onPrimary = MaterialTheme.colorScheme.onPrimary
    val effScale = scale * (LocalDensity.current.density * 0.65f).coerceAtLeast(1f)
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val surfaceHigh = MaterialTheme.colorScheme.surfaceContainerHigh
    val onSurface = MaterialTheme.colorScheme.onSurface
    val outline = MaterialTheme.colorScheme.outline
    val tertiary = MaterialTheme.colorScheme.tertiary
    val desc = stringResource(R.string.cd_variation_tree_graph, layoutNodes.size)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(148.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .border(1.dp, outline.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
            .testTag("variation_tree_canvas")
            .semantics { contentDescription = desc }
            .transformable(transformState)
            .pointerInput(layoutNodes, effScale, pan) {
                detectTapGestures { tap ->
                    val hit = layoutNodes.firstOrNull { item ->
                        val screenX = item.x * effScale + pan.x
                        val screenY = item.y * effScale + pan.y
                        val w = 74f * effScale
                        val h = 34f * effScale
                        tap.x in screenX..(screenX + w) && tap.y in screenY..(screenY + h)
                    }
                    if (hit != null) {
                        onSelectNode(hit.node.id)
                    }
                }
            },
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val nodeW = 74f * effScale
            val nodeH = 34f * effScale
            for (item in layoutNodes) {
                val p = item.parentPos ?: continue
                val startX = (p.x + 74f) * effScale + pan.x
                val startY = (p.y + 17f) * effScale + pan.y
                val endX = item.x * effScale + pan.x
                val endY = item.y * effScale + pan.y
                drawLine(
                    color = if (item.node.isMainline) primaryColor else secondaryColor.copy(alpha = 0.75f),
                    start = Offset(startX, startY),
                    end = Offset(endX, endY),
                    strokeWidth = (if (item.node.isMainline) 3f else 2f) * effScale,
                )
            }

            for (item in layoutNodes) {
                val left = item.x * effScale + pan.x
                val top = item.y * effScale + pan.y
                if (isOutsideBounds(left, top, nodeW, nodeH, size)) continue
                val isSelected = item.node.id == selectedNodeId
                val bg = when {
                    isSelected -> primaryColor
                    item.node.isMainline -> surfaceHigh
                    else -> surfaceHigh.copy(alpha = 0.75f)
                }
                val fg = if (isSelected) onPrimary else onSurface
                drawRoundRect(
                    color = bg,
                    topLeft = Offset(left, top),
                    size = Size(nodeW, nodeH),
                    cornerRadius = CornerRadius(10f * effScale, 10f * effScale),
                )
                drawRoundRect(
                    color = if (isSelected) primaryColor else outline.copy(alpha = 0.45f),
                    topLeft = Offset(left, top),
                    size = Size(nodeW, nodeH),
                    cornerRadius = CornerRadius(10f * effScale, 10f * effScale),
                    style = Stroke(width = (if (isSelected) 2.2f else 1f) * effScale),
                )
                val nag = PgnCodec.formatNagDisplay(item.node.nag)
                val label = "${item.node.san}$nag"
                drawText(
                    textMeasurer = textMeasurer,
                    text = label.take(7),
                    topLeft = Offset(left + 10f * effScale, top + 9f * effScale),
                    style = TextStyle(
                        fontFamily = JetBrainsMono,
                        fontSize = (10.5f * scale).coerceIn(8f, 16f).sp,
                        fontWeight = FontWeight.SemiBold,
                        color = fg,
                    ),
                )
                val isTrans = item.node.id in transpositionNodeIds
                val stat = srsStats[item.node.id]
                if (isTrans) {
                    drawCircle(
                        color = tertiary,
                        radius = 4f * effScale,
                        center = Offset(left + nodeW - 8f * effScale, top + 8f * effScale),
                    )
                } else if (stat != null && stat.repetitions > 0) {
                    drawCircle(
                        color = secondaryColor,
                        radius = 4f * effScale,
                        center = Offset(left + nodeW - 8f * effScale, top + 8f * effScale),
                    )
                }
            }
        }
    }
}

private fun isOutsideBounds(
    left: Float,
    top: Float,
    nodeW: Float,
    nodeH: Float,
    viewport: Size,
): Boolean = left > viewport.width || top > viewport.height || left + nodeW < 0 || top + nodeH < 0

private fun layoutTree(
    nodes: List<ParsedPgnNode>,
    collapsedIds: Set<String>,
): List<PositionedTreeNode> {
    if (nodes.isEmpty()) return emptyList()
    val childrenMap = nodes.groupBy { it.parentId }
        .mapValues { (_, list) ->
            list.sortedWith(compareByDescending<ParsedPgnNode> { it.isMainline }.thenBy { it.sortOrder })
        }
    val positioned = mutableListOf<PositionedTreeNode>()
    var nextRow = 0

    fun dfs(node: ParsedPgnNode, col: Int, parentOffset: Offset?): Int {
        val x = 18f + col * 92f
        val y = 16f + nextRow * 46f
        val offset = Offset(x, y)
        positioned.add(PositionedTreeNode(node, x, y, parentOffset))
        val myRow = nextRow
        if (node.id in collapsedIds) {
            nextRow++
            return myRow
        }
        val kids = childrenMap[node.id].orEmpty()
        if (kids.isEmpty()) {
            nextRow++
        } else {
            kids.forEachIndexed { idx, child ->
                if (idx > 0) nextRow = max(nextRow, myRow + idx)
                dfs(child, col + 1, offset)
            }
        }
        return myRow
    }

    val roots = childrenMap[null].orEmpty()
    roots.forEach { root ->
        dfs(root, 0, null)
    }
    return positioned
}
