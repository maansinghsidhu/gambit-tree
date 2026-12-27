package com.northfield.gambittree.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.northfield.gambittree.R
import com.northfield.gambittree.domain.ArrowRole
import com.northfield.gambittree.domain.BoardArrow
import com.northfield.gambittree.domain.ChessPosition
import com.northfield.gambittree.domain.Piece
import com.northfield.gambittree.domain.PieceColor
import com.northfield.gambittree.domain.PieceType
import com.northfield.gambittree.domain.Square
import com.northfield.gambittree.ui.theme.BoardArrowMainline
import com.northfield.gambittree.ui.theme.BoardArrowSideline
import com.northfield.gambittree.ui.theme.BoardArrowUser
import com.northfield.gambittree.ui.theme.BoardArrowWarning
import com.northfield.gambittree.ui.theme.BoardDarkSquare
import com.northfield.gambittree.ui.theme.BoardHighlightLastMove
import com.northfield.gambittree.ui.theme.BoardHighlightSelected
import com.northfield.gambittree.ui.theme.BoardLightSquare
import com.northfield.gambittree.ui.theme.JetBrainsMono
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

@Composable
fun ChessBoardCanvas(
    position: ChessPosition,
    isFlipped: Boolean,
    showCoordinates: Boolean,
    selectedSquare: Square?,
    legalTargets: Set<Square>,
    lastMoveFrom: Square?,
    lastMoveTo: Square?,
    arrows: List<BoardArrow>,
    isArrowDrawMode: Boolean,
    onSquareTap: (Square) -> Unit,
    onDragAction: (Square, Square) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current
    val textMeasurer = rememberTextMeasurer()
    var dragStartSquare by remember { mutableStateOf<Square?>(null) }
    var dragCurrentOffset by remember { mutableStateOf<Offset?>(null) }
    val boardDescription = stringResource(
        R.string.cd_chess_board,
        if (position.turn == PieceColor.WHITE) {
            stringResource(R.string.side_white)
        } else {
            stringResource(R.string.side_black)
        },
    )

    BoxWithConstraints(
        modifier = modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(10.dp))
            .border(1.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
            .testTag("chess_board_canvas")
            .semantics { contentDescription = boardDescription },
    ) {
        val boardWidthPx = constraints.maxWidth.toFloat().coerceAtLeast(1f)
        val sqSizePx = boardWidthPx / 8f

        fun offsetToSquare(offset: Offset): Square? {
            val col = (offset.x / sqSizePx).toInt().coerceIn(0, 7)
            val row = (offset.y / sqSizePx).toInt().coerceIn(0, 7)
            val file = if (isFlipped) 7 - col else col
            val rank = if (isFlipped) row else 7 - row
            return Square(file, rank)
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(isFlipped, isArrowDrawMode) {
                    awaitPointerEventScope {
                        while (true) {
                            val down = awaitPointerEvent(PointerEventPass.Initial)
                                .changes.firstOrNull { it.pressed } ?: continue
                            val startPos = down.position
                            val startSq = offsetToSquare(startPos)
                            var movedFar = false
                            var lastPos = startPos
                            while (true) {
                                val event = awaitPointerEvent(PointerEventPass.Initial)
                                val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                lastPos = change.position
                                if (hypot(lastPos.x - startPos.x, lastPos.y - startPos.y) > sqSizePx * 0.35f) {
                                    movedFar = true
                                    dragStartSquare = startSq
                                    dragCurrentOffset = lastPos
                                }
                                if (!change.pressed) {
                                    if (movedFar && startSq != null) {
                                        val endSq = offsetToSquare(lastPos)
                                        if (endSq != null && endSq != startSq) {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onDragAction(startSq, endSq)
                                        }
                                    }
                                    dragStartSquare = null
                                    dragCurrentOffset = null
                                    break
                                }
                            }
                        }
                    }
                },
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cell = size.width / 8f
                drawSquares(
                    cell = cell,
                    isFlipped = isFlipped,
                    selectedSquare = selectedSquare,
                    lastMoveFrom = lastMoveFrom,
                    lastMoveTo = lastMoveTo,
                    showCoordinates = showCoordinates,
                    textMeasurer = textMeasurer,
                )
                drawLegalMarkers(
                    cell = cell,
                    isFlipped = isFlipped,
                    position = position,
                    legalTargets = legalTargets,
                )
                drawPieces(
                    cell = cell,
                    isFlipped = isFlipped,
                    position = position,
                    hiddenSquare = if (!isArrowDrawMode) dragStartSquare else null,
                )
                drawVariationArrows(
                    cell = cell,
                    isFlipped = isFlipped,
                    arrows = arrows,
                )
                val activeDragStart = dragStartSquare
                val activeDragPos = dragCurrentOffset
                if (activeDragStart != null && activeDragPos != null) {
                    if (isArrowDrawMode) {
                        val endSq = offsetToSquare(activeDragPos)
                        if (endSq != null && endSq != activeDragStart) {
                            drawSingleArrow(
                                from = activeDragStart,
                                to = endSq,
                                color = BoardArrowUser,
                                cell = cell,
                                isFlipped = isFlipped,
                            )
                        }
                    } else {
                        position.pieceAt(activeDragStart)?.let { draggedPiece ->
                            drawPieceAt(
                                piece = draggedPiece,
                                center = activeDragPos,
                                cellSize = cell * 1.12f,
                            )
                        }
                    }
                }
            }

            // Accessible deterministic square grid for tap-to-move, talkback & E2E
            Column(modifier = Modifier.fillMaxSize()) {
                for (row in 0..7) {
                    val rank = if (isFlipped) row else 7 - row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                    ) {
                        for (col in 0..7) {
                            val file = if (isFlipped) 7 - col else col
                            val sq = Square(file, rank)
                            val sqPiece = position.pieceAt(sq)
                            val sqDesc = if (sqPiece != null) {
                                "${sq.algebraic} ${sqPiece.color.name.lowercase()} ${sqPiece.type.name.lowercase()}"
                            } else {
                                sq.algebraic
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .testTag("board_sq_${sq.algebraic}")
                                    .semantics { contentDescription = sqDesc }
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null,
                                    ) {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onSquareTap(sq)
                                    },
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawSquares(
    cell: Float,
    isFlipped: Boolean,
    selectedSquare: Square?,
    lastMoveFrom: Square?,
    lastMoveTo: Square?,
    showCoordinates: Boolean,
    textMeasurer: TextMeasurer,
) {
    for (row in 0..7) {
        val rank = if (isFlipped) row else 7 - row
        for (col in 0..7) {
            val file = if (isFlipped) 7 - col else col
            val isLight = (file + rank) % 2 == 1
            val sq = Square(file, rank)
            val topLeft = Offset(col * cell, row * cell)
            drawRect(
                color = if (isLight) BoardLightSquare else BoardDarkSquare,
                topLeft = topLeft,
                size = Size(cell, cell),
            )
            if (sq == lastMoveFrom || sq == lastMoveTo) {
                drawRect(color = BoardHighlightLastMove, topLeft = topLeft, size = Size(cell, cell))
            }
            if (sq == selectedSquare) {
                drawRect(color = BoardHighlightSelected, topLeft = topLeft, size = Size(cell, cell))
            }
            if (showCoordinates) {
                val labelColor = if (isLight) Color(0xFF5D412A) else Color(0xFFF6EFE2)
                if (col == 0) {
                    drawText(
                        textMeasurer = textMeasurer,
                        text = ('1' + rank).toString(),
                        topLeft = Offset(topLeft.x + cell * 0.06f, topLeft.y + cell * 0.04f),
                        style = TextStyle(
                            fontFamily = JetBrainsMono,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = labelColor,
                        ),
                    )
                }
                if (row == 7) {
                    drawText(
                        textMeasurer = textMeasurer,
                        text = ('a' + file).toString(),
                        topLeft = Offset(topLeft.x + cell * 0.78f, topLeft.y + cell * 0.74f),
                        style = TextStyle(
                            fontFamily = JetBrainsMono,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = labelColor,
                        ),
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawLegalMarkers(
    cell: Float,
    isFlipped: Boolean,
    position: ChessPosition,
    legalTargets: Set<Square>,
) {
    val dotColor = Color(0x992F6347)
    for (sq in legalTargets) {
        val center = squareCenter(sq, cell, isFlipped)
        if (position.pieceAt(sq) != null) {
            drawCircle(
                color = dotColor,
                radius = cell * 0.42f,
                center = center,
                style = Stroke(width = cell * 0.09f),
            )
        } else {
            drawCircle(
                color = dotColor,
                radius = cell * 0.16f,
                center = center,
            )
        }
    }
}

private fun DrawScope.drawPieces(
    cell: Float,
    isFlipped: Boolean,
    position: ChessPosition,
    hiddenSquare: Square?,
) {
    for (idx in 0 until 64) {
        val piece = position.board[idx] ?: continue
        val sq = Square.fromIndex(idx)
        if (sq == hiddenSquare) continue
        drawPieceAt(piece, squareCenter(sq, cell, isFlipped), cell)
    }
}

private fun DrawScope.drawPieceAt(piece: Piece, center: Offset, cellSize: Float) {
    val fill = if (piece.color == PieceColor.WHITE) Color(0xFFFCF9F2) else Color(0xFF1F2329)
    val stroke = if (piece.color == PieceColor.WHITE) Color(0xFF2B2118) else Color(0xFFE7DFD1)
    val detail = if (piece.color == PieceColor.WHITE) Color(0xFF5A4331) else Color(0xFFC9BEA8)
    val s = cellSize * 0.38f
    val strokeStyle = Stroke(width = (cellSize * 0.036f).coerceAtLeast(1.5f), join = StrokeJoin.Round)

    val path = Path()
    when (piece.type) {
        PieceType.PAWN -> {
            drawCircle(fill, radius = s * 0.36f, center = Offset(center.x, center.y - s * 0.42f))
            drawCircle(stroke, radius = s * 0.36f, center = Offset(center.x, center.y - s * 0.42f), style = strokeStyle)
            path.moveTo(center.x - s * 0.56f, center.y + s * 0.78f)
            path.lineTo(center.x + s * 0.56f, center.y + s * 0.78f)
            path.lineTo(center.x + s * 0.28f, center.y - s * 0.06f)
            path.lineTo(center.x - s * 0.28f, center.y - s * 0.06f)
            path.close()
        }
        PieceType.ROOK -> {
            path.moveTo(center.x - s * 0.62f, center.y + s * 0.78f)
            path.lineTo(center.x + s * 0.62f, center.y + s * 0.78f)
            path.lineTo(center.x + s * 0.46f, center.y + s * 0.44f)
            path.lineTo(center.x + s * 0.44f, center.y - s * 0.35f)
            path.lineTo(center.x + s * 0.58f, center.y - s * 0.35f)
            path.lineTo(center.x + s * 0.58f, center.y - s * 0.74f)
            path.lineTo(center.x + s * 0.26f, center.y - s * 0.74f)
            path.lineTo(center.x + s * 0.26f, center.y - s * 0.52f)
            path.lineTo(center.x + s * 0.08f, center.y - s * 0.52f)
            path.lineTo(center.x + s * 0.08f, center.y - s * 0.74f)
            path.lineTo(center.x - s * 0.08f, center.y - s * 0.74f)
            path.lineTo(center.x - s * 0.08f, center.y - s * 0.52f)
            path.lineTo(center.x - s * 0.26f, center.y - s * 0.52f)
            path.lineTo(center.x - s * 0.26f, center.y - s * 0.74f)
            path.lineTo(center.x - s * 0.58f, center.y - s * 0.74f)
            path.lineTo(center.x - s * 0.58f, center.y - s * 0.35f)
            path.lineTo(center.x - s * 0.44f, center.y - s * 0.35f)
            path.lineTo(center.x - s * 0.46f, center.y + s * 0.44f)
            path.close()
        }
        PieceType.KNIGHT -> {
            path.moveTo(center.x - s * 0.60f, center.y + s * 0.78f)
            path.lineTo(center.x + s * 0.62f, center.y + s * 0.78f)
            path.lineTo(center.x + s * 0.52f, center.y - s * 0.16f)
            path.lineTo(center.x + s * 0.24f, center.y - s * 0.68f)
            path.lineTo(center.x + s * 0.02f, center.y - s * 0.84f)
            path.lineTo(center.x - s * 0.16f, center.y - s * 0.60f)
            path.lineTo(center.x - s * 0.62f, center.y - s * 0.26f)
            path.lineTo(center.x - s * 0.48f, center.y + s * 0.04f)
            path.lineTo(center.x - s * 0.08f, center.y - s * 0.04f)
            path.lineTo(center.x - s * 0.42f, center.y + s * 0.48f)
            path.close()
        }
        PieceType.BISHOP -> {
            path.moveTo(center.x - s * 0.58f, center.y + s * 0.78f)
            path.lineTo(center.x + s * 0.58f, center.y + s * 0.78f)
            path.lineTo(center.x + s * 0.34f, center.y + s * 0.32f)
            path.lineTo(center.x + s * 0.42f, center.y - s * 0.18f)
            path.lineTo(center.x, center.y - s * 0.74f)
            path.lineTo(center.x - s * 0.42f, center.y - s * 0.18f)
            path.lineTo(center.x - s * 0.34f, center.y + s * 0.32f)
            path.close()
            drawCircle(fill, radius = s * 0.14f, center = Offset(center.x, center.y - s * 0.84f))
            drawCircle(stroke, radius = s * 0.14f, center = Offset(center.x, center.y - s * 0.84f), style = strokeStyle)
        }
        PieceType.QUEEN -> {
            path.moveTo(center.x - s * 0.60f, center.y + s * 0.78f)
            path.lineTo(center.x + s * 0.60f, center.y + s * 0.78f)
            path.lineTo(center.x + s * 0.74f, center.y - s * 0.46f)
            path.lineTo(center.x + s * 0.34f, center.y - s * 0.08f)
            path.lineTo(center.x + s * 0.24f, center.y - s * 0.66f)
            path.lineTo(center.x, center.y - s * 0.12f)
            path.lineTo(center.x - s * 0.24f, center.y - s * 0.66f)
            path.lineTo(center.x - s * 0.34f, center.y - s * 0.08f)
            path.lineTo(center.x - s * 0.74f, center.y - s * 0.46f)
            path.close()
            val tips = listOf(-0.74f to -0.52f, -0.24f to -0.72f, 0.24f to -0.72f, 0.74f to -0.52f)
            tips.forEach { (dx, dy) ->
                drawCircle(fill, radius = s * 0.11f, center = Offset(center.x + s * dx, center.y + s * dy))
                drawCircle(
                    stroke,
                    radius = s * 0.11f,
                    center = Offset(center.x + s * dx, center.y + s * dy),
                    style = strokeStyle,
                )
            }
        }
        PieceType.KING -> {
            drawLine(
                color = detail,
                start = Offset(center.x, center.y - s * 0.94f),
                end = Offset(center.x, center.y - s * 0.48f),
                strokeWidth = cellSize * 0.055f,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = detail,
                start = Offset(center.x - s * 0.22f, center.y - s * 0.74f),
                end = Offset(center.x + s * 0.22f, center.y - s * 0.74f),
                strokeWidth = cellSize * 0.055f,
                cap = StrokeCap.Round,
            )
            path.moveTo(center.x - s * 0.60f, center.y + s * 0.78f)
            path.lineTo(center.x + s * 0.60f, center.y + s * 0.78f)
            path.lineTo(center.x + s * 0.72f, center.y - s * 0.18f)
            path.lineTo(center.x + s * 0.30f, center.y - s * 0.46f)
            path.lineTo(center.x, center.y - s * 0.22f)
            path.lineTo(center.x - s * 0.30f, center.y - s * 0.46f)
            path.lineTo(center.x - s * 0.72f, center.y - s * 0.18f)
            path.close()
        }
    }
    drawPath(path = path, color = fill, style = Fill)
    drawPath(path = path, color = stroke, style = strokeStyle)
    if (piece.type == PieceType.BISHOP) {
        drawLine(
            color = detail,
            start = Offset(center.x - s * 0.14f, center.y - s * 0.22f),
            end = Offset(center.x + s * 0.14f, center.y + s * 0.06f),
            strokeWidth = cellSize * 0.03f,
            cap = StrokeCap.Round,
        )
    }
}

private fun DrawScope.drawVariationArrows(
    cell: Float,
    isFlipped: Boolean,
    arrows: List<BoardArrow>,
) {
    for (arrow in arrows) {
        val from = Square.fromAlgebraic(arrow.fromUci.take(2)) ?: continue
        val to = Square.fromAlgebraic(arrow.toUci.take(2)) ?: continue
        val color = when (arrow.role) {
            ArrowRole.MAINLINE -> BoardArrowMainline
            ArrowRole.SIDELINE -> BoardArrowSideline
            ArrowRole.WARNING -> BoardArrowWarning
            ArrowRole.USER -> BoardArrowUser
        }
        drawSingleArrow(from, to, color, cell, isFlipped)
    }
}

private fun DrawScope.drawSingleArrow(
    from: Square,
    to: Square,
    color: Color,
    cell: Float,
    isFlipped: Boolean,
) {
    val start = squareCenter(from, cell, isFlipped)
    val end = squareCenter(to, cell, isFlipped)
    val angle = atan2(end.y - start.y, end.x - start.x)
    val headLen = cell * 0.30f
    val shaftEnd = Offset(
        x = end.x - headLen * 0.65f * cos(angle),
        y = end.y - headLen * 0.65f * sin(angle),
    )
    drawLine(
        color = color,
        start = start,
        end = shaftEnd,
        strokeWidth = cell * 0.13f,
        cap = StrokeCap.Round,
    )
    val wingAngle = Math.toRadians(28.0).toFloat()
    val p1 = Offset(
        x = end.x - headLen * cos(angle - wingAngle),
        y = end.y - headLen * sin(angle - wingAngle),
    )
    val p2 = Offset(
        x = end.x - headLen * cos(angle + wingAngle),
        y = end.y - headLen * sin(angle + wingAngle),
    )
    val head = Path().apply {
        moveTo(end.x, end.y)
        lineTo(p1.x, p1.y)
        lineTo(p2.x, p2.y)
        close()
    }
    drawPath(head, color = color, style = Fill)
}

private fun squareCenter(sq: Square, cell: Float, isFlipped: Boolean): Offset {
    val col = if (isFlipped) 7 - sq.file else sq.file
    val row = if (isFlipped) sq.rank else 7 - sq.rank
    return Offset((col + 0.5f) * cell, (row + 0.5f) * cell)
}
