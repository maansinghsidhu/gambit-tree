package com.northfield.gambittree.data.repository

import com.northfield.gambittree.data.local.GambitTreeDatabase
import com.northfield.gambittree.data.local.RepertoireBookEntity
import com.northfield.gambittree.data.local.RepertoireNodeEntity
import com.northfield.gambittree.data.local.SrsReviewStatEntity
import com.northfield.gambittree.domain.ArrowRole
import com.northfield.gambittree.domain.BoardArrow
import com.northfield.gambittree.domain.ChessBoardEngine
import com.northfield.gambittree.domain.ChessMove
import com.northfield.gambittree.domain.ChessPosition
import com.northfield.gambittree.domain.ParsedPgnBook
import com.northfield.gambittree.domain.ParsedPgnNode
import com.northfield.gambittree.domain.PgnCodec
import com.northfield.gambittree.domain.PieceColor
import com.northfield.gambittree.domain.SampleRepertoires
import com.northfield.gambittree.domain.Sm2Scheduler
import com.northfield.gambittree.domain.Sm2State
import com.northfield.gambittree.domain.ZobristHasher
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class RepertoireLimitExceededException : IllegalStateException(
    "Free tier supports 1 White and 1 Black repertoire book.",
)

data class BackupSnapshot(
    val books: List<RepertoireBookEntity>,
    val nodes: List<RepertoireNodeEntity>,
    val stats: List<SrsReviewStatEntity>,
)

class RepertoireRepository(private val db: GambitTreeDatabase) {
    private val json = Json { ignoreUnknownKeys = true }

    fun observeBooks(): Flow<List<RepertoireBookEntity>> = db.bookDao().observeAll()

    fun observeNodes(bookId: String): Flow<List<ParsedPgnNode>> =
        db.nodeDao().observeByBook(bookId).map { list -> list.map { it.toDomain() } }

    fun observeSrsStats(bookId: String): Flow<Map<String, Sm2State>> =
        db.srsDao().observeByBook(bookId).map { list ->
            list.associate { it.nodeId to it.toDomain() }
        }

    fun observeDueCountAllBooks(): Flow<Int> =
        db.srsDao().observeAll().map { stats ->
            val now = System.currentTimeMillis()
            stats.count { it.nextReviewAtMs <= now }
        }

    suspend fun ensureSeeded() {
        withContext(Dispatchers.IO) {
            if (db.bookDao().count() > 0) return@withContext
            val now = System.currentTimeMillis()
            SampleRepertoires.defaultBooks().forEachIndexed { idx, parsed ->
                val bookId = if (idx == 0) "book-white-ruy-lopez" else "book-black-najdorf"
                saveParsedBook(bookId, parsed, now - idx * 1000L)
            }
        }
    }

    suspend fun createBook(
        title: String,
        perspective: PieceColor,
        ecoCode: String,
        isPro: Boolean,
    ): RepertoireBookEntity = withContext(Dispatchers.IO) {
        val existing = db.bookDao().getAll()
        if (!isPro) {
            val sameSideCount = existing.count { it.perspective == perspective.name }
            if (sameSideCount >= 1) {
                throw RepertoireLimitExceededException()
            }
        }
        val now = System.currentTimeMillis()
        val entity = RepertoireBookEntity(
            id = UUID.randomUUID().toString(),
            title = title.trim().ifBlank { "Custom Repertoire" }.take(80),
            perspective = perspective.name,
            ecoCode = ecoCode.trim().take(12),
            description = "",
            rootFen = ChessPosition.STARTING_FEN,
            createdAtMs = now,
            updatedAtMs = now,
        )
        db.bookDao().upsert(entity)
        entity
    }

