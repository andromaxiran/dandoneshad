package com.example.ui.game

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.ui.theme.AquaSecondary
import com.example.ui.theme.BerryPop
import com.example.ui.theme.DeepNavyText
import com.example.ui.theme.GumPink
import com.example.ui.theme.MintPrimary
import com.example.ui.theme.MouthBgDark
import com.example.ui.theme.PlaqueAmber
import com.example.ui.theme.SunnyGold
import com.example.ui.theme.ToothShine
import com.example.ui.theme.ToothWhite
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

data class SparkleParticle(
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val radius: Float,
    val color: Color,
    val life: Float = 1f
)

data class FoamParticle(
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val radius: Float,
    val alpha: Float = 0.85f
)

data class ConfettiParticle(
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val size: Float,
    val angle: Float,
    val spin: Float,
    val color: Color
)

fun DrawScope.drawMouthBackdrop(
    center: Offset,
    mouthWidth: Float,
    mouthHeight: Float
) {
    // Outer happy lip ring
    drawRoundRect(
        color = BerryPop.copy(alpha = 0.9f),
        topLeft = Offset(center.x - mouthWidth / 2f - 14f, center.y - mouthHeight / 2f - 14f),
        size = Size(mouthWidth + 28f, mouthHeight + 28f),
        cornerRadius = CornerRadius(mouthHeight * 0.48f, mouthHeight * 0.48f)
    )

    // Dark interior mouth
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(MouthBgDark, Color(0xFF53182D))
        ),
        topLeft = Offset(center.x - mouthWidth / 2f, center.y - mouthHeight / 2f),
        size = Size(mouthWidth, mouthHeight),
        cornerRadius = CornerRadius(mouthHeight * 0.44f, mouthHeight * 0.44f)
    )

    // Cute pink tongue at bottom center
    drawOval(
        color = Color(0xFFFF7AA2).copy(alpha = 0.72f),
        topLeft = Offset(center.x - mouthWidth * 0.28f, center.y + mouthHeight * 0.08f),
        size = Size(mouthWidth * 0.56f, mouthHeight * 0.34f)
    )

    // Upper and lower gums
    drawRoundRect(
        color = GumPink,
        topLeft = Offset(center.x - mouthWidth * 0.46f, center.y - mouthHeight * 0.48f),
        size = Size(mouthWidth * 0.92f, mouthHeight * 0.16f),
        cornerRadius = CornerRadius(24f, 24f)
    )
    drawRoundRect(
        color = GumPink,
        topLeft = Offset(center.x - mouthWidth * 0.46f, center.y + mouthHeight * 0.32f),
        size = Size(mouthWidth * 0.92f, mouthHeight * 0.16f),
        cornerRadius = CornerRadius(24f, 24f)
    )
}

