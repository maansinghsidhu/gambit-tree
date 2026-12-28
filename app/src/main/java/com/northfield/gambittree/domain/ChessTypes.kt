package com.northfield.gambittree.domain

enum class PieceColor {
    WHITE,
    BLACK,
    ;

    fun opposite(): PieceColor = if (this == WHITE) BLACK else WHITE
}

enum class PieceType(val fenChar: Char, val sanLetter: Char?) {
    PAWN('P', null),
    KNIGHT('N', 'N'),
    BISHOP('B', 'B'),
    ROOK('R', 'R'),
    QUEEN('Q', 'Q'),
    KING('K', 'K'),
    ;

    companion object {
        fun fromFenChar(ch: Char): Piece? {
            val color = if (ch.isUpperCase()) PieceColor.WHITE else PieceColor.BLACK
            val type = when (ch.uppercaseChar()) {
                'P' -> PAWN
                'N' -> KNIGHT
                'B' -> BISHOP
                'R' -> ROOK
                'Q' -> QUEEN
                'K' -> KING
                else -> return null
            }
            return Piece(color, type)
        }
    }
}

data class Piece(
    val color: PieceColor,
    val type: PieceType,
) {
    fun toFenChar(): Char =
        if (color == PieceColor.WHITE) type.fenChar.uppercaseChar() else type.fenChar.lowercaseChar()
}

data class Square(val file: Int, val rank: Int) {
    init {
        require(file in 0..7 && rank in 0..7) { "Invalid square ($file, $rank)" }
    }

    val index: Int get() = rank * 8 + file

    val algebraic: String get() = "${'a' + file}${'1' + rank}"

    companion object {
        fun fromIndex(index: Int): Square = Square(index % 8, index / 8)

        fun fromAlgebraic(text: String): Square? {
            if (text.length != 2) return null
            val file = text[0] - 'a'
            val rank = text[1] - '1'
            return if (file in 0..7 && rank in 0..7) Square(file, rank) else null
        }
    }
}

data class CastlingRights(
    val whiteKingSide: Boolean = true,
    val whiteQueenSide: Boolean = true,
    val blackKingSide: Boolean = true,
    val blackQueenSide: Boolean = true,
) {
    fun toFen(): String {
        val sb = StringBuilder()
        if (whiteKingSide) sb.append('K')
        if (whiteQueenSide) sb.append('Q')
        if (blackKingSide) sb.append('k')
        if (blackQueenSide) sb.append('q')
        return if (sb.isEmpty()) "-" else sb.toString()
    }

    companion object {
        fun fromFen(token: String): CastlingRights {
            if (token == "-") return CastlingRights(false, false, false, false)
            return CastlingRights(
                whiteKingSide = 'K' in token,
                whiteQueenSide = 'Q' in token,
                blackKingSide = 'k' in token,
                blackQueenSide = 'q' in token,
            )
        }
    }
}

data class ChessMove(
    val from: Square,
    val to: Square,
    val promotion: PieceType? = null,
) {
    val uci: String
        get() = buildString {
            append(from.algebraic)
            append(to.algebraic)
            if (promotion != null) {
                append(promotion.fenChar.lowercaseChar())
            }
        }

    companion object {
        fun fromUci(uci: String): ChessMove? {
            if (uci.length !in 4..5) return null
            val from = Square.fromAlgebraic(uci.substring(0, 2)) ?: return null
            val to = Square.fromAlgebraic(uci.substring(2, 4)) ?: return null
            val promo = if (uci.length == 5) {
                when (uci[4].lowercaseChar()) {
                    'q' -> PieceType.QUEEN
                    'r' -> PieceType.ROOK
                    'b' -> PieceType.BISHOP
                    'n' -> PieceType.KNIGHT
                    else -> return null
                }
            } else {
                null
            }
            return ChessMove(from, to, promo)
        }
    }
}

enum class GameStatus {
    ONGOING,
    CHECK,
    CHECKMATE,
    STALEMATE,
}

data class ChessPosition(
    val board: List<Piece?>,
    val turn: PieceColor,
    val castling: CastlingRights,
    val enPassant: Square?,
    val halfmoveClock: Int,
    val fullmoveNumber: Int,
) {
    init {
        require(board.size == 64) { "Board must have 64 squares" }
    }

    fun pieceAt(square: Square): Piece? = board[square.index]

    fun pieceAt(file: Int, rank: Int): Piece? =
        if (file in 0..7 && rank in 0..7) board[rank * 8 + file] else null

    fun positionKey(): String {
        val placement = buildPlacement()
        val turnChar = if (turn == PieceColor.WHITE) 'w' else 'b'
        val ep = enPassant?.algebraic ?: "-"
        return "$placement $turnChar ${castling.toFen()} $ep"
    }

    fun toFen(): String = "${positionKey()} $halfmoveClock $fullmoveNumber"

    private fun buildPlacement(): String = buildString {
        for (rank in 7 downTo 0) {
            var empty = 0
            for (file in 0..7) {
                val piece = board[rank * 8 + file]
                if (piece == null) {
                    empty++
                } else {
                    if (empty > 0) {
                        append(empty)
                        empty = 0
                    }
                    append(piece.toFenChar())
                }
            }
            if (empty > 0) append(empty)
            if (rank > 0) append('/')
        }
    }

    companion object {
        const val STARTING_FEN = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1"

        fun starting(): ChessPosition = fromFen(STARTING_FEN)

        fun fromFen(fen: String): ChessPosition {
            val parts = fen.trim().split(Regex("\\s+"))
            require(parts.size >= 4) { "Invalid FEN: $fen" }
            val ranks = parts[0].split('/')
            require(ranks.size == 8) { "Invalid FEN board ranks: $fen" }
            val squares = MutableList<Piece?>(64) { null }
            for (fenRankIdx in 0..7) {
                val rank = 7 - fenRankIdx
                var file = 0
                for (ch in ranks[fenRankIdx]) {
                    if (ch.isDigit()) {
                        file += ch.digitToInt()
                    } else {
                        require(file in 0..7) { "FEN rank overflow in $fen" }
                        val piece = PieceType.fromFenChar(ch)
                            ?: error("Unknown FEN piece '$ch' in $fen")
                        squares[rank * 8 + file] = piece
                        file++
                    }
                }
                require(file == 8) { "Incomplete FEN rank in $fen" }
            }
            val turn = when (parts[1]) {
                "w" -> PieceColor.WHITE
                "b" -> PieceColor.BLACK
                else -> error("Invalid FEN turn in $fen")
            }
            val castling = CastlingRights.fromFen(parts[2])
            val ep = if (parts[3] == "-") null else Square.fromAlgebraic(parts[3])
            val halfmove = parts.getOrNull(4)?.toIntOrNull()?.coerceAtLeast(0) ?: 0
            val fullmove = parts.getOrNull(5)?.toIntOrNull()?.coerceAtLeast(1) ?: 1
            return ChessPosition(squares, turn, castling, ep, halfmove, fullmove)
        }
    }
}
