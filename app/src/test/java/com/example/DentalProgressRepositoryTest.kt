package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.DandoonDatabase
import com.example.data.repository.DentalProgressRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class DentalProgressRepositoryTest {

    private lateinit var db: DandoonDatabase
    private lateinit var repository: DentalProgressRepository

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, DandoonDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = DentalProgressRepository(db.dentalDao())
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `ensureSeeded creates four stages and eight stickers`() = runTest {
        repository.ensureSeeded()
        val stages = repository.stagesFlow.first()
        val stickers = repository.stickersFlow.first()

        assertEquals(4, stages.size)
        assertTrue(stages[0].isUnlocked)
        assertFalse(stages[1].isUnlocked)
        assertEquals(8, stickers.size)
        assertTrue(stickers.none { it.isUnlocked })
    }

    @Test
    fun `completing stage 1 with 3 stars unlocks stage 2 and two stickers`() = runTest {
        repository.ensureSeeded()
        val unlocked = repository.recordStageCompletion(stageId = 1, starsEarned = 3, score = 250)

        val stages = repository.stagesFlow.first()
        assertEquals(3, stages[0].starsEarned)
        assertEquals(250, stages[0].highScore)
        assertTrue(stages[1].isUnlocked)
        assertTrue(unlocked.any { it.stickerId == "first_sparkle" })
        assertTrue(unlocked.any { it.stickerId == "germ_buster" })
    }

    @Test
    fun `recording morning and night brush unlocks sun and moon stickers`() = runTest {
        repository.ensureSeeded()
        val morningStickers = repository.recordDailyBrush(isMorning = true)
        val nightStickers = repository.recordDailyBrush(isMorning = false)

        assertTrue(morningStickers.any { it.stickerId == "morning_sun" })
        assertTrue(nightStickers.any { it.stickerId == "night_moon" })

        val logs = repository.dailyLogsFlow.first()
        assertEquals(1, logs.size)
        assertTrue(logs[0].morningDone)
        assertTrue(logs[0].nightDone)
    }
}
