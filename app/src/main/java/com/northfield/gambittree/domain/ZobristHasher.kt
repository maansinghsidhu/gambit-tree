package com.northfield.gambittree.domain

object ZobristHasher {
    private val pieceKeys = LongArray(12 * 64)
    private val castlingKeys = LongArray(16)
    private val epFileKeys = LongArray(8)
    private val blackToMoveKey: Long

    init {
        var state = -0x61c8864680b583ebL
        fun nextLong(): Long {
            state += -0x61c8864680b583ebL
            var z = state
            z = (z xor (z ushr 30)) * -0x40a7b892e31b1a47L
            z = (z xor (z ushr 27)) * -0x6b2fb644ecceee15L
            return z xor (z ushr 31)
        }
        for (i in pieceKeys.indices) pieceKeys[i] = nextLong()
        for (i in castlingKeys.indices) castlingKeys[i] = nextLong()
        for (i in epFileKeys.indices) epFileKeys[i] = nextLong()
        blackToMoveKey = nextLong()
    }

    fun hash(position: ChessPosition): Long {
        var h = 0L
        for (idx in 0 until 64) {
            val piece = position.board[idx] ?: continue
            val colorOffset = if (piece.color == PieceColor.WHITE) 0 else 6
            val typeOffset = piece.type.ordinal
            h = h xor pieceKeys[(colorOffset + typeOffset) * 64 + idx]
        }
        if (position.turn == PieceColor.BLACK) {
            h = h xor blackToMoveKey
        }
        var castlingMask = 0
        if (position.castling.whiteKingSide) castlingMask = castlingMask or 1
        if (position.castling.whiteQueenSide) castlingMask = castlingMask or 2
        if (position.castling.blackKingSide) castlingMask = castlingMask or 4
        if (position.castling.blackQueenSide) castlingMask = castlingMask or 8
        h = h xor castlingKeys[castlingMask]
        position.enPassant?.let { ep ->
            h = h xor epFileKeys[ep.file]
        }
        return h
    }

    fun hashFen(fen: String): Long = hash(ChessPosition.fromFen(fen))
}
