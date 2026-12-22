package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [SavedGameEntity::class], version = 1, exportSchema = false)
abstract class GameHubDatabase : RoomDatabase() {
  abstract fun savedGameDao(): SavedGameDao

  companion object {
    @Volatile private var instance: GameHubDatabase? = null

    fun getInstance(context: Context): GameHubDatabase {
      return instance ?: synchronized(this) {
        instance ?: Room.databaseBuilder(
          context.applicationContext,
          GameHubDatabase::class.java,
          "gamehub_local.db",
        ).build().also { instance = it }
      }
    }
  }
}
