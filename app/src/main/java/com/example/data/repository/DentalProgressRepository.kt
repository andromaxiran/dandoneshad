package com.example.data.repository

import com.example.data.local.DailyBrushLogEntity
import com.example.data.local.DentalDao
import com.example.data.local.StageProgressEntity
import com.example.data.local.StickerEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class StageMetadata(
    val stageId: Int,
    val titleFa: String,
    val subtitleFa: String,
    val instructionFa: String,
    val voiceHintFa: String
)

object DentalCatalog {
    val stages = listOf(
        StageMetadata(
            stageId = 1,
            titleFa = "شکار میکروب‌های شیرینی‌خور",
            subtitleFa = "میکروب‌ها و شکلات‌ها را با لمس کردن پاک کن!",
            instructionFa = "روی میکروب‌های رنگی بزن تا از دندان‌ها فرار کنند!",
            voiceHintFa = "سلام قهرمان! بزن روی میکروب‌های شیطون تا دندون‌ها تمیز بشن!"
        ),
        StageMetadata(
            stageId = 2,
            titleFa = "جادوی مسواک و کف‌بازی",
            subtitleFa = "خمیردندان بزن و با مسواک کف درست کن!",
            instructionFa = "اول خمیردندان را فشار بده، بعد مسواک را روی همه دندان‌ها بکش.",
            voiceHintFa = "حالا وقت مسواکه! اول خمیردندان بزن و بعد مسواک را روی دندون‌ها بکش."
        ),
        StageMetadata(
            stageId = 3,
            titleFa = "قهرمان نخ دندان",
            subtitleFa = "خرده‌های غذا را از بین دندان‌ها بیرون بیاور!",
            instructionFa = "نخ دندان درخشان را بین دندان‌ها بالا و پایین بکش.",
            voiceHintFa = "آفرین! نخ دندان را بین دندون‌ها بالا و پایین ببر تا خرده‌های غذا بیرون بیان."
        ),
        StageMetadata(
            stageId = 4,
            titleFa = "آبشار دهان‌شویه و درخشش",
            subtitleFa = "با آب نعنایی کف‌ها را بشوی و لبخند بساز!",
            instructionFa = "انگشتت را روی موج آب بکش تا همه کف‌ها شسته شوند.",
            voiceHintFa = "مرحله آخر! با آب نعنایی کف‌ها را بشور تا دندون‌هات مثل الماس بدرخشن!"
        )
    )

    val defaultStickers = listOf(
        StickerEntity(
            stickerId = "first_sparkle",
            titleFa = "اولین درخشش",
            descriptionFa = "تکمیل اولین مرحله ماجراجویی دندون شاد",
            badgeType = "SPARKLE",
            isUnlocked = false,
            unlockedAt = 0L
        ),
        StickerEntity(
            stickerId = "germ_buster",
            titleFa = "شکارچی میکروب",
            descriptionFa = "کسب ۳ ستاره در مرحله شکار میکروب‌های شیرینی‌خور",
            badgeType = "SHIELD",
            isUnlocked = false,
            unlockedAt = 0L
        ),
        StickerEntity(
            stickerId = "foam_king",
            titleFa = "پادشاه مسواک",
            descriptionFa = "تمیز کردن کامل دندان‌ها در مرحله جادوی مسواک",
            badgeType = "BRUSH",
            isUnlocked = false,
            unlockedAt = 0L
        ),
        StickerEntity(
            stickerId = "floss_hero",
            titleFa = "قهرمان نخ دندان",
            descriptionFa = "نجات فضای بین دندان‌ها از خرده‌های غذا",
            badgeType = "FLOSS",
            isUnlocked = false,
            unlockedAt = 0L
        ),
        StickerEntity(
            stickerId = "mint_waterfall",
            titleFa = "نگهبان لبخند نعنایی",
            descriptionFa = "پشت سر گذاشتن هر ۴ مرحله ماجراجویی",
            badgeType = "CROWN",
            isUnlocked = false,
            unlockedAt = 0L
        ),
        StickerEntity(
            stickerId = "morning_sun",
            titleFa = "ستاره صبحگاهی",
            descriptionFa = "ثبت اولین مسواک صبح در تقویم روزانه",
            badgeType = "SUN",
            isUnlocked = false,
            unlockedAt = 0L
        ),
        StickerEntity(
            stickerId = "night_moon",
            titleFa = "نگهبان شب",
            descriptionFa = "ثبت اولین مسواک شب پیش از خواب",
            badgeType = "MOON",
            isUnlocked = false,
            unlockedAt = 0L
        ),
        StickerEntity(
            stickerId = "super_smile",
            titleFa = "لبخند الماسی",
            descriptionFa = "جمع‌آوری حداقل ۱۰ ستاره در مراحل بازی",
            badgeType = "DIAMOND",
            isUnlocked = false,
            unlockedAt = 0L
        )
    )
}

