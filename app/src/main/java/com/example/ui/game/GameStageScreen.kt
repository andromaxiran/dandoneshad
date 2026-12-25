package com.example.ui.game

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.audio.SoundEffectType
import com.example.data.preferences.AgeTier
import com.example.data.repository.DentalCatalog
import com.example.ui.theme.AquaSecondary
import com.example.ui.theme.BerryPop
import com.example.ui.theme.CreamCanvas
import com.example.ui.theme.MintContainer
import com.example.ui.theme.MintPrimary
import com.example.ui.theme.OnMintContainer
import com.example.ui.theme.SunnyGold
import com.example.ui.theme.SunnyGoldLight
import com.example.ui.viewmodel.VictorySummary
import kotlin.random.Random

@Composable
fun GameStageScreen(
    stageId: Int,
    dailyMode: String?, // null for adventure stage, "morning" or "night" for daily routine
    ageTier: AgeTier,
    isSoundEnabled: Boolean,
    victorySummary: VictorySummary?,
    onToggleSound: () -> Unit,
    onSoundEffect: (SoundEffectType) -> Unit,
    onSpeakHint: (String) -> Unit,
    onStopSpeech: () -> Unit,
    onStageComplete: (stageId: Int, stars: Int, score: Int) -> Unit,
    onDailyComplete: (isMorning: Boolean) -> Unit,
    onReplayReset: () -> Unit,
    onNavigateNextStage: (Int) -> Unit,
    onNavigateBack: () -> Unit
) {
    var sessionSeed by remember(stageId, dailyMode) { mutableIntStateOf(0) }
    var progress by remember(stageId, dailyMode, sessionSeed) { mutableFloatStateOf(0f) }
    val animatedProgress by animateFloatAsState(targetValue = progress, animationSpec = spring(), label = "stageProgress")

    val stageMeta = remember(stageId) {
        DentalCatalog.stages.firstOrNull { it.stageId == stageId } ?: DentalCatalog.stages.first()
    }

    val titleText = when (dailyMode) {
        "morning" -> "مسواک صبحگاهی"
        "night" -> "مسواک شبانه"
        else -> stageMeta.titleFa
    }

    val voicePrompt = when (dailyMode) {
        "morning" -> "صبح بخیر قهرمان! بیایید دندون‌ها را تمیز و آماده روز کنیم!"
        "night" -> "شب بخیر! قبل از خواب باید همه میکروب‌ها را با مسواک بشوریم!"
        else -> stageMeta.voiceHintFa
    }

    BackHandler {
        onStopSpeech()
        onReplayReset()
        onNavigateBack()
    }

    LaunchedEffect(stageId, dailyMode, sessionSeed) {
        progress = 0f
        onSpeakHint(voicePrompt)
    }

    DisposableEffect(Unit) {
        onDispose {
            onStopSpeech()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFFE5FAF7), CreamCanvas)
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
                .align(Alignment.Center)
        ) {
            // Top Game HUD
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = {
                        onStopSpeech()
                        onReplayReset()
                        onNavigateBack()
                    },
                    modifier = Modifier.testTag("game_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.action_back),
                        modifier = Modifier.size(26.dp)
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = titleText,
                        style = MaterialTheme.typography.titleMedium,
                        textAlign = TextAlign.Center,
                        maxLines = 1
                    )
                    Spacer(Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { animatedProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(MaterialTheme.shapes.small),
                        color = MintPrimary,
                        trackColor = MintContainer
                    )
                }

                Row {
                    IconButton(
                        onClick = { onSpeakHint(voicePrompt) },
                        modifier = Modifier.testTag("replay_voice_hint_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.RecordVoiceOver,
                            contentDescription = "پخش راهنمای صوتی",
                            tint = MintPrimary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    IconButton(
                        onClick = onToggleSound,
                        modifier = Modifier.testTag("game_sound_toggle_button")
                    ) {
                        Icon(
                            imageVector = if (isSoundEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                            contentDescription = stringResource(R.string.cd_sound_toggle),
                            tint = if (isSoundEnabled) MintPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }

            // Active 2D Stage Canvas
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                key(stageId, dailyMode, sessionSeed) {
                    if (dailyMode != null) {
                        Stage2BrushingCanvas(
                            ageTier = ageTier,
                            onSoundEffect = onSoundEffect,
                            onProgressChange = { progress = it },
                            onComplete = { _, _ ->
                                onDailyComplete(dailyMode == "morning")
                            }
                        )
                    } else {
                        when (stageId) {
                            1 -> Stage1GermHuntCanvas(
                                ageTier = ageTier,
                                onSoundEffect = onSoundEffect,
                                onProgressChange = { progress = it },
                                onComplete = { stars, score -> onStageComplete(1, stars, score) }
                            )
                            2 -> Stage2BrushingCanvas(
                                ageTier = ageTier,
                                onSoundEffect = onSoundEffect,
                                onProgressChange = { progress = it },
                                onComplete = { stars, score -> onStageComplete(2, stars, score) }
                            )
                            3 -> Stage3FlossHeroCanvas(
                                ageTier = ageTier,
                                onSoundEffect = onSoundEffect,
                                onProgressChange = { progress = it },
                                onComplete = { stars, score -> onStageComplete(3, stars, score) }
                            )
                            else -> Stage4RinseCanvas(
                                ageTier = ageTier,
                                onSoundEffect = onSoundEffect,
                                onProgressChange = { progress = it },
                                onComplete = { stars, score -> onStageComplete(4, stars, score) }
                            )
                        }
                    }
                }
            }
        }

        // Victory Celebration Overlay
        AnimatedVisibility(
            visible = victorySummary != null,
            enter = fadeIn() + scaleIn(initialScale = 0.85f)
        ) {
            victorySummary?.let { summary ->
                VictoryOverlay(
                    summary = summary,
                    onReplay = {
                        onReplayReset()
                        sessionSeed += 1
                    },
                    onNextStage = { nextId ->
                        onReplayReset()
                        onNavigateNextStage(nextId)
                    },
                    onBackToMap = {
                        onReplayReset()
                        onNavigateBack()
                    }
                )
            }
        }
    }
}

@Composable
private fun VictoryOverlay(
    summary: VictorySummary,
    onReplay: () -> Unit,
    onNextStage: (Int) -> Unit,
    onBackToMap: () -> Unit
) {
    val confetti = remember {
        val colors = listOf(SunnyGold, MintPrimary, BerryPop, AquaSecondary, Color(0xFF9C27B0))
        mutableStateListOf<ConfettiParticle>().apply {
            repeat(36) { idx ->
                add(
                    ConfettiParticle(
                        x = Random.nextFloat(),
                        y = -Random.nextFloat() * 0.4f,
                        vx = (Random.nextFloat() - 0.5f) * 0.14f,
                        vy = 0.25f + Random.nextFloat() * 0.28f,
                        size = 14f + Random.nextFloat() * 14f,
                        angle = Random.nextFloat() * 360f,
                        spin = (Random.nextFloat() - 0.5f) * 260f,
                        color = colors[idx % colors.size]
                    )
                )
            }
        }
    }

    LaunchedEffect(Unit) {
        var lastNanos = 0L
        while (true) {
            withFrameNanos { nanos ->
                if (lastNanos == 0L) lastNanos = nanos
                val dt = ((nanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                lastNanos = nanos
                for (i in confetti.indices) {
                    val c = confetti[i]
                    var ny = c.y + c.vy * dt
                    var nx = c.x + c.vx * dt
                    if (ny > 1.05f) {
                        ny = -0.05f
                        nx = Random.nextFloat()
                    }
                    confetti[i] = c.copy(x = nx, y = ny, angle = c.angle + c.spin * dt)
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xAA0C2830))
            .testTag("victory_overlay"),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            confetti.forEach { c ->
                val cx = c.x * size.width
                val cy = c.y * size.height
                rotate(c.angle, pivot = Offset(cx, cy)) {
                    drawRect(
                        color = c.color,
                        topLeft = Offset(cx - c.size / 2f, cy - c.size / 4f),
                        size = Size(c.size, c.size * 0.55f)
                    )
                }
            }
        }

        Card(
            shape = MaterialTheme.shapes.extraLarge,
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 10.dp),
            modifier = Modifier
                .padding(24.dp)
                .widthIn(max = 440.dp)
                .fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    repeat(3) { idx ->
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = stringResource(R.string.cd_star_icon),
                            tint = if (idx < summary.stars) SunnyGold else Color(0xFFE0E0E0),
                            modifier = Modifier.size(48.dp)
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))

                Text(
                    text = "آفرین قهرمان دندون‌ها!",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MintPrimary,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "امتیاز این مرحله: ${summary.score}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (summary.newlyUnlockedStickers.isNotEmpty()) {
                    Spacer(Modifier.height(16.dp))
                    Surface(
                        color = SunnyGoldLight,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = Color(0xFFE65100),
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "برچسب جدید باز شد!",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color(0xFFE65100)
                                )
                            }
                            summary.newlyUnlockedStickers.forEach { st ->
                                Text(
                                    text = "• ${st.titleFa}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(20.dp))

                val nextStageId = summary.stageId?.let { if (it < 4) it + 1 else null }
                if (nextStageId != null) {
                    Button(
                        onClick = { onNextStage(nextStageId) },
                        colors = ButtonDefaults.buttonColors(containerColor = MintPrimary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("victory_next_stage_button")
                    ) {
                        Text(stringResource(R.string.action_next_stage), style = MaterialTheme.typography.titleMedium)
                    }
                    Spacer(Modifier.height(10.dp))
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onReplay,
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("victory_replay_button")
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.action_replay))
                    }
                    Button(
                        onClick = onBackToMap,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MintContainer,
                            contentColor = OnMintContainer
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("victory_back_map_button")
                    ) {
                        Text(stringResource(R.string.action_back_to_map))
                    }
                }
            }
        }
    }
}
