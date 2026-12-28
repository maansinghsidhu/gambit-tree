package com.northfield.gambittree.domain

import kotlin.math.abs

object ChessBoardEngine {
    private val knightOffsets = listOf(
        1 to 2, 2 to 1, 2 to -1, 1 to -2,
        -1 to -2, -2 to -1, -2 to 1, -1 to 2,
    )
    private val bishopDirs = listOf(1 to 1, 1 to -1, -1 to 1, -1 to -1)
    private val rookDirs = listOf(1 to 0, -1 to 0, 0 to 1, 0 to -1)
    private val kingOffsets = bishopDirs + rookDirs
    private val promoPieces = listOf(
        PieceType.QUEEN,
        PieceType.ROOK,
        PieceType.BISHOP,
        PieceType.KNIGHT,
    )

    fun legalMoves(position: ChessPosition): List<ChessMove> {
        val pseudo = generatePseudoMoves(position)
        val result = ArrayList<ChessMove>(pseudo.size)
        for (move in pseudo) {
            val next = applyMoveUnchecked(position, move)
            if (!isKingInCheck(next, position.turn)) {
                result.add(move)
            }
        }
        return result
    }

    fun isLegalMove(position: ChessPosition, move: ChessMove): Boolean =
        legalMoves(position).any { it == move }

    fun applyMove(position: ChessPosition, move: ChessMove): ChessPosition {
        require(isLegalMove(position, move)) {
            "Illegal move ${move.uci} for FEN ${position.toFen()}"
        }
        return applyMoveUnchecked(position, move)
    }

    fun gameStatus(position: ChessPosition): GameStatus {
        val inCheck = isKingInCheck(position, position.turn)
        val hasMoves = legalMoves(position).isNotEmpty()
        return when {
            !hasMoves && inCheck -> GameStatus.CHECKMATE
            !hasMoves -> GameStatus.STALEMATE
            inCheck -> GameStatus.CHECK
            else -> GameStatus.ONGOING
        }
    }

    fun isKingInCheck(position: ChessPosition, color: PieceColor): Boolean {
        val kingSq = findKing(position, color) ?: return false
        return isSquareAttacked(position, kingSq, color.opposite())
    }

    fun isSquareAttacked(position: ChessPosition, target: Square, byColor: PieceColor): Boolean {
        if (isAttackedByPawnOrKnight(position, target, byColor)) return true
        if (isAttackedByKing(position, target, byColor)) return true
        return isAttackedBySliders(position, target, byColor)
    }

    fun moveToSan(position: ChessPosition, move: ChessMove): String {
        val piece = position.pieceAt(move.from)
            ?: error("No piece on ${move.from.algebraic}")
        val legal = legalMoves(position)
        require(move in legal) { "Illegal move ${move.uci}" }

        val sb = StringBuilder()
        if (piece.type == PieceType.KING && abs(move.to.file - move.from.file) == 2) {
            sb.append(if (move.to.file == 6) "O-O" else "O-O-O")
        } else {
            val isCapture = position.pieceAt(move.to) != null ||
                (piece.type == PieceType.PAWN && move.to == position.enPassant)
            appendSanBody(sb, piece, move, isCapture, legal, position)
        }
        val next = applyMoveUnchecked(position, move)
        when (gameStatus(next)) {
            GameStatus.CHECKMATE -> sb.append('#')
            GameStatus.CHECK -> sb.append('+')
            else -> Unit
        }
        return sb.toString()
    }

    fun parseSan(position: ChessPosition, sanRaw: String): ChessMove? {
        val cleaned = sanRaw.trim().trimEnd('+', '#', '!', '?')
        if (cleaned.isEmpty()) return null
        val legal = legalMoves(position)
        if (cleaned == "O-O" || cleaned == "0-0") {
            val rank = if (position.turn == PieceColor.WHITE) 0 else 7
            return legal.firstOrNull {
                position.pieceAt(it.from)?.type == PieceType.KING &&
                    it.from == Square(4, rank) &&
                    it.to == Square(6, rank)
            }
        }
        if (cleaned == "O-O-O" || cleaned == "0-0-0") {
            val rank = if (position.turn == PieceColor.WHITE) 0 else 7
            return legal.firstOrNull {
                position.pieceAt(it.from)?.type == PieceType.KING &&
                    it.from == Square(4, rank) &&
                    it.to == Square(2, rank)
            }
        }
        return matchPieceOrPawnSan(position, cleaned, legal)
    }

