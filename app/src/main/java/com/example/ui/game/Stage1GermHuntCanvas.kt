package com.example.ui.game

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.audio.SoundEffectType
import com.example.data.preferences.AgeTier
import com.example.ui.theme.BerryPop
import com.example.ui.theme.GermGreen
import com.example.ui.theme.GermPurple
import com.example.ui.theme.MintContainer
import com.example.ui.theme.OnMintContainer
import com.example.ui.theme.SunnyGold
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

private data class GermEntity(
    val id: Int,
    var nx: Float, // normalized 0..1 inside mouth area
    var ny: Float,
    var vx: Float,
    var vy: Float,
    val radiusFactor: Float,
    val color: Color,
    val isAlive: Boolean = true
)

@Composable
fun Stage1GermHuntCanvas(
    ageTier: AgeTier,
    onSoundEffect: (SoundEffectType) -> Unit,
    onProgressChange: (Float) -> Unit,
    onComplete: (stars: Int, score: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val totalGerms = if (ageTier == AgeTier.YOUNG_3_TO_5) 8 else 12
    val germPalette = remember { listOf(GermPurple, GermGreen, BerryPop, Color(0xFFFF8A65)) }
    val germs = remember(ageTier) {
        mutableStateListOf<GermEntity>().apply {
            repeat(totalGerms) { idx ->
                add(
                    GermEntity(
                        id = idx,
                        nx = 0.16f + (idx % 4) * 0.22f + Random.nextFloat() * 0.05f,
                        ny = if (idx % 2 == 0) 0.28f + Random.nextFloat() * 0.1f else 0.68f + Random.nextFloat() * 0.08f,
                        vx = (Random.nextFloat() - 0.5f) * if (ageTier == AgeTier.YOUNG_3_TO_5) 0.16f else 0.28f,
                        vy = (Random.nextFloat() - 0.5f) * if (ageTier == AgeTier.YOUNG_3_TO_5) 0.12f else 0.22f,
                        radiusFactor = if (ageTier == AgeTier.YOUNG_3_TO_5) 0.068f else 0.056f,
                        color = germPalette[idx % germPalette.size]
                    )
                )
            }
        }
    }
    val sparkles = remember { mutableStateListOf<SparkleParticle>() }
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }
    var clearedCount by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var animTime by remember { mutableFloatStateOf(0f) }
    var finished by remember { mutableStateOf(false) }

    LaunchedEffect(clearedCount) {
        val progress = (clearedCount.toFloat() / totalGerms).coerceIn(0f, 1f)
        onProgressChange(progress)
        if (clearedCount >= totalGerms && !finished) {
            finished = true
            onComplete(3, score + 100)
        }
    }

    LaunchedEffect(Unit) {
        var lastNanos = 0L
        while (true) {
            withFrameNanos { nanos ->
                if (lastNanos == 0L) lastNanos = nanos
                val dt = ((nanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                lastNanos = nanos
                animTime += dt

                // Move alive germs gently inside mouth
                for (i in germs.indices) {
                    val g = germs[i]
                    if (!g.isAlive) continue
                    var nx = g.nx + g.vx * dt
                    var ny = g.ny + g.vy * dt
                    var vx = g.vx
                    var vy = g.vy
                    if (nx < 0.14f || nx > 0.86f) {
                        vx = -vx
                        nx = nx.coerceIn(0.14f, 0.86f)
                    }
                    if (ny < 0.22f || ny > 0.78f) {
                        vy = -vy
                        ny = ny.coerceIn(0.22f, 0.78f)
                    }
                    germs[i] = g.copy(nx = nx, ny = ny, vx = vx, vy = vy)
                }

                // Update sparkle particles
                val iterator = sparkles.listIterator()
                while (iterator.hasNext()) {
                    val p = iterator.next()
                    val nextLife = p.life - dt * 2.2f
                    if (nextLife <= 0f) {
                        iterator.remove()
                    } else {
                        iterator.set(
                            p.copy(
                                x = p.x + p.vx * dt,
                                y = p.y + p.vy * dt,
                                life = nextLife
                            )
                        )
                    }
                }
            }
        }
    }

    fun zapAt(touch: Offset) {
        if (canvasSize.width == 0 || canvasSize.height == 0 || finished) return
        val w = canvasSize.width.toFloat()
        val h = canvasSize.height.toFloat()
        val mouthW = minOf(w * 0.86f, 640f)
        val mouthH = minOf(h * 0.72f, 480f)
        val left = (w - mouthW) / 2f
        val top = (h - mouthH) / 2f

        for (i in germs.indices) {
            val g = germs[i]
            if (!g.isAlive) continue
            val gx = left + g.nx * mouthW
            val gy = top + g.ny * mouthH
            val hitRadius = mouthW * g.radiusFactor * 1.45f
            if (hypot(touch.x - gx, touch.y - gy) <= hitRadius) {
                germs[i] = g.copy(isAlive = false)
                clearedCount += 1
                score += 25
                onSoundEffect(SoundEffectType.GERM_ZAP)
                repeat(8) { k ->
                    val angle = k * (2f * Math.PI.toFloat() / 8f)
                    val speed = 130f + Random.nextFloat() * 120f
                    sparkles.add(
                        SparkleParticle(
                            x = gx,
                            y = gy,
                            vx = cos(angle) * speed,
                            vy = sin(angle) * speed,
                            radius = 10f + Random.nextFloat() * 8f,
                            color = if (k % 2 == 0) SunnyGold else Color.White
                        )
                    )
                }
                break
            }
        }
    }

    Column(modifier = modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(
            color = MintContainer,
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 4.dp)
                .fillMaxWidth()
        ) {
            Text(
                text = "میکروب‌های باقی‌مانده: ${totalGerms - clearedCount} عدد  |  امتیاز: $score",
                style = MaterialTheme.typography.titleMedium,
                color = OnMintContainer,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(vertical = 10.dp, horizontal = 12.dp)
            )
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .testTag("stage1_germ_canvas")
                .onSizeChanged { canvasSize = it }
                .pointerInput(ageTier) {
                    detectTapGestures { offset -> zapAt(offset) }
                }
                .pointerInput(ageTier) {
                    detectDragGestures { change, _ ->
                        change.consume()
                        zapAt(change.position)
                    }
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val mouthW = minOf(size.width * 0.86f, 640f)
                val mouthH = minOf(size.height * 0.72f, 480f)
                val left = center.x - mouthW / 2f
                val top = center.y - mouthH / 2f

                drawMouthBackdrop(center, mouthW, mouthH)

                val toothGap = mouthW * 0.03f
                val toothW = (mouthW * 0.78f - toothGap * 3f) / 4f
                val toothH = mouthH * 0.27f
                val startX = center.x - (toothW * 4f + toothGap * 3f) / 2f
                val remainingRatio = ((totalGerms - clearedCount).toFloat() / totalGerms).coerceIn(0f, 1f)

                for (col in 0 until 4) {
                    val tx = startX + col * (toothW + toothGap)
                    drawCartoonTooth(
                        topLeft = Offset(tx, center.y - mouthH * 0.42f),
                        width = toothW,
                        height = toothH,
                        isUpper = true,
                        plaqueRatio = remainingRatio * 0.6f,
                        animTime = animTime,
                        index = col
                    )
                    drawCartoonTooth(
                        topLeft = Offset(tx, center.y + mouthH * 0.15f),
                        width = toothW,
                        height = toothH,
                        isUpper = false,
                        plaqueRatio = remainingRatio * 0.6f,
                        animTime = animTime,
                        index = col + 4
                    )
                }

                germs.forEach { g ->
                    if (g.isAlive) {
                        drawCartoonGerm(
                            center = Offset(left + g.nx * mouthW, top + g.ny * mouthH),
                            radius = mouthW * g.radiusFactor,
                            color = g.color,
                            animTime = animTime,
                            seed = g.id
                        )
                    }
                }

                sparkles.forEach { s ->
                    drawSparkleStar(
                        center = Offset(s.x, s.y),
                        radius = s.radius * s.life,
                        color = s.color.copy(alpha = s.life)
                    )
                }
            }
        }
    }
}
