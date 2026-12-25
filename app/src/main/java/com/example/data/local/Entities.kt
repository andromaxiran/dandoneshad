package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "stage_progress")
data class StageProgressEntity(
    @PrimaryKey val stageId: Int,
    val isUnlocked: Boolean,
    val starsEarned: Int,
    val highScore: Int,
    val completedCount: Int
)

@Entity(tableName = "stickers")
data class StickerEntity(
    @PrimaryKey val stickerId: String,
    val titleFa: String,
    val descriptionFa: String,
    val badgeType: String,
    val isUnlocked: Boolean,
    val unlockedAt: Long
)

@Entity(tableName = "daily_brush_logs")
data class DailyBrushLogEntity(
    @PrimaryKey val dateKey: String,
    val morningDone: Boolean,
    val nightDone: Boolean
)