    private fun appendSanBody(
        sb: StringBuilder,
        piece: Piece,
        move: ChessMove,
        isCapture: Boolean,
        legal: List<ChessMove>,
        position: ChessPosition,
    ) {
        if (piece.type == PieceType.PAWN) {
            if (isCapture) {
                sb.append('a' + move.from.file)
                sb.append('x')
            }
            sb.append(move.to.algebraic)
            move.promotion?.let { promo ->
                sb.append('=')
                sb.append(promo.fenChar)
            }
            return
        }
        sb.append(piece.type.fenChar)
        val peers = legal.filter {
            it.to == move.to && it.from != move.from && position.pieceAt(it.from) == piece
        }
        if (peers.isNotEmpty()) {
            val sameFile = peers.any { it.from.file == move.from.file }
            val sameRank = peers.any { it.from.rank == move.from.rank }
            if (!sameFile) {
                sb.append('a' + move.from.file)
            } else if (!sameRank) {
                sb.append('1' + move.from.rank)
            } else {
                sb.append(move.from.algebraic)
            }
        }
        if (isCapture) sb.append('x')
        sb.append(move.to.algebraic)
    }

    private fun matchPieceOrPawnSan(
        position: ChessPosition,
        cleaned: String,
        legal: List<ChessMove>,
    ): ChessMove? {
        val (body, promo) = extractPromotion(cleaned) ?: return null
        val first = body.firstOrNull() ?: return null
        val targetType = when (first) {
            'N' -> PieceType.KNIGHT
            'B' -> PieceType.BISHOP
            'R' -> PieceType.ROOK
            'Q' -> PieceType.QUEEN
            'K' -> PieceType.KING
            else -> PieceType.PAWN
        }
        val withoutPiece = if (targetType == PieceType.PAWN) body else body.drop(1)
        val noCapture = withoutPiece.replace("x", "")
        if (noCapture.length < 2) return null
        val dest = Square.fromAlgebraic(noCapture.takeLast(2)) ?: return null
        val disambig = noCapture.dropLast(2)
        val reqFile = disambig.firstOrNull { it in 'a'..'h' }?.let { it - 'a' }
        val reqRank = disambig.firstOrNull { it in '1'..'8' }?.let { it - '1' }

        return legal.firstOrNull { move ->
            val p = position.pieceAt(move.from)
            p?.type == targetType &&
                move.to == dest &&
                move.promotion == promo &&
                (reqFile == null || move.from.file == reqFile) &&
                (reqRank == null || move.from.rank == reqRank)
        }
    }

    private fun extractPromotion(cleaned: String): Pair<String, PieceType?>? {
        val eqIdx = cleaned.indexOf('=')
        if (eqIdx >= 0 && eqIdx + 1 < cleaned.length) {
            val promo = promoFromChar(cleaned[eqIdx + 1].uppercaseChar()) ?: return null
            return cleaned.substring(0, eqIdx) to promo
        }
        if (cleaned.length >= 3 &&
            cleaned.last() in listOf('Q', 'R', 'B', 'N') &&
            cleaned[cleaned.length - 2] in '1'..'8'
        ) {
            val promo = promoFromChar(cleaned.last()) ?: return null
            return cleaned.dropLast(1) to promo
        }
        return cleaned to null
    }

    private fun promoFromChar(ch: Char): PieceType? = when (ch) {
        'Q' -> PieceType.QUEEN
        'R' -> PieceType.ROOK
        'B' -> PieceType.BISHOP
        'N' -> PieceType.KNIGHT
        else -> null
    }

    private fun generatePseudoMoves(position: ChessPosition): List<ChessMove> {
        val moves = ArrayList<ChessMove>(48)
        for (idx in 0 until 64) {
            val piece = position.board[idx] ?: continue
            if (piece.color != position.turn) continue
            val sq = Square.fromIndex(idx)
            when (piece.type) {
                PieceType.PAWN -> addPawnMoves(position, sq, piece.color, moves)
                PieceType.KNIGHT -> addJumpMoves(position, sq, piece.color, knightOffsets, moves)
                PieceType.BISHOP -> addSliderMoves(position, sq, piece.color, bishopDirs, moves)
                PieceType.ROOK -> addSliderMoves(position, sq, piece.color, rookDirs, moves)
                PieceType.QUEEN -> addSliderMoves(position, sq, piece.color, kingOffsets, moves)
                PieceType.KING -> addKingMoves(position, sq, piece.color, moves)
            }
        }
        return moves
    }