class DentalProgressRepository(private val dao: DentalDao) {

    val stagesFlow: Flow<List<StageProgressEntity>> = dao.getStagesFlow()
    val stickersFlow: Flow<List<StickerEntity>> = dao.getStickersFlow()
    val dailyLogsFlow: Flow<List<DailyBrushLogEntity>> = dao.getDailyLogsFlow()

    suspend fun ensureSeeded() {
        if (dao.getStageCount() == 0) {
            val initialStages = DentalCatalog.stages.map { meta ->
                StageProgressEntity(
                    stageId = meta.stageId,
                    isUnlocked = meta.stageId == 1,
                    starsEarned = 0,
                    highScore = 0,
                    completedCount = 0
                )
            }
            dao.upsertStages(initialStages)
        }
        if (dao.getStickerCount() == 0) {
            dao.upsertStickers(DentalCatalog.defaultStickers)
        }
    }

    suspend fun recordStageCompletion(
        stageId: Int,
        starsEarned: Int,
        score: Int
    ): List<StickerEntity> {
        ensureSeeded()
        val current = dao.getStageById(stageId)
        val clampedStars = starsEarned.coerceIn(1, 3)
        val updated = StageProgressEntity(
            stageId = stageId,
            isUnlocked = true,
            starsEarned = maxOf(current?.starsEarned ?: 0, clampedStars),
            highScore = maxOf(current?.highScore ?: 0, score),
            completedCount = (current?.completedCount ?: 0) + 1
        )
        dao.upsertStage(updated)

        // Unlock next stage sequentially
        val nextStageId = stageId + 1
        if (nextStageId <= DentalCatalog.stages.size) {
            val next = dao.getStageById(nextStageId)
            if (next != null && !next.isUnlocked) {
                dao.upsertStage(next.copy(isUnlocked = true))
            }
        }

        val newlyUnlocked = mutableListOf<StickerEntity>()
        unlockStickerIfLocked("first_sparkle")?.let { newlyUnlocked.add(it) }
        if (stageId == 1 && clampedStars >= 3) {
            unlockStickerIfLocked("germ_buster")?.let { newlyUnlocked.add(it) }
        }
        if (stageId == 2) {
            unlockStickerIfLocked("foam_king")?.let { newlyUnlocked.add(it) }
        }
        if (stageId == 3) {
            unlockStickerIfLocked("floss_hero")?.let { newlyUnlocked.add(it) }
        }

        val allStages = dao.getStagesFlow().first()
        if (allStages.isNotEmpty() && allStages.all { it.completedCount > 0 }) {
            unlockStickerIfLocked("mint_waterfall")?.let { newlyUnlocked.add(it) }
        }
        val totalStars = allStages.sumOf { it.starsEarned }
        if (totalStars >= 10) {
            unlockStickerIfLocked("super_smile")?.let { newlyUnlocked.add(it) }
        }

        return newlyUnlocked
    }

    suspend fun recordDailyBrush(isMorning: Boolean): List<StickerEntity> {
        ensureSeeded()
        val today = todayKey()
        val existing = dao.getDailyLog(today)
        val updated = if (isMorning) {
            DailyBrushLogEntity(
                dateKey = today,
                morningDone = true,
                nightDone = existing?.nightDone ?: false
            )
        } else {
            DailyBrushLogEntity(
                dateKey = today,
                morningDone = existing?.morningDone ?: false,
                nightDone = true
            )
        }
        dao.upsertDailyLog(updated)

        val newlyUnlocked = mutableListOf<StickerEntity>()
        if (isMorning) {
            unlockStickerIfLocked("morning_sun")?.let { newlyUnlocked.add(it) }
        } else {
            unlockStickerIfLocked("night_moon")?.let { newlyUnlocked.add(it) }
        }
        return newlyUnlocked
    }

    private suspend fun unlockStickerIfLocked(stickerId: String): StickerEntity? {
        val sticker = dao.getStickerById(stickerId) ?: return null
        if (sticker.isUnlocked) return null
        val unlocked = sticker.copy(isUnlocked = true, unlockedAt = System.currentTimeMillis())
        dao.upsertSticker(unlocked)
        return unlocked
    }

    fun todayKey(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    }
}
