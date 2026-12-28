package com.northfield.gambittree.domain

data class DrillLine(
    val leafNodeId: String,
    val path: List<ParsedPgnNode>,
    val isDue: Boolean,
    val nextReviewAtMs: Long,
    val accuracyPercent: Int,
)

data class TranspositionGroup(
    val zobristHash: Long,
    val positionKey: String,
    val nodes: List<ParsedPgnNode>,
)

data class BranchAccuracyStat(
    val nodeId: String,
    val san: String,
    val ply: Int,
    val isMainline: Boolean,
    val attempts: Int,
    val accuracyPercent: Int,
    val intervalDays: Int,
    val easeFactor: Double,
)

object RepertoireTreeAnalyzer {
    fun buildLineToNode(
        targetNodeId: String,
        nodesById: Map<String, ParsedPgnNode>,
    ): List<ParsedPgnNode> {
        val result = ArrayList<ParsedPgnNode>()
        var cur: ParsedPgnNode? = nodesById[targetNodeId]
        var guard = 0
        while (cur != null && guard < 300) {
            result.add(cur)
            cur = cur.parentId?.let { nodesById[it] }
            guard++
        }
        result.reverse()
        return result
    }

    fun extractDrillLines(
        perspective: PieceColor,
        nodes: List<ParsedPgnNode>,
        srsMap: Map<String, Sm2State>,
        nowMs: Long,
    ): List<DrillLine> {
        if (nodes.isEmpty()) return emptyList()
        val nodesById = nodes.associateBy { it.id }
        val parentIds = nodes.mapNotNull { it.parentId }.toSet()
        val leaves = nodes.filter { it.id !in parentIds }
        val targetColorPlyParity = if (perspective == PieceColor.WHITE) 1 else 0

        return leaves.mapNotNull { leaf ->
            val path = buildLineToNode(leaf.id, nodesById)
            val playerMoves = path.filter { it.ply % 2 == targetColorPlyParity }
            if (playerMoves.isEmpty()) return@mapNotNull null

            val states = playerMoves.map { srsMap[it.id] ?: Sm2State() }
            val due = states.any { Sm2Scheduler.isDue(it, nowMs) }
            val minNextReview = states.minOf { it.nextReviewAtMs }
            val totalAttempts = states.sumOf { it.attemptCount }
            val totalCorrect = states.sumOf { it.correctCount }
            val acc = if (totalAttempts == 0) 0 else (totalCorrect * 100) / totalAttempts

            DrillLine(
                leafNodeId = leaf.id,
                path = path,
                isDue = due,
                nextReviewAtMs = minNextReview,
                accuracyPercent = acc,
            )
        }.sortedWith(compareByDescending<DrillLine> { it.isDue }.thenBy { it.nextReviewAtMs })
    }

    fun findTranspositions(nodes: List<ParsedPgnNode>): List<TranspositionGroup> {
        val byHash = nodes.groupBy { it.zobristHash }
        val groups = mutableListOf<TranspositionGroup>()
        for ((hash, candidates) in byHash) {
            if (candidates.size < 2) continue
            val byPosKey = candidates.groupBy { node ->
                runCatching { ChessPosition.fromFen(node.fen).positionKey() }
                    .getOrDefault(node.fen)
            }
            for ((posKey, matching) in byPosKey) {
                if (matching.size >= 2) {
                    groups.add(TranspositionGroup(hash, posKey, matching))
                }
            }
        }
        return groups.sortedBy { it.nodes.minOf { n -> n.ply } }
    }

    fun computeBranchAccuracy(
        nodes: List<ParsedPgnNode>,
        srsMap: Map<String, Sm2State>,
    ): List<BranchAccuracyStat> =
        nodes.map { node ->
            val srs = srsMap[node.id] ?: Sm2State()
            BranchAccuracyStat(
                nodeId = node.id,
                san = node.san,
                ply = node.ply,
                isMainline = node.isMainline,
                attempts = srs.attemptCount,
                accuracyPercent = srs.accuracyPercent,
                intervalDays = srs.intervalDays,
                easeFactor = srs.easeFactor,
            )
        }
}