fun DrawScope.drawCartoonTooth(
    topLeft: Offset,
    width: Float,
    height: Float,
    isUpper: Boolean,
    plaqueRatio: Float, // 0f = sparkling clean, 1f = dirty
    foamRatio: Float = 0f,
    animTime: Float = 0f,
    index: Int = 0
) {
    val cleanRatio = (1f - plaqueRatio).coerceIn(0f, 1f)
    val baseColor = Color(
        red = ToothWhite.red * cleanRatio + Color(0xFFFFF0C2).red * (1f - cleanRatio),
        green = ToothWhite.green * cleanRatio + Color(0xFFE7D08A).green * (1f - cleanRatio),
        blue = ToothWhite.blue * cleanRatio + Color(0xFFBA9F5A).blue * (1f - cleanRatio),
        alpha = 1f
    )

    val corner = width * 0.32f
    drawRoundRect(
        color = baseColor,
        topLeft = topLeft,
        size = Size(width, height),
        cornerRadius = CornerRadius(corner, corner)
    )

    // Outline
    drawRoundRect(
        color = DeepNavyText.copy(alpha = 0.22f),
        topLeft = topLeft,
        size = Size(width, height),
        cornerRadius = CornerRadius(corner, corner),
        style = Stroke(width = 3.5f)
    )

    // Glossy enamel highlight
    drawRoundRect(
        color = ToothShine.copy(alpha = 0.6f * cleanRatio + 0.15f),
        topLeft = Offset(topLeft.x + width * 0.14f, topLeft.y + height * 0.12f),
        size = Size(width * 0.18f, height * 0.55f),
        cornerRadius = CornerRadius(width * 0.09f, width * 0.09f)
    )

    // Plaque spots if dirty
    if (plaqueRatio > 0.08f) {
        val spotAlpha = (plaqueRatio * 0.78f).coerceIn(0f, 0.85f)
        drawCircle(
            color = PlaqueAmber.copy(alpha = spotAlpha),
            radius = width * 0.16f * plaqueRatio.coerceAtLeast(0.4f),
            center = Offset(topLeft.x + width * 0.3f, topLeft.y + height * 0.66f)
        )
        drawCircle(
            color = Color(0xFFD49A2A).copy(alpha = spotAlpha),
            radius = width * 0.12f * plaqueRatio.coerceAtLeast(0.4f),
            center = Offset(topLeft.x + width * 0.7f, topLeft.y + height * 0.35f)
        )
    }

    // Cute Kawaii face on tooth
    val faceCenterY = if (isUpper) topLeft.y + height * 0.48f else topLeft.y + height * 0.52f
    val eyeOffsetX = width * 0.18f
    val eyeRadius = width * 0.055f
    val cx = topLeft.x + width / 2f

    // Eyes
    drawCircle(color = DeepNavyText, radius = eyeRadius, center = Offset(cx - eyeOffsetX, faceCenterY - height * 0.05f))
    drawCircle(color = DeepNavyText, radius = eyeRadius, center = Offset(cx + eyeOffsetX, faceCenterY - height * 0.05f))

    // Cheeks when clean
    if (cleanRatio > 0.65f) {
        drawCircle(
            color = BerryPop.copy(alpha = 0.28f),
            radius = width * 0.08f,
            center = Offset(cx - eyeOffsetX * 1.35f, faceCenterY + height * 0.05f)
        )
        drawCircle(
            color = BerryPop.copy(alpha = 0.28f),
            radius = width * 0.08f,
            center = Offset(cx + eyeOffsetX * 1.35f, faceCenterY + height * 0.05f)
        )
    }

    // Smile or worried mouth
    val mouthPath = Path()
    val mouthW = width * 0.24f
    val mouthY = faceCenterY + height * 0.09f
    if (cleanRatio >= 0.5f) {
        mouthPath.moveTo(cx - mouthW / 2f, mouthY)
        mouthPath.quadraticTo(cx, mouthY + height * 0.12f * cleanRatio, cx + mouthW / 2f, mouthY)
    } else {
        mouthPath.moveTo(cx - mouthW / 2f, mouthY + height * 0.05f)
        mouthPath.quadraticTo(cx, mouthY - height * 0.05f, cx + mouthW / 2f, mouthY + height * 0.05f)
    }
    drawPath(
        path = mouthPath,
        color = DeepNavyText,
        style = Stroke(width = 3f, cap = StrokeCap.Round)
    )

    // Foam bubbles overlay if present
    if (foamRatio > 0.05f) {
        val bubbleCount = (5 * foamRatio).toInt().coerceAtLeast(1)
        for (b in 0 until bubbleCount) {
            val angle = animTime * 2f + b * 1.3f + index
            val bx = cx + cos(angle) * (width * 0.24f)
            val by = topLeft.y + height * (0.25f + 0.5f * ((b % 3) / 2f))
            drawCircle(
                color = Color.White.copy(alpha = 0.88f * foamRatio),
                radius = width * 0.12f,
                center = Offset(bx, by)
            )
            drawCircle(
                color = AquaSecondary.copy(alpha = 0.45f * foamRatio),
                radius = width * 0.12f,
                center = Offset(bx, by),
                style = Stroke(width = 2f)
            )
        }
    }

    // Sparkle star if super clean
    if (cleanRatio > 0.9f && foamRatio < 0.15f) {
        val pulse = 0.8f + 0.25f * sin(animTime * 4f + index)
        drawSparkleStar(
            center = Offset(topLeft.x + width * 0.82f, topLeft.y + height * 0.18f),
            radius = width * 0.13f * pulse,
            color = SunnyGold
        )
    }
}

