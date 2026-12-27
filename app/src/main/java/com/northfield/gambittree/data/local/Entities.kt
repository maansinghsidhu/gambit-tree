package com.northfield.gambittree.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "repertoire_books")
data class RepertoireBookEntity(
    @PrimaryKey val id: String,
    val title: String,
    val perspective: String,
    val ecoCode: String,
    val description: String,
    val rootFen: String,
    val createdAtMs: Long,
    val updatedAtMs: Long,
)

@Entity(
    tableName = "repertoire_nodes",
    foreignKeys = [
        ForeignKey(
            entity = RepertoireBookEntity::class,
            parentColumns = ["id"],
            childColumns = ["bookId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index(value = ["bookId"]),
        Index(value = ["parentId"]),
        Index(value = ["zobristHash"]),
    ],
)
data class RepertoireNodeEntity(
    @PrimaryKey val id: String,
    val bookId: String,
    val parentId: String?,
    val ply: Int,
    val uci: String,
    val san: String,
    val fen: String,
    val zobristHash: Long,
    val comment: String,
    val nag: String,
    val arrowsJson: String,
    val isMainline: Boolean,
    val sortOrder: Int,
)

@Entity(
    tableName = "srs_review_stats",
    foreignKeys = [
        ForeignKey(
            entity = RepertoireNodeEntity::class,
            parentColumns = ["id"],
            childColumns = ["nodeId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index(value = ["bookId"]),
        Index(value = ["nextReviewAtMs"]),
    ],
)
data class SrsReviewStatEntity(
    @PrimaryKey val nodeId: String,
    val bookId: String,
    val repetitions: Int,
    val intervalDays: Int,
    val easeFactor: Double,
    val lastReviewedAtMs: Long,
    val nextReviewAtMs: Long,
    val correctCount: Int,
    val attemptCount: Int,
)

@Entity(tableName = "ai_plan_cache")
data class AiPlanCacheEntity(
    @PrimaryKey val fenHashKey: String,
    val fen: String,
    val branchPgn: String,
    val strategicSummary: String,
    val pawnBreaksJson: String,
    val tacticalMotifsJson: String,
    val trapWarningsJson: String,
    val sourceLabel: String,
    val generatedAtMs: Long,
)