    suspend fun importPgn(
        rawPgn: String,
        targetBookId: String?,
        isPro: Boolean,
    ): String = withContext(Dispatchers.IO) {
        val parsedList = PgnCodec.parsePgn(rawPgn)
        require(parsedList.isNotEmpty() && parsedList.any { it.nodes.isNotEmpty() }) {
            "No valid chess moves found in PGN input."
        }
        val first = parsedList.first()
        if (targetBookId != null) {
            mergeParsedIntoBook(targetBookId, first)
            return@withContext targetBookId
        }
        val existing = db.bookDao().getAll()
        if (!isPro) {
            val sameSide = existing.firstOrNull { it.perspective == first.perspective.name }
            if (sameSide != null) {
                mergeParsedIntoBook(sameSide.id, first)
                return@withContext sameSide.id
            }
        }
        val bookId = UUID.randomUUID().toString()
        saveParsedBook(bookId, first, System.currentTimeMillis())
        bookId
    }

    private suspend fun mergeParsedIntoBook(bookId: String, parsed: ParsedPgnBook) {
        val existingNodes = db.nodeDao().getByBook(bookId)
        val existingByKey = existingNodes.associateBy { "${it.parentId.orEmpty()}:${it.uci}" }
        val remappedIds = mutableMapOf<String, String>()
        val toInsert = mutableListOf<RepertoireNodeEntity>()
        val statsToInsert = mutableListOf<SrsReviewStatEntity>()
        var nextSort = (existingNodes.maxOfOrNull { it.sortOrder } ?: 0) + 1
        val now = System.currentTimeMillis()

        for (node in parsed.nodes) {
            val mappedParent = node.parentId?.let { remappedIds[it] ?: it }
            val lookupKey = "${mappedParent.orEmpty()}:${node.uci}"
            val existing = existingByKey[lookupKey]
            if (existing != null) {
                remappedIds[node.id] = existing.id
                if (node.comment.isNotBlank() && existing.comment.isBlank()) {
                    db.nodeDao().upsert(existing.copy(comment = node.comment))
                }
            } else {
                val newId = UUID.randomUUID().toString()
                remappedIds[node.id] = newId
                val hasSibling = existingNodes.any { it.parentId == mappedParent } ||
                    toInsert.any { it.parentId == mappedParent }
                val entity = RepertoireNodeEntity(
                    id = newId,
                    bookId = bookId,
                    parentId = mappedParent,
                    ply = node.ply,
                    uci = node.uci,
                    san = node.san,
                    fen = node.fen,
                    zobristHash = node.zobristHash,
                    comment = node.comment,
                    nag = node.nag,
                    arrowsJson = json.encodeToString(node.arrows),
                    isMainline = !hasSibling && node.isMainline,
                    sortOrder = nextSort++,
                )
                toInsert.add(entity)
                statsToInsert.add(
                    SrsReviewStatEntity(
                        nodeId = newId,
                        bookId = bookId,
                        repetitions = 0,
                        intervalDays = 0,
                        easeFactor = 2.5,
                        lastReviewedAtMs = 0L,
                        nextReviewAtMs = now,
                        correctCount = 0,
                        attemptCount = 0,
                    ),
                )
            }
        }
        if (toInsert.isNotEmpty()) {
            db.nodeDao().upsertAll(toInsert)
            db.srsDao().upsertAll(statsToInsert)
        }
        db.bookDao().getById(bookId)?.let { book ->
            db.bookDao().upsert(book.copy(updatedAtMs = now))
        }
    }

    private suspend fun saveParsedBook(bookId: String, parsed: ParsedPgnBook, timestampMs: Long) {
        val bookEntity = RepertoireBookEntity(
            id = bookId,
            title = parsed.title,
            perspective = parsed.perspective.name,
            ecoCode = parsed.ecoCode,
            description = parsed.headers["Site"].orEmpty(),
            rootFen = parsed.rootFen,
            createdAtMs = timestampMs,
            updatedAtMs = timestampMs,
        )
        db.bookDao().upsert(bookEntity)
        val entities = parsed.nodes.map { it.toEntity(bookId) }
        db.nodeDao().upsertAll(entities)
        val stats = entities.map { node ->
            SrsReviewStatEntity(
                nodeId = node.id,
                bookId = bookId,
                repetitions = 0,
                intervalDays = 0,
                easeFactor = 2.5,
                lastReviewedAtMs = 0L,
                nextReviewAtMs = timestampMs,
                correctCount = 0,
                attemptCount = 0,
            )
        }
        db.srsDao().upsertAll(stats)
    }

