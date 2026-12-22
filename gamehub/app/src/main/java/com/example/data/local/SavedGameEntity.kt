package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "saved_games")
data class SavedGameEntity(
  @PrimaryKey val packageName: String,
  val displayName: String,
  val isLikelyGame: Boolean,
  val categoryLabel: String,
  val addedAtMillis: Long = System.currentTimeMillis(),
  val lastLaunchedAtMillis: Long = 0L,
  val launchCount: Int = 0,
)
