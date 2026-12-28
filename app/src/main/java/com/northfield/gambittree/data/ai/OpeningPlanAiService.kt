package com.northfield.gambittree.data.ai

import android.content.Context
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.generationConfig
import com.northfield.gambittree.data.local.AiPlanCacheDao
import com.northfield.gambittree.data.local.AiPlanCacheEntity
import com.northfield.gambittree.domain.ChessBoardEngine
import com.northfield.gambittree.domain.ChessPosition
import com.northfield.gambittree.domain.PieceColor
import com.northfield.gambittree.domain.PieceType
import com.northfield.gambittree.domain.ZobristHasher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
data class OpeningPlanInsight(
    val strategicSummary: String,
    val pawnBreaks: List<String>,
    val tacticalMotifs: List<String>,
    val trapWarnings: List<String>,
    val isLiveAi: Boolean = false,
)

class OpeningPlanAiService(
    private val context: Context,
    private val cacheDao: AiPlanCacheDao,
) {
    private val json = Json { ignoreUnknownKeys = true }

    private val responseSchema = Schema.obj(
        properties = mapOf(
            "strategicSummary" to Schema.string(description = "Concise 2-sentence middlegame strategic plan"),
            "pawnBreaks" to Schema.array(
                description = "2 to 3 key thematic pawn breaks",
                items = Schema.string(),
            ),
            "tacticalMotifs" to Schema.array(
                description = "2 to 3 tactical motifs or piece maneuvers",
                items = Schema.string(),
            ),
            "trapWarnings" to Schema.array(
                description = "1 to 2 sideline traps or tactical blunders to avoid",
                items = Schema.string(),
            ),
        ),
    )

    suspend fun analyzePosition(
        fen: String,
        branchPgn: String,
        perspective: PieceColor,
    ): OpeningPlanInsight = withContext(Dispatchers.IO) {
        val hashKey = "${ZobristHasher.hashFen(fen)}:${perspective.name}"
        cacheDao.getByKey(hashKey)?.let { cached ->
            return@withContext OpeningPlanInsight(
                strategicSummary = cached.strategicSummary,
                pawnBreaks = decodeList(cached.pawnBreaksJson),
                tacticalMotifs = decodeList(cached.tacticalMotifsJson),
                trapWarnings = decodeList(cached.trapWarningsJson),
                isLiveAi = cached.sourceLabel == "GEMINI",
            )
        }

        val liveInsight = tryGeminiInsight(fen, branchPgn, perspective)
        val finalInsight = liveInsight ?: buildOfflineHeuristicInsight(fen, branchPgn, perspective)

        cacheDao.upsert(
            AiPlanCacheEntity(
                fenHashKey = hashKey,
                fen = fen,
                branchPgn = branchPgn,
                strategicSummary = finalInsight.strategicSummary,
                pawnBreaksJson = json.encodeToString(finalInsight.pawnBreaks),
                tacticalMotifsJson = json.encodeToString(finalInsight.tacticalMotifs),
                trapWarningsJson = json.encodeToString(finalInsight.trapWarnings),
                sourceLabel = if (finalInsight.isLiveAi) "GEMINI" else "HEURISTIC",
                generatedAtMs = System.currentTimeMillis(),
            ),
        )
        finalInsight
    }

    private suspend fun tryGeminiInsight(
        fen: String,
        branchPgn: String,
        perspective: PieceColor,
    ): OpeningPlanInsight? {
        if (FirebaseApp.getApps(context).isEmpty()) return null
        return runCatching {
            val model = Firebase.ai.generativeModel(
                modelName = "gemini-2.5-flash",
                generationConfig = generationConfig {
                    responseMimeType = "application/json"
                    responseSchema = this@OpeningPlanAiService.responseSchema
                    temperature = 0.25f
                },
            )
            val prompt = buildString {
                appendLine("You are a Grandmaster chess opening coach.")
                appendLine("Analyze this repertoire position for ${perspective.name}.")
                appendLine("FEN: $fen")
                appendLine("Line: ${branchPgn.ifBlank { "Starting Position" }}")
                appendLine("Keep each bullet concise and grounded in the exact position.")
            }
            val raw = model.generateContent(prompt).text ?: return null
            val parsed = json.decodeFromString<OpeningPlanInsight>(raw)
            parsed.copy(isLiveAi = true)
        }.getOrNull()
    }

    private fun buildOfflineHeuristicInsight(
        fen: String,
        branchPgn: String,
        perspective: PieceColor,
    ): OpeningPlanInsight {
        val pos = runCatching { ChessPosition.fromFen(fen) }.getOrElse { ChessPosition.starting() }
        val legalCount = ChessBoardEngine.legalMoves(pos).size
        val inCheck = ChessBoardEngine.isKingInCheck(pos, pos.turn)

        val whiteCenter = countCenterPawns(pos, PieceColor.WHITE)
        val blackCenter = countCenterPawns(pos, PieceColor.BLACK)
        val pawnBreaks = mutableListOf<String>()
        if (pos.pieceAt(2, 1)?.type == PieceType.PAWN || pos.pieceAt(2, 6)?.type == PieceType.PAWN) {
            pawnBreaks.add("c4 / c5 — challenge central d5 or d4 pawn tension")
        }
        if (pos.pieceAt(3, 1)?.type == PieceType.PAWN || pos.pieceAt(3, 6)?.type == PieceType.PAWN) {
            pawnBreaks.add("d4 / d5 — open central files once minor pieces are coordinated")
        }
        if (pos.pieceAt(4, 3)?.type == PieceType.PAWN || pos.pieceAt(4, 4)?.type == PieceType.PAWN) {
            pawnBreaks.add("f4 / f5 or e5 — strike at the center before opposite castling")
        }
        if (pawnBreaks.isEmpty()) {
            pawnBreaks.add("Use flank pawn levers (a4/b5 or f4/g5) to pry open lines.")
        }

        val motifs = mutableListOf<String>()
        motifs.add("Active mobility check: $legalCount legal continuations available.")
        if (pos.castling.whiteKingSide || pos.castling.blackKingSide) {
            motifs.add("Prioritize king safety and castle before opening the e-file.")
        } else {
            motifs.add("Connect rooks on central/half-open files (c1/d1/e1 or c8/d8/e8).")
        }

        val warnings = mutableListOf<String>()
        if (inCheck) {
            warnings.add("King is currently in check — resolve tactical threats before routine development.")
        } else {
            warnings.add("Watch tactical forks on f7/f2 and early queen raids along the e1-h4 / e8-h5 diagonals.")
        }

        val sideName = if (perspective == PieceColor.WHITE) "White" else "Black"
        val summary = buildString {
            append("Offline positional heuristic for $sideName (${branchPgn.ifBlank { "Root" }}): ")
            append("central pawn presence is $whiteCenter:$blackCenter with $legalCount legal options. ")
            append("Complete minor-piece coordination and prepare the primary central break.")
        }

        return OpeningPlanInsight(
            strategicSummary = summary,
            pawnBreaks = pawnBreaks.take(3),
            tacticalMotifs = motifs.take(3),
            trapWarnings = warnings.take(2),
            isLiveAi = false,
        )
    }

    private fun countCenterPawns(pos: ChessPosition, color: PieceColor): Int {
        var count = 0
        for (f in 2..5) {
            for (r in 2..5) {
                val p = pos.pieceAt(f, r)
                if (p != null && p.color == color && p.type == PieceType.PAWN) count++
            }
        }
        return count
    }

    private fun decodeList(raw: String): List<String> =
        runCatching { json.decodeFromString<List<String>>(raw) }.getOrDefault(emptyList())
}
