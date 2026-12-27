package com.northfield.gambittree.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

private val Context.gambitDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "gambit_tree_prefs",
)

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
}

data class UserPreferences(
    val useDynamicColor: Boolean = false,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val showCoordinates: Boolean = true,
    val debugProPreview: Boolean = false,
    val lastSelectedBookId: String = "",
    val dailyStreak: Int = 0,
    val lastDrillDayEpoch: Long = 0L,
    val lastCloudSyncMs: Long = 0L,
)

class UserPreferencesRepository(private val context: Context) {
    private object Keys {
        val USE_DYNAMIC_COLOR = booleanPreferencesKey("use_dynamic_color")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val SHOW_COORDINATES = booleanPreferencesKey("show_coordinates")
        val DEBUG_PRO_PREVIEW = booleanPreferencesKey("debug_pro_preview")
        val LAST_BOOK_ID = stringPreferencesKey("last_selected_book_id")
        val DAILY_STREAK = intPreferencesKey("daily_streak")
        val LAST_DRILL_DAY = longPreferencesKey("last_drill_day_epoch")
        val LAST_CLOUD_SYNC_MS = longPreferencesKey("last_cloud_sync_ms")
    }

    val preferencesFlow: Flow<UserPreferences> = context.gambitDataStore.data.map { prefs ->
        UserPreferences(
            useDynamicColor = prefs[Keys.USE_DYNAMIC_COLOR] ?: false,
            themeMode = prefs[Keys.THEME_MODE]?.let {
                runCatching { ThemeMode.valueOf(it) }.getOrDefault(ThemeMode.SYSTEM)
            } ?: ThemeMode.SYSTEM,
            showCoordinates = prefs[Keys.SHOW_COORDINATES] ?: true,
            debugProPreview = prefs[Keys.DEBUG_PRO_PREVIEW] ?: false,
            lastSelectedBookId = prefs[Keys.LAST_BOOK_ID] ?: "",
            dailyStreak = prefs[Keys.DAILY_STREAK] ?: 0,
            lastDrillDayEpoch = prefs[Keys.LAST_DRILL_DAY] ?: 0L,
            lastCloudSyncMs = prefs[Keys.LAST_CLOUD_SYNC_MS] ?: 0L,
        )
    }

    suspend fun getSnapshot(): UserPreferences = withContext(Dispatchers.IO) {
        preferencesFlow.first()
    }

    suspend fun setUseDynamicColor(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            context.gambitDataStore.edit { it[Keys.USE_DYNAMIC_COLOR] = enabled }
        }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        withContext(Dispatchers.IO) {
            context.gambitDataStore.edit { it[Keys.THEME_MODE] = mode.name }
        }
    }

    suspend fun setShowCoordinates(show: Boolean) {
        withContext(Dispatchers.IO) {
            context.gambitDataStore.edit { it[Keys.SHOW_COORDINATES] = show }
        }
    }

    suspend fun setDebugProPreview(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            context.gambitDataStore.edit { it[Keys.DEBUG_PRO_PREVIEW] = enabled }
        }
    }

    suspend fun setLastSelectedBookId(bookId: String) {
        withContext(Dispatchers.IO) {
            context.gambitDataStore.edit { it[Keys.LAST_BOOK_ID] = bookId }
        }
    }

    suspend fun recordDrillDay(nowEpochMs: Long) {
        val todayDay = nowEpochMs / 86_400_000L
        withContext(Dispatchers.IO) {
            context.gambitDataStore.edit { prefs ->
                val prevDay = prefs[Keys.LAST_DRILL_DAY] ?: 0L
                val prevStreak = prefs[Keys.DAILY_STREAK] ?: 0
                val nextStreak = when {
                    prevDay == todayDay -> prevStreak.coerceAtLeast(1)
                    prevDay == todayDay - 1 -> prevStreak + 1
                    else -> 1
                }
                prefs[Keys.LAST_DRILL_DAY] = todayDay
                prefs[Keys.DAILY_STREAK] = nextStreak
            }
        }
    }

    suspend fun setLastCloudSyncMs(timestampMs: Long) {
        withContext(Dispatchers.IO) {
            context.gambitDataStore.edit { it[Keys.LAST_CLOUD_SYNC_MS] = timestampMs }
        }
    }
}
