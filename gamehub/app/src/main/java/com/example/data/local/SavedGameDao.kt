package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SavedGameDao {
  @Query("SELECT * FROM saved_games ORDER BY isLikelyGame DESC, lastLaunchedAtMillis DESC, displayName ASC")
  fun observeAll(): Flow<List<SavedGameEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsert(game: SavedGameEntity)

  @Query("DELETE FROM saved_games WHERE packageName = :packageName")
  suspend fun deleteByPackage(packageName: String)

  @Query(
    "UPDATE saved_games SET lastLaunchedAtMillis = :timestamp, launchCount = launchCount + 1 " +
      "WHERE packageName = :packageName"
  )
  suspend fun recordLaunch(packageName: String, timestamp: Long)
}