    suspend fun appendOrSelectMove(
        bookId: String,
        parentId: String?,
        currentPosition: ChessPosition,
        move: ChessMove,
    ): ParsedPgnNode = withContext(Dispatchers.IO) {
        val siblings = db.nodeDao().getByBook(bookId).filter { it.parentId == parentId }
        val existing = siblings.firstOrNull { it.uci == move.uci }
        if (existing != null) {
            return@withContext existing.toDomain()
        }
        val san = ChessBoardEngine.moveToSan(currentPosition, move)
        val nextPos = ChessBoardEngine.applyMove(currentPosition, move)
        val parentPly = if (parentId == null) 0 else db.nodeDao().getById(parentId)?.ply ?: 0
        val newId = UUID.randomUUID().toString()
        val now = System.currentTimeMillis()
        val entity = RepertoireNodeEntity(
            id = newId,
            bookId = bookId,
            parentId = parentId,
            ply = parentPly + 1,
            uci = move.uci,
            san = san,
            fen = nextPos.toFen(),
            zobristHash = ZobristHasher.hash(nextPos),
            comment = "",
            nag = "",
            arrowsJson = "[]",
            isMainline = siblings.isEmpty(),
            sortOrder = (siblings.maxOfOrNull { it.sortOrder } ?: -1) + 1,
        )
        db.nodeDao().upsert(entity)
        db.srsDao().upsert(
            SrsReviewStatEntity(
                nodeId = newId,
                bookId = bookId,
                repetitions = 0,
                intervalDays = 0,
                easeFactor = 2.5,
                lastReviewedAtMs = 0L,
                nextReviewAtMs = now,
                correctCount = 0,
                attemptCount = 0,
            ),
        )
        db.bookDao().getById(bookId)?.let { db.bookDao().upsert(it.copy(updatedAtMs = now)) }
        entity.toDomain()
    }

    suspend fun updateAnnotation(
        nodeId: String,
        comment: String,
        nag: String,
        arrows: List<BoardArrow>,
    ) = withContext(Dispatchers.IO) {
        val existing = db.nodeDao().getById(nodeId) ?: return@withContext
        db.nodeDao().upsert(
            existing.copy(
                comment = comment.take(1000),
                nag = nag.take(8),
                arrowsJson = json.encodeToString(arrows),
            ),
        )
    }

    suspend fun toggleArrow(
        nodeId: String,
        fromUci: String,
        toUci: String,
        role: ArrowRole = ArrowRole.USER,
    ) = withContext(Dispatchers.IO) {
        val existing = db.nodeDao().getById(nodeId) ?: return@withContext
        val current = existing.toDomain().arrows.toMutableList()
        val matchIdx = current.indexOfFirst { it.fromUci == fromUci && it.toUci == toUci }
        if (matchIdx >= 0) {
            current.removeAt(matchIdx)
        } else {
            current.add(BoardArrow(fromUci, toUci, role))
        }
        db.nodeDao().upsert(existing.copy(arrowsJson = json.encodeToString(current)))
    }

    suspend fun promoteVariation(nodeId: String) = withContext(Dispatchers.IO) {
        val target = db.nodeDao().getById(nodeId) ?: return@withContext
        val siblings = db.nodeDao().getByBook(target.bookId).filter { it.parentId == target.parentId }
        val updated = siblings.map { sib ->
            sib.copy(isMainline = sib.id == target.id)
        }
        db.nodeDao().upsertAll(updated)
    }

    suspend fun deleteBranch(nodeId: String): String? = withContext(Dispatchers.IO) {
        val target = db.nodeDao().getById(nodeId) ?: return@withContext null
        val all = db.nodeDao().getByBook(target.bookId)
        val byParent = all.groupBy { it.parentId }
        val toDelete = mutableListOf<String>()
        val queue = ArrayDeque<String>()
        queue.add(nodeId)
        while (queue.isNotEmpty()) {
            val id = queue.removeFirst()
            toDelete.add(id)
            byParent[id]?.forEach { queue.add(it.id) }
        }
        db.nodeDao().deleteByIds(toDelete)
        target.parentId
    }

