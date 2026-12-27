package com.northfield.gambit-tree.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        RepertoireBookEntity::class,
        RepertoireNodeEntity::class,
        SrsReviewStatEntity::class,
        AiPlanCacheEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class GambitTreeDatabase : RoomDatabase() {
    abstract fun bookDao(): RepertoireBookDao
    abstract fun nodeDao(): RepertoireNodeDao
    abstract fun srsDao(): SrsReviewStatDao
    abstract fun aiPlanCacheDao(): AiPlanCacheDao

    companion object {
        @Volatile
        private var instance: GambitTreeDatabase? = null

        fun getInstance(context: Context): GambitTreeDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    GambitTreeDatabase::class.java,
                    "gambit_tree.db",
                ).build().also { instance = it }
            }
    }
}