fun DrawScope.drawCartoonGerm(
    center: Offset,
    radius: Float,
    color: Color,
    animTime: Float,
    seed: Int
) {
    val wobble = sin(animTime * 5f + seed * 1.7f) * 0.08f
    val r = radius * (1f + wobble)

    // Spiky aura
    val spikes = 8
    for (i in 0 until spikes) {
        val angle = (2.0 * PI * i / spikes) + animTime * 1.2f
        val sx = center.x + (r * 1.18f * cos(angle)).toFloat()
        val sy = center.y + (r * 1.18f * sin(angle)).toFloat()
        drawCircle(color = color, radius = r * 0.24f, center = Offset(sx, sy))
    }

    // Body
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(color.copy(alpha = 0.85f), color),
            center = Offset(center.x - r * 0.2f, center.y - r * 0.2f),
            radius = r * 1.3f
        ),
        radius = r,
        center = center
    )

    // Goofy eyes
    val eyeR = r * 0.24f
    drawCircle(color = Color.White, radius = eyeR, center = Offset(center.x - r * 0.3f, center.y - r * 0.15f))
    drawCircle(color = Color.White, radius = eyeR, center = Offset(center.x + r * 0.3f, center.y - r * 0.15f))
    drawCircle(color = DeepNavyText, radius = eyeR * 0.52f, center = Offset(center.x - r * 0.28f, center.y - r * 0.15f))
    drawCircle(color = DeepNavyText, radius = eyeR * 0.52f, center = Offset(center.x + r * 0.28f, center.y - r * 0.15f))

    // Cheeky zigzag grin
    val grin = Path().apply {
        moveTo(center.x - r * 0.4f, center.y + r * 0.25f)
        lineTo(center.x - r * 0.15f, center.y + r * 0.42f)
        lineTo(center.x + r * 0.15f, center.y + r * 0.25f)
        lineTo(center.x + r * 0.4f, center.y + r * 0.42f)
    }
    drawPath(grin, color = Color.White, style = Stroke(width = 3f, cap = StrokeCap.Round))
}

fun DrawScope.drawCartoonToothbrush(
    headCenter: Offset,
    hasPaste: Boolean,
    tiltDegrees: Float = -18f
) {
    rotate(degrees = tiltDegrees, pivot = headCenter) {
        // Long handle extending to the right
        drawRoundRect(
            brush = Brush.horizontalGradient(listOf(AquaSecondary, MintPrimary)),
            topLeft = Offset(headCenter.x - 16f, headCenter.y - 12f),
            size = Size(260f, 24f),
            cornerRadius = CornerRadius(12f, 12f)
        )
        // Grip stripe
        drawRoundRect(
            color = Color.White.copy(alpha = 0.45f),
            topLeft = Offset(headCenter.x + 90f, headCenter.y - 6f),
            size = Size(120f, 12f),
            cornerRadius = CornerRadius(6f, 6f)
        )
        // Brush head base
        drawRoundRect(
            color = Color.White,
            topLeft = Offset(headCenter.x - 42f, headCenter.y - 18f),
            size = Size(72f, 22f),
            cornerRadius = CornerRadius(11f, 11f)
        )
        // Bristles
        for (i in 0..4) {
            drawRoundRect(
                color = if (i % 2 == 0) Color(0xFFE0F7FA) else AquaSecondary.copy(alpha = 0.65f),
                topLeft = Offset(headCenter.x - 36f + i * 13f, headCenter.y - 44f),
                size = Size(9f, 28f),
                cornerRadius = CornerRadius(4f, 4f)
            )
        }
        // Toothpaste swirl on top if loaded
        if (hasPaste) {
            drawOval(
                brush = Brush.horizontalGradient(listOf(BerryPop, MintPrimary)),
                topLeft = Offset(headCenter.x - 34f, headCenter.y - 60f),
                size = Size(54f, 20f)
            )
            drawOval(
                color = Color.White.copy(alpha = 0.65f),
                topLeft = Offset(headCenter.x - 24f, headCenter.y - 56f),
                size = Size(26f, 6f)
            )
        }
    }
}

fun DrawScope.drawSparkleStar(
    center: Offset,
    radius: Float,
    color: Color
) {
    val path = Path().apply {
        moveTo(center.x, center.y - radius)
        quadraticTo(center.x, center.y, center.x + radius, center.y)
        quadraticTo(center.x, center.y, center.x, center.y + radius)
        quadraticTo(center.x, center.y, center.x - radius, center.y)
        quadraticTo(center.x, center.y, center.x, center.y - radius)
        close()
    }
    drawPath(path, color = color)
}
