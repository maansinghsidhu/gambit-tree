package com.northfield.gambittree.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface RepertoireBookDao {
    @Query("SELECT * FROM repertoire_books ORDER BY updatedAtMs DESC")
    fun observeAll(): Flow<List<RepertoireBookEntity>>

    @Query("SELECT * FROM repertoire_books ORDER BY updatedAtMs DESC")
    suspend fun getAll(): List<RepertoireBookEntity>

    @Query("SELECT * FROM repertoire_books WHERE id = :bookId LIMIT 1")
    suspend fun getById(bookId: String): RepertoireBookEntity?

    @Query("SELECT COUNT(*) FROM repertoire_books")
    suspend fun count(): Int

    @Upsert
    suspend fun upsert(book: RepertoireBookEntity)

    @Upsert
    suspend fun upsertAll(books: List<RepertoireBookEntity>)

    @Query("DELETE FROM repertoire_books WHERE id = :bookId")
    suspend fun deleteById(bookId: String)
}

@Dao
interface RepertoireNodeDao {
    @Query("SELECT * FROM repertoire_nodes WHERE bookId = :bookId ORDER BY ply ASC, sortOrder ASC")
    fun observeByBook(bookId: String): Flow<List<RepertoireNodeEntity>>

    @Query("SELECT * FROM repertoire_nodes WHERE bookId = :bookId ORDER BY ply ASC, sortOrder ASC")
    suspend fun getByBook(bookId: String): List<RepertoireNodeEntity>

    @Query("SELECT * FROM repertoire_nodes ORDER BY ply ASC, sortOrder ASC")
    suspend fun getAll(): List<RepertoireNodeEntity>

    @Query("SELECT * FROM repertoire_nodes WHERE id = :nodeId LIMIT 1")
    suspend fun getById(nodeId: String): RepertoireNodeEntity?

    @Upsert
    suspend fun upsert(node: RepertoireNodeEntity)

    @Upsert
    suspend fun upsertAll(nodes: List<RepertoireNodeEntity>)

    @Query("DELETE FROM repertoire_nodes WHERE id = :nodeId")
    suspend fun deleteById(nodeId: String)

    @Query("DELETE FROM repertoire_nodes WHERE id IN (:ids)")
    suspend fun deleteByIds(ids: List<String>)
}

@Dao
interface SrsReviewStatDao {
    @Query("SELECT * FROM srs_review_stats WHERE bookId = :bookId")
    fun observeByBook(bookId: String): Flow<List<SrsReviewStatEntity>>

    @Query("SELECT * FROM srs_review_stats")
    fun observeAll(): Flow<List<SrsReviewStatEntity>>

    @Query("SELECT * FROM srs_review_stats")
    suspend fun getAll(): List<SrsReviewStatEntity>

    @Query("SELECT * FROM srs_review_stats WHERE nodeId = :nodeId LIMIT 1")
    suspend fun getByNodeId(nodeId: String): SrsReviewStatEntity?

    @Upsert
    suspend fun upsert(stat: SrsReviewStatEntity)

    @Upsert
    suspend fun upsertAll(stats: List<SrsReviewStatEntity>)
}

@Dao
interface AiPlanCacheDao {
    @Query("SELECT * FROM ai_plan_cache WHERE fenHashKey = :key LIMIT 1")
    suspend fun getByKey(key: String): AiPlanCacheEntity?

    @Query("SELECT * FROM ai_plan_cache ORDER BY generatedAtMs DESC LIMIT 20")
    suspend fun getRecent(): List<AiPlanCacheEntity>

    @Upsert
    suspend fun upsert(item: AiPlanCacheEntity)
}