    private fun addPawnMoves(
        position: ChessPosition,
        sq: Square,
        color: PieceColor,
        out: MutableList<ChessMove>,
    ) {
        val dir = if (color == PieceColor.WHITE) 1 else -1
        val startRank = if (color == PieceColor.WHITE) 1 else 6
        val promoRank = if (color == PieceColor.WHITE) 7 else 0
        val oneRank = sq.rank + dir
        if (oneRank in 0..7) {
            val forward = Square(sq.file, oneRank)
            if (position.pieceAt(forward) == null) {
                addPawnStep(sq, forward, oneRank == promoRank, out)
                if (sq.rank == startRank) {
                    val twoForward = Square(sq.file, sq.rank + dir * 2)
                    if (position.pieceAt(twoForward) == null) {
                        out.add(ChessMove(sq, twoForward))
                    }
                }
            }
            for (df in listOf(-1, 1)) {
                val cf = sq.file + df
                if (cf !in 0..7) continue
                val target = Square(cf, oneRank)
                val victim = position.pieceAt(target)
                if ((victim != null && victim.color != color) || target == position.enPassant) {
                    addPawnStep(sq, target, oneRank == promoRank, out)
                }
            }
        }
    }

    private fun addPawnStep(
        from: Square,
        to: Square,
        isPromo: Boolean,
        out: MutableList<ChessMove>,
    ) {
        if (isPromo) {
            for (promo in promoPieces) out.add(ChessMove(from, to, promo))
        } else {
            out.add(ChessMove(from, to))
        }
    }

    private fun addJumpMoves(
        position: ChessPosition,
        sq: Square,
        color: PieceColor,
        offsets: List<Pair<Int, Int>>,
        out: MutableList<ChessMove>,
    ) {
        for ((df, dr) in offsets) {
            val nf = sq.file + df
            val nr = sq.rank + dr
            if (nf !in 0..7 || nr !in 0..7) continue
            val dest = Square(nf, nr)
            val occ = position.pieceAt(dest)
            if (occ == null || occ.color != color) {
                out.add(ChessMove(sq, dest))
            }
        }
    }

    private fun addSliderMoves(
        position: ChessPosition,
        sq: Square,
        color: PieceColor,
        dirs: List<Pair<Int, Int>>,
        out: MutableList<ChessMove>,
    ) {
        for ((df, dr) in dirs) {
            var nf = sq.file + df
            var nr = sq.rank + dr
            while (nf in 0..7 && nr in 0..7) {
                val dest = Square(nf, nr)
                val occ = position.pieceAt(dest)
                if (occ == null) {
                    out.add(ChessMove(sq, dest))
                } else {
                    if (occ.color != color) out.add(ChessMove(sq, dest))
                    break
                }
                nf += df
                nr += dr
            }
        }
    }

    private fun addKingMoves(
        position: ChessPosition,
        sq: Square,
        color: PieceColor,
        out: MutableList<ChessMove>,
    ) {
        addJumpMoves(position, sq, color, kingOffsets, out)
        val homeRank = if (color == PieceColor.WHITE) 0 else 7
        if (sq != Square(4, homeRank) || isSquareAttacked(position, sq, color.opposite())) return

        val canKingSide = if (color == PieceColor.WHITE) {
            position.castling.whiteKingSide
        } else {
            position.castling.blackKingSide
        }
        val canQueenSide = if (color == PieceColor.WHITE) {
            position.castling.whiteQueenSide
        } else {
            position.castling.blackQueenSide
        }
        if (canKingSide && canCastleSide(position, color, homeRank, kingSide = true)) {
            out.add(ChessMove(sq, Square(6, homeRank)))
        }
        if (canQueenSide && canCastleSide(position, color, homeRank, kingSide = false)) {
            out.add(ChessMove(sq, Square(2, homeRank)))
        }
    }

    private fun canCastleSide(
        position: ChessPosition,
        color: PieceColor,
        homeRank: Int,
        kingSide: Boolean,
    ): Boolean {
        val rookFile = if (kingSide) 7 else 0
        val emptyFiles = if (kingSide) listOf(5, 6) else listOf(1, 2, 3)
        val passFiles = if (kingSide) listOf(5, 6) else listOf(2, 3)
        if (position.pieceAt(rookFile, homeRank) != Piece(color, PieceType.ROOK)) return false
        if (emptyFiles.any { position.pieceAt(it, homeRank) != null }) return false
        return passFiles.none { isSquareAttacked(position, Square(it, homeRank), color.opposite()) }
    }

