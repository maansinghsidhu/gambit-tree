package com.northfield.gambittree.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ChessBoardEngineTest {
    @Test
    fun startingPositionHas20LegalMoves() {
        val pos = ChessPosition.starting()
        assertEquals(20, ChessBoardEngine.legalMoves(pos).size)
        assertEquals(GameStatus.ONGOING, ChessBoardEngine.gameStatus(pos))
    }

    @Test
    fun scholarsMateDetectsCheckmate() {
        var pos = ChessPosition.starting()
        val moves = listOf("e4", "e5", "Qh5", "Nc6", "Bc4", "Nf6", "Qxf7#")
        for (san in moves) {
            val move = ChessBoardEngine.parseSan(pos, san)
            assertNotNull("Failed to parse $san", move)
            assertEquals(san, ChessBoardEngine.moveToSan(pos, move!!))
            pos = ChessBoardEngine.applyMove(pos, move)
        }
        assertEquals(GameStatus.CHECKMATE, ChessBoardEngine.gameStatus(pos))
    }

    @Test
    fun enPassantAndPromotionWorkCorrectly() {
        val epPos = ChessPosition.fromFen("rnbqkbnr/ppp1pppp/8/3pP3/8/8/PPPP1PPP/RNBQKBNR w KQkq d6 0 3")
        val epMove = ChessBoardEngine.parseSan(epPos, "exd6")
        assertNotNull(epMove)
        val afterEp = ChessBoardEngine.applyMove(epPos, epMove!!)
        assertNull(afterEp.pieceAt(Square.fromAlgebraic("d5")!!))
        assertEquals(Piece(PieceColor.WHITE, PieceType.PAWN), afterEp.pieceAt(Square.fromAlgebraic("d6")!!))

        val promoPos = ChessPosition.fromFen("4k3/P7/8/8/8/8/8/4K3 w - - 0 1")
        val promoMove = ChessBoardEngine.parseSan(promoPos, "a8=N")
        assertNotNull(promoMove)
        val afterPromo = ChessBoardEngine.applyMove(promoPos, promoMove!!)
        assertEquals(Piece(PieceColor.WHITE, PieceType.KNIGHT), afterPromo.pieceAt(Square.fromAlgebraic("a8")!!))
    }

    @Test
    fun castlingBlockedWhenPassingThroughAttack() {
        val pos = ChessPosition.fromFen("4k3/8/8/8/8/5r2/8/4K2R w K - 0 1")
        val castle = ChessBoardEngine.parseSan(pos, "O-O")
        assertNull("Castling through f1 attack must be illegal", castle)
    }

    @Test
    fun zobristHashMatchesAcrossTranspositionMoveOrders() {
        fun playLine(sans: List<String>): Long {
            var pos = ChessPosition.starting()
            for (san in sans) {
                val move = ChessBoardEngine.parseSan(pos, san)!!
                pos = ChessBoardEngine.applyMove(pos, move)
            }
            return ZobristHasher.hash(pos)
        }
        val h1 = playLine(listOf("d4", "Nf6", "c4", "e6", "Nc3"))
        val h2 = playLine(listOf("c4", "e6", "Nc3", "Nf6", "d4"))
        assertEquals(h1, h2)
        assertFalse(h1 == 0L)
    }
}
