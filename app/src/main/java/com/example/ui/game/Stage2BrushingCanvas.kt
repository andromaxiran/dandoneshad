package com.example.ui.game

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import com.example.ui.theme.AquaSecondary
import com.example.ui.theme.BerryPop
import com.example.ui.theme.MintContainer
import com.example.ui.theme.MintPrimary
import com.example.ui.theme.OnMintContainer
import kotlin.math.hypot
import kotlin.random.Random

@Composable
fun Stage2BrushingCanvas(
    ageTier: AgeTier,
    onSoundEffect: (SoundEffectType) -> Unit,
    onProgressChange: (Float) -> Unit,
    onComplete: (stars: Int, score: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var hasPaste by remember { mutableStateOf(false) }
    val plaqueLevels = remember {
        mutableStateListOf<Float>().apply {
            repeat(8) { add(1f) }
        }
    }
    val foamParticles = remember { mutableStateListOf<FoamParticle>() }
    var brushPos by remember { mutableStateOf<Offset?>(null) }
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }
    var animTime by remember { mutableFloatStateOf(0f) }
    var finished by remember { mutableStateOf(false) }

    val cleanRate = if (ageTier == AgeTier.YOUNG_3_TO_5) 0.14f else 0.085f

    LaunchedEffect(plaqueLevels.toList()) {
        val avgClean = plaqueLevels.map { 1f - it }.average().toFloat().coerceIn(0f, 1f)
        onProgressChange(avgClean)
        if (plaqueLevels.all { it <= 0.08f } && !finished) {
            finished = true
            onComplete(3, 180)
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

                val iterator = foamParticles.listIterator()
                while (iterator.hasNext()) {
                    val f = iterator.next()
                    val nextAlpha = f.alpha - dt * 0.9f
                    if (nextAlpha <= 0f) {
                        iterator.remove()
                    } else {
                        iterator.set(
                            f.copy(
                                x = f.x + f.vx * dt,
                                y = f.y + f.vy * dt,
                                alpha = nextAlpha
                            )
                        )
                    }
                }
            }
        }
    }

    fun scrubAt(pos: Offset) {
        brushPos = pos
        if (!hasPaste || finished || canvasSize.width == 0) return

        val w = canvasSize.width.toFloat()
        val h = canvasSize.height.toFloat()
        val center = Offset(w / 2f, h / 2f)
        val mouthW = minOf(w * 0.86f, 640f)
        val mouthH = minOf(h * 0.72f, 480f)
        val toothGap = mouthW * 0.03f
        val toothW = (mouthW * 0.78f - toothGap * 3f) / 4f
        val toothH = mouthH * 0.27f
        val startX = center.x - (toothW * 4f + toothGap * 3f) / 2f

        var hitAny = false
        for (i in 0 until 8) {
            val isUpper = i < 4
            val col = i % 4
            val tx = startX + col * (toothW + toothGap) + toothW / 2f
            val ty = if (isUpper) {
                center.y - mouthH * 0.42f + toothH / 2f
            } else {
                center.y + mouthH * 0.15f + toothH / 2f
            }
            if (hypot(pos.x - tx, pos.y - ty) <= toothW * 0.92f) {
                hitAny = true
                if (plaqueLevels[i] > 0f) {
                    plaqueLevels[i] = (plaqueLevels[i] - cleanRate).coerceAtLeast(0f)
                }
            }
        }

        if (hitAny) {
            onSoundEffect(SoundEffectType.BRUSH_SWISH)
            if (foamParticles.size < 45) {
                repeat(2) {
                    foamParticles.add(
                        FoamParticle(
                            x = pos.x + (Random.nextFloat() - 0.5f) * 38f,
                            y = pos.y + (Random.nextFloat() - 0.5f) * 38f,
                            vx = (Random.nextFloat() - 0.5f) * 60f,
                            vy = -25f - Random.nextFloat() * 45f,
                            radius = 8f + Random.nextFloat() * 12f
                        )
                    )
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
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (!hasPaste) {
                        "قدم ۱: خمیردندان را روی مسواک بزن!"
                    } else {
                        "قدم ۲: مسواک را روی همه دندان‌ها بکش!"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    color = OnMintContainer,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Start
                )
                if (!hasPaste) {
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = {
                            hasPaste = true
                            onSoundEffect(SoundEffectType.TAP_POP)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = BerryPop),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("squeeze_toothpaste_button")
                    ) {
                        Text("خمیردندان بزن!", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .testTag("stage2_brush_canvas")
                .onSizeChanged {
                    canvasSize = it
                    if (brushPos == null && it.width > 0) {
                        brushPos = Offset(it.width * 0.5f, it.height * 0.52f)
                    }
                }
                .pointerInput(hasPaste, ageTier) {
                    detectDragGestures(
                        onDragStart = { start -> scrubAt(start) },
                        onDrag = { change, _ ->
                            change.consume()
                            scrubAt(change.position)
                        }
                    )
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val mouthW = minOf(size.width * 0.86f, 640f)
                val mouthH = minOf(size.height * 0.72f, 480f)

                drawMouthBackdrop(center, mouthW, mouthH)

                val toothGap = mouthW * 0.03f
                val toothW = (mouthW * 0.78f - toothGap * 3f) / 4f
                val toothH = mouthH * 0.27f
                val startX = center.x - (toothW * 4f + toothGap * 3f) / 2f

                for (i in 0 until 8) {
                    val isUpper = i < 4
                    val col = i % 4
                    val tx = startX + col * (toothW + toothGap)
                    val ty = if (isUpper) center.y - mouthH * 0.42f else center.y + mouthH * 0.15f
                    val foam = if (hasPaste) (1f - plaqueLevels[i]) * 0.75f else 0f
                    drawCartoonTooth(
                        topLeft = Offset(tx, ty),
                        width = toothW,
                        height = toothH,
                        isUpper = isUpper,
                        plaqueRatio = plaqueLevels[i],
                        foamRatio = foam,
                        animTime = animTime,
                        index = i
                    )
                }

                foamParticles.forEach { f ->
                    drawCircle(
                        color = Color.White.copy(alpha = f.alpha),
                        radius = f.radius,
                        center = Offset(f.x, f.y)
                    )
                    drawCircle(
                        color = AquaSecondary.copy(alpha = f.alpha * 0.45f),
                        radius = f.radius,
                        center = Offset(f.x, f.y),
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2f)
                    )
                }

                val currentBrush = brushPos ?: Offset(size.width * 0.5f, size.height * 0.5f)
                drawCartoonToothbrush(
                    headCenter = currentBrush,
                    hasPaste = hasPaste,
                    tiltDegrees = -15f + kotlin.math.sin(animTime * 4f) * 4f
                )
            }
        }
    }
}