    private fun applyMoveUnchecked(position: ChessPosition, move: ChessMove): ChessPosition {
        val nextBoard = position.board.toMutableList()
        val moving = nextBoard[move.from.index]
            ?: error("No piece at ${move.from.algebraic}")
        val captured = nextBoard[move.to.index]

        nextBoard[move.from.index] = null
        val placed = if (move.promotion != null) Piece(moving.color, move.promotion) else moving
        nextBoard[move.to.index] = placed

        if (moving.type == PieceType.PAWN && move.to == position.enPassant) {
            val capturedPawnRank = if (moving.color == PieceColor.WHITE) move.to.rank - 1 else move.to.rank + 1
            nextBoard[Square(move.to.file, capturedPawnRank).index] = null
        }

        if (moving.type == PieceType.KING && abs(move.to.file - move.from.file) == 2) {
            val rank = move.from.rank
            val (rookFromFile, rookToFile) = if (move.to.file == 6) 7 to 5 else 0 to 3
            nextBoard[Square(rookToFile, rank).index] = nextBoard[Square(rookFromFile, rank).index]
            nextBoard[Square(rookFromFile, rank).index] = null
        }

        val nextEp = if (moving.type == PieceType.PAWN && abs(move.to.rank - move.from.rank) == 2) {
            Square(move.from.file, (move.from.rank + move.to.rank) / 2)
        } else {
            null
        }

        val nextCastling = updateCastling(position.castling, moving, move.from, move.to)
        val resetHalfmove = moving.type == PieceType.PAWN ||
            captured != null ||
            (moving.type == PieceType.PAWN && move.to == position.enPassant)
        val nextHalfmove = if (resetHalfmove) 0 else position.halfmoveClock + 1
        val nextFullmove = if (position.turn == PieceColor.BLACK) {
            position.fullmoveNumber + 1
        } else {
            position.fullmoveNumber
        }

        return ChessPosition(
            board = nextBoard,
            turn = position.turn.opposite(),
            castling = nextCastling,
            enPassant = nextEp,
            halfmoveClock = nextHalfmove,
            fullmoveNumber = nextFullmove,
        )
    }

    private fun updateCastling(
        current: CastlingRights,
        moving: Piece,
        from: Square,
        to: Square,
    ): CastlingRights {
        var wk = current.whiteKingSide
        var wq = current.whiteQueenSide
        var bk = current.blackKingSide
        var bq = current.blackQueenSide

        if (moving.type == PieceType.KING) {
            if (moving.color == PieceColor.WHITE) {
                wk = false
                wq = false
            } else {
                bk = false
                bq = false
            }
        }
        if (from == Square(0, 0) || to == Square(0, 0)) wq = false
        if (from == Square(7, 0) || to == Square(7, 0)) wk = false
        if (from == Square(0, 7) || to == Square(0, 7)) bq = false
        if (from == Square(7, 7) || to == Square(7, 7)) bk = false
        return CastlingRights(wk, wq, bk, bq)
    }

    private fun findKing(position: ChessPosition, color: PieceColor): Square? {
        for (idx in 0 until 64) {
            if (position.board[idx] == Piece(color, PieceType.KING)) {
                return Square.fromIndex(idx)
            }
        }
        return null
    }

    private fun isAttackedByPawnOrKnight(
        position: ChessPosition,
        target: Square,
        byColor: PieceColor,
    ): Boolean {
        val pawnAttackRank = if (byColor == PieceColor.WHITE) target.rank - 1 else target.rank + 1
        if (pawnAttackRank in 0..7) {
            for (df in listOf(-1, 1)) {
                val p = position.pieceAt(target.file + df, pawnAttackRank)
                if (p == Piece(byColor, PieceType.PAWN)) return true
            }
        }
        for ((df, dr) in knightOffsets) {
            val p = position.pieceAt(target.file + df, target.rank + dr)
            if (p == Piece(byColor, PieceType.KNIGHT)) return true
        }
        return false
    }

    private fun isAttackedByKing(
        position: ChessPosition,
        target: Square,
        byColor: PieceColor,
    ): Boolean {
        for ((df, dr) in kingOffsets) {
            val p = position.pieceAt(target.file + df, target.rank + dr)
            if (p == Piece(byColor, PieceType.KING)) return true
        }
        return false
    }

    private fun isAttackedBySliders(
        position: ChessPosition,
        target: Square,
        byColor: PieceColor,
    ): Boolean {
        for ((df, dr) in bishopDirs) {
            if (hitsSlider(position, target, df, dr, byColor, PieceType.BISHOP)) return true
        }
        for ((df, dr) in rookDirs) {
            if (hitsSlider(position, target, df, dr, byColor, PieceType.ROOK)) return true
        }
        return false
    }

    private fun hitsSlider(
        position: ChessPosition,
        origin: Square,
        df: Int,
        dr: Int,
        byColor: PieceColor,
        matchType: PieceType,
    ): Boolean {
        var f = origin.file + df
        var r = origin.rank + dr
        while (f in 0..7 && r in 0..7) {
            val p = position.pieceAt(f, r)
            if (p != null) {
                return p.color == byColor && (p.type == matchType || p.type == PieceType.QUEEN)
            }
            f += df
            r += dr
        }
        return false
    }
}
