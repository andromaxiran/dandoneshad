package com.example.ui.game

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.audio.SoundEffectType
import com.example.data.preferences.AgeTier
import com.example.ui.theme.AquaSecondary
import com.example.ui.theme.BerryPop
import com.example.ui.theme.GumPink
import com.example.ui.theme.MintContainer
import com.example.ui.theme.MintPrimary
import com.example.ui.theme.OnMintContainer
import com.example.ui.theme.SunnyGold
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class TrappedFood(
    val gapIndex: Int, // 0..3 between 5 big teeth
    val progress: Float = 0f, // 0f = stuck, 1f = popped out
    val color: Color,
    val isCleared: Boolean = false
)

@Composable
fun Stage3FlossHeroCanvas(
    ageTier: AgeTier,
    onSoundEffect: (SoundEffectType) -> Unit,
    onProgressChange: (Float) -> Unit,
    onComplete: (stars: Int, score: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val foodColors = remember { listOf(Color(0xFF795548), BerryPop, Color(0xFFFFB300), Color(0xFF8BC34A)) }
    val foods = remember {
        mutableStateListOf<TrappedFood>().apply {
            repeat(4) { idx ->
                add(TrappedFood(gapIndex = idx, color = foodColors[idx]))
            }
        }
    }
    val sparkles = remember { mutableStateListOf<SparkleParticle>() }
    var flossCenter by remember { mutableStateOf<Offset?>(null) }
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }
    var clearedCount by remember { mutableIntStateOf(0) }
    var animTime by remember { mutableFloatStateOf(0f) }
    var finished by remember { mutableStateOf(false) }

    val scrubStep = if (ageTier == AgeTier.YOUNG_3_TO_5) 0.18f else 0.11f

    LaunchedEffect(clearedCount) {
        onProgressChange((clearedCount / 4f).coerceIn(0f, 1f))
        if (clearedCount >= 4 && !finished) {
            finished = true
            onComplete(3, 200)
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

                val iterator = sparkles.listIterator()
                while (iterator.hasNext()) {
                    val p = iterator.next()
                    val nextLife = p.life - dt * 2f
                    if (nextLife <= 0f) iterator.remove()
                    else iterator.set(p.copy(x = p.x + p.vx * dt, y = p.y + p.vy * dt, life = nextLife))
                }
            }
        }
    }

    fun flossMove(pos: Offset, dy: Float) {
        flossCenter = pos
        if (finished || canvasSize.width == 0) return

        val w = canvasSize.width.toFloat()
        val h = canvasSize.height.toFloat()
        val rowW = minOf(w * 0.88f, 680f)
        val gap = rowW * 0.05f
        val toothW = (rowW - gap * 4f) / 5f
        val startX = (w - rowW) / 2f

        for (i in foods.indices) {
            val f = foods[i]
            if (f.isCleared) continue
            val gapCenterX = startX + (f.gapIndex + 1) * toothW + f.gapIndex * gap + gap / 2f
            if (abs(pos.x - gapCenterX) <= (toothW * 0.6f) && abs(dy) > 1.5f) {
                val nextProg = (f.progress + scrubStep).coerceAtMost(1f)
                if (nextProg >= 1f) {
                    foods[i] = f.copy(progress = 1f, isCleared = true)
                    clearedCount += 1
                    onSoundEffect(SoundEffectType.FLOSS_PING)
                    repeat(10) { k ->
                        val angle = k * (2f * Math.PI.toFloat() / 10f)
                        sparkles.add(
                            SparkleParticle(
                                x = gapCenterX,
                                y = h * 0.52f,
                                vx = cos(angle) * (120f + Random.nextFloat() * 100f),
                                vy = sin(angle) * (120f + Random.nextFloat() * 100f),
                                radius = 10f,
                                color = if (k % 2 == 0) SunnyGold else AquaSecondary
                            )
                        )
                    }
                } else {
                    foods[i] = f.copy(progress = nextProg)
                    onSoundEffect(SoundEffectType.BRUSH_SWISH)
                }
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
                text = "خرده‌های باقی‌مانده بین دندان‌ها: ${4 - clearedCount} عدد",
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
                .testTag("stage3_floss_canvas")
                .onSizeChanged {
                    canvasSize = it
                    if (flossCenter == null && it.width > 0) {
                        flossCenter = Offset(it.width * 0.5f, it.height * 0.35f)
                    }
                }
                .pointerInput(ageTier) {
                    detectDragGestures(
                        onDragStart = { start -> flossMove(start, 6f) },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            flossMove(change.position, dragAmount.y)
                        }
                    )
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val rowW = minOf(w * 0.88f, 680f)
                val gap = rowW * 0.05f
                val toothW = (rowW - gap * 4f) / 5f
                val toothH = minOf(h * 0.42f, 250f)
                val startX = (w - rowW) / 2f
                val teethTop = h * 0.36f

                // Big friendly gum base
                drawRoundRect(
                    color = GumPink,
                    topLeft = Offset(startX - 24f, teethTop + toothH - 28f),
                    size = androidx.compose.ui.geometry.Size(rowW + 48f, toothH * 0.55f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(38f, 38f)
                )

                // Draw 5 big smiling teeth
                for (t in 0 until 5) {
                    val tx = startX + t * (toothW + gap)
                    val leftDirty = foods.getOrNull(t - 1)?.isCleared == false
                    val rightDirty = foods.getOrNull(t)?.isCleared == false
                    val plaque = if (leftDirty || rightDirty) 0.35f else 0f
                    drawCartoonTooth(
                        topLeft = Offset(tx, teethTop),
                        width = toothW,
                        height = toothH,
                        isUpper = false,
                        plaqueRatio = plaque,
                        animTime = animTime,
                        index = t
                    )
                }

                // Draw trapped food pieces in gaps
                foods.forEach { f ->
                    if (!f.isCleared) {
                        val gx = startX + (f.gapIndex + 1) * toothW + f.gapIndex * gap + gap / 2f
                        val lift = f.progress * (toothH * 0.45f)
                        val gy = teethTop + toothH * 0.48f - lift
                        val r = gap * 0.62f * (1f - f.progress * 0.3f)
                        drawCircle(color = f.color, radius = r, center = Offset(gx, gy))
                        drawCircle(color = Color.White.copy(alpha = 0.4f), radius = r * 0.32f, center = Offset(gx - r * 0.25f, gy - r * 0.25f))
                    }
                }

                // Draw glowing dental floss line & finger handles
                val fc = flossCenter ?: Offset(w * 0.5f, h * 0.35f)
                val topEnd = Offset(fc.x, (fc.y - 140f).coerceAtLeast(32f))
                val botEnd = Offset(fc.x, (fc.y + 140f).coerceAtMost(h - 32f))

                drawLine(
                    color = MintPrimary.copy(alpha = 0.4f),
                    start = topEnd,
                    end = botEnd,
                    strokeWidth = 14f,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = Color.White,
                    start = topEnd,
                    end = botEnd,
                    strokeWidth = 5f,
                    cap = StrokeCap.Round
                )
                drawCircle(color = AquaSecondary, radius = 18f, center = topEnd)
                drawCircle(color = AquaSecondary, radius = 18f, center = botEnd)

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
