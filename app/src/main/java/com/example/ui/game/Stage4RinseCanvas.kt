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
import com.example.ui.theme.AquaContainer
import com.example.ui.theme.AquaSecondary
import com.example.ui.theme.OnAquaContainer
import com.example.ui.theme.SunnyGold
import kotlin.math.hypot
import kotlin.random.Random

@Composable
fun Stage4RinseCanvas(
    ageTier: AgeTier,
    onSoundEffect: (SoundEffectType) -> Unit,
    onProgressChange: (Float) -> Unit,
    onComplete: (stars: Int, score: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val toothFoam = remember {
        mutableStateListOf<Float>().apply {
            repeat(8) { add(1f) }
        }
    }
    val droplets = remember { mutableStateListOf<FoamParticle>() }
    var waterPointer by remember { mutableStateOf<Offset?>(null) }
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }
    var animTime by remember { mutableFloatStateOf(0f) }
    var finished by remember { mutableStateOf(false) }

    val rinseRate = if (ageTier == AgeTier.YOUNG_3_TO_5) 0.16f else 0.1f

    LaunchedEffect(toothFoam.toList()) {
        val rinsed = toothFoam.map { 1f - it }.average().toFloat().coerceIn(0f, 1f)
        onProgressChange(rinsed)
        if (toothFoam.all { it <= 0.08f } && !finished) {
            finished = true
            onComplete(3, 220)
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

                val iterator = droplets.listIterator()
                while (iterator.hasNext()) {
                    val d = iterator.next()
                    val nextAlpha = d.alpha - dt * 1.1f
                    if (nextAlpha <= 0f) iterator.remove()
                    else iterator.set(d.copy(x = d.x + d.vx * dt, y = d.y + d.vy * dt + 40f * dt, alpha = nextAlpha))
                }
            }
        }
    }

    fun splashAt(pos: Offset) {
        waterPointer = pos
        if (finished || canvasSize.width == 0) return

        val w = canvasSize.width.toFloat()
        val h = canvasSize.height.toFloat()
        val center = Offset(w / 2f, h / 2f)
        val mouthW = minOf(w * 0.86f, 640f)
        val mouthH = minOf(h * 0.72f, 480f)
        val toothGap = mouthW * 0.03f
        val toothW = (mouthW * 0.78f - toothGap * 3f) / 4f
        val toothH = mouthH * 0.27f
        val startX = center.x - (toothW * 4f + toothGap * 3f) / 2f

        var splashed = false
        for (i in 0 until 8) {
            val isUpper = i < 4
            val col = i % 4
            val tx = startX + col * (toothW + toothGap) + toothW / 2f
            val ty = if (isUpper) center.y - mouthH * 0.42f + toothH / 2f else center.y + mouthH * 0.15f + toothH / 2f
            if (hypot(pos.x - tx, pos.y - ty) <= toothW * 1.0f) {
                splashed = true
                if (toothFoam[i] > 0f) {
                    toothFoam[i] = (toothFoam[i] - rinseRate).coerceAtLeast(0f)
                }
            }
        }
        if (splashed) {
            onSoundEffect(SoundEffectType.WATER_SPLASH)
            if (droplets.size < 50) {
                repeat(3) {
                    droplets.add(
                        FoamParticle(
                            x = pos.x + (Random.nextFloat() - 0.5f) * 50f,
                            y = pos.y + (Random.nextFloat() - 0.5f) * 50f,
                            vx = (Random.nextFloat() - 0.5f) * 140f,
                            vy = (Random.nextFloat() - 0.5f) * 140f,
                            radius = 7f + Random.nextFloat() * 10f
                        )
                    )
                }
            }
        }
    }

    Column(modifier = modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(
            color = AquaContainer,
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 4.dp)
                .fillMaxWidth()
        ) {
            Text(
                text = "انگشتت را روی کف‌ها بکش تا با آب نعنایی شسته شوند!",
                style = MaterialTheme.typography.titleMedium,
                color = OnAquaContainer,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(vertical = 10.dp, horizontal = 12.dp)
            )
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .testTag("stage4_rinse_canvas")
                .onSizeChanged { canvasSize = it }
                .pointerInput(ageTier) {
                    detectDragGestures(
                        onDragStart = { start -> splashAt(start) },
                        onDrag = { change, _ ->
                            change.consume()
                            splashAt(change.position)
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
                    drawCartoonTooth(
                        topLeft = Offset(tx, ty),
                        width = toothW,
                        height = toothH,
                        isUpper = isUpper,
                        plaqueRatio = 0f,
                        foamRatio = toothFoam[i],
                        animTime = animTime,
                        index = i
                    )
                }

                droplets.forEach { d ->
                    drawCircle(
                        color = AquaSecondary.copy(alpha = d.alpha * 0.75f),
                        radius = d.radius,
                        center = Offset(d.x, d.y)
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = d.alpha * 0.9f),
                        radius = d.radius * 0.38f,
                        center = Offset(d.x - d.radius * 0.25f, d.y - d.radius * 0.25f)
                    )
                }

                waterPointer?.let { ptr ->
                    drawCircle(
                        color = AquaSecondary.copy(alpha = 0.28f),
                        radius = 48f,
                        center = ptr
                    )
                    drawSparkleStar(center = ptr, radius = 22f, color = SunnyGold)
                }
            }
        }
    }
}
