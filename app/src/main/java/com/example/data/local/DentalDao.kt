package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface DentalDao {
    @Query("SELECT * FROM stage_progress ORDER BY stageId ASC")
    fun getStagesFlow(): Flow<List<StageProgressEntity>>

    @Query("SELECT * FROM stage_progress WHERE stageId = :stageId LIMIT 1")
    suspend fun getStageById(stageId: Int): StageProgressEntity?

    @Query("SELECT COUNT(*) FROM stage_progress")
    suspend fun getStageCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStages(stages: List<StageProgressEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStage(stage: StageProgressEntity)

    @Query("SELECT * FROM stickers ORDER BY isUnlocked DESC, stickerId ASC")
    fun getStickersFlow(): Flow<List<StickerEntity>>

    @Query("SELECT COUNT(*) FROM stickers")
    suspend fun getStickerCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStickers(stickers: List<StickerEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSticker(sticker: StickerEntity)

    @Query("SELECT * FROM stickers WHERE stickerId = :stickerId LIMIT 1")
    suspend fun getStickerById(stickerId: String): StickerEntity?

    @Query("SELECT * FROM daily_brush_logs ORDER BY dateKey DESC LIMIT 14")
    fun getDailyLogsFlow(): Flow<List<DailyBrushLogEntity>>

    @Query("SELECT * FROM daily_brush_logs WHERE dateKey = :dateKey LIMIT 1")
    suspend fun getDailyLog(dateKey: String): DailyBrushLogEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyLog(log: DailyBrushLogEntity)
}