    suspend fun gradeNodes(bookId: String, nodeIds: List<String>, quality: Int) {
        withContext(Dispatchers.IO) {
            val now = System.currentTimeMillis()
            val updated = nodeIds.map { nodeId ->
                val existing = db.srsDao().getByNodeId(nodeId)?.toDomain() ?: Sm2State()
                val next = Sm2Scheduler.gradeReview(existing, quality, now)
                SrsReviewStatEntity(
                    nodeId = nodeId,
                    bookId = bookId,
                    repetitions = next.repetitions,
                    intervalDays = next.intervalDays,
                    easeFactor = next.easeFactor,
                    lastReviewedAtMs = next.lastReviewedAtMs,
                    nextReviewAtMs = next.nextReviewAtMs,
                    correctCount = next.correctCount,
                    attemptCount = next.attemptCount,
                )
            }
            db.srsDao().upsertAll(updated)
        }
    }

    suspend fun exportBookPgn(bookId: String): String = withContext(Dispatchers.IO) {
        val book = db.bookDao().getById(bookId) ?: return@withContext ""
        val nodes = db.nodeDao().getByBook(bookId).map { it.toDomain() }
        val perspective = runCatching { PieceColor.valueOf(book.perspective) }
            .getOrDefault(PieceColor.WHITE)
        PgnCodec.exportPgn(book.title, perspective, book.ecoCode, book.rootFen, nodes)
    }

    suspend fun deleteBook(bookId: String) = withContext(Dispatchers.IO) {
        db.bookDao().deleteById(bookId)
    }

    suspend fun getAllForBackup(): BackupSnapshot =
        withContext(Dispatchers.IO) {
            BackupSnapshot(db.bookDao().getAll(), db.nodeDao().getAll(), db.srsDao().getAll())
        }

    suspend fun restoreFromBackup(
        books: List<RepertoireBookEntity>,
        nodes: List<RepertoireNodeEntity>,
        stats: List<SrsReviewStatEntity>,
    ) = withContext(Dispatchers.IO) {
        if (books.isNotEmpty()) db.bookDao().upsertAll(books)
        if (nodes.isNotEmpty()) db.nodeDao().upsertAll(nodes)
        if (stats.isNotEmpty()) db.srsDao().upsertAll(stats)
    }

    private fun ParsedPgnNode.toEntity(bookId: String): RepertoireNodeEntity =
        RepertoireNodeEntity(
            id = id,
            bookId = bookId,
            parentId = parentId,
            ply = ply,
            uci = uci,
            san = san,
            fen = fen,
            zobristHash = zobristHash,
            comment = comment,
            nag = nag,
            arrowsJson = json.encodeToString(arrows),
            isMainline = isMainline,
            sortOrder = sortOrder,
        )

    private fun RepertoireNodeEntity.toDomain(): ParsedPgnNode {
        val arrows = runCatching {
            json.decodeFromString<List<BoardArrow>>(arrowsJson)
        }.getOrDefault(emptyList())
        return ParsedPgnNode(
            id = id,
            parentId = parentId,
            ply = ply,
            uci = uci,
            san = san,
            fen = fen,
            zobristHash = zobristHash,
            comment = comment,
            nag = nag,
            arrows = arrows,
            isMainline = isMainline,
            sortOrder = sortOrder,
        )
    }

    private fun SrsReviewStatEntity.toDomain(): Sm2State =
        Sm2State(
            repetitions = repetitions,
            intervalDays = intervalDays,
            easeFactor = easeFactor,
            lastReviewedAtMs = lastReviewedAtMs,
            nextReviewAtMs = nextReviewAtMs,
            correctCount = correctCount,
            attemptCount = attemptCount,
        )
}
