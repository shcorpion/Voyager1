package com.voyager.littlewanderer.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.voyager.littlewanderer.R
import com.voyager.littlewanderer.ui.theme.Gold
import com.voyager.littlewanderer.ui.theme.Mint
import com.voyager.littlewanderer.ui.theme.Muted
import com.voyager.littlewanderer.ui.theme.Space
import com.voyager.littlewanderer.ui.theme.StarWhite
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

private data class Star(
    val x: Float,
    val y: Float,
    val radius: Float,
    val phase: Float,
    val cross: Boolean,
)

@Composable
fun SpaceScene(modifier: Modifier = Modifier) {
    var greeted by remember { mutableStateOf(false) }
    val haptics = LocalHapticFeedback.current
    val greetingAlpha by animateFloatAsState(
        targetValue = if (greeted) 1f else 0f,
        animationSpec = tween(350),
        label = "greeting",
    )
    val transition = rememberInfiniteTransition(label = "space")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(12_000, easing = LinearEasing)),
        label = "drift",
    )
    val signalProgress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(6_500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "signal",
    )
    val wave by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2_800, easing = LinearEasing)),
        label = "wave",
    )
    val stars = remember {
        val random = Random(17)
        List(52) { index ->
            Star(
                x = random.nextFloat(),
                y = random.nextFloat(),
                radius = 0.45f + random.nextFloat() * 1.15f,
                phase = random.nextFloat() * (2 * PI).toFloat(),
                cross = index % 13 == 0,
            )
        }
    }
    val textMeasurer = rememberTextMeasurer()
    val labelStyle = remember {
        TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Medium,
            fontSize = 9.sp,
            letterSpacing = 1.4.sp,
            color = Muted,
        )
    }
    val earthText = stringResource(R.string.scene_earth)
    val probeText = stringResource(R.string.scene_probe)
    val hintText = stringResource(R.string.scene_hint)
    val greetingText = stringResource(R.string.scene_greeting)
    val idleDescription = stringResource(R.string.scene_cd_idle)
    val greetingDescription = stringResource(R.string.scene_cd_greeting)
    val greetingAction = stringResource(R.string.scene_action_greeting)

    val earthLabel = remember(textMeasurer, labelStyle, earthText) {
        textMeasurer.measure(AnnotatedString(earthText), labelStyle)
    }
    val probeLabel = remember(textMeasurer, labelStyle, probeText) {
        textMeasurer.measure(AnnotatedString(probeText), labelStyle)
    }
    val hintLabel = remember(textMeasurer, hintText) {
        textMeasurer.measure(
            AnnotatedString(hintText),
            TextStyle(fontFamily = FontFamily.SansSerif, fontSize = 10.sp, color = Muted),
        )
    }
    val greetingLabel = remember(textMeasurer, greetingText) {
        textMeasurer.measure(
            AnnotatedString(greetingText),
            TextStyle(
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.sp,
                color = Space,
            ),
        )
    }

    LaunchedEffect(greeted) {
        if (greeted) {
            delay(6_000)
            greeted = false
        }
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(28.dp))
            .background(Color(0xFF0D1324))
            .border(1.dp, Color(0xFF242D43), RoundedCornerShape(28.dp))
            .semantics {
                contentDescription = if (greeted) greetingDescription else idleDescription
                onClick(label = greetingAction) {
                    greeted = true
                    true
                }
            }
            .pointerInput(Unit) {
                detectTapGestures {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    greeted = true
                }
            },
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val u = density
            val earth = Offset(size.width * 0.19f, size.height * 0.76f)
            val probe = Offset(
                x = size.width * 0.64f + sin(phase) * 4f * u,
                y = size.height * 0.43f + sin(phase * 2f) * 5f * u,
            )
            val control = Offset(size.width * 0.39f, size.height * 0.61f)

            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF20264A), Color(0xFF0D1324), Color(0xFF090E1B)),
                    center = Offset(size.width * 0.72f, size.height * 0.25f),
                    radius = size.width * 0.85f,
                ),
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF3D3159).copy(alpha = 0.18f), Color.Transparent),
                    center = Offset(size.width * 0.05f, size.height * 0.8f),
                    radius = size.width * 0.65f,
                ),
                radius = size.width * 0.65f,
                center = Offset(size.width * 0.05f, size.height * 0.8f),
            )

            stars.forEach { star ->
                val alpha = 0.25f + 0.65f * ((sin(phase * 2f + star.phase) + 1f) / 2f)
                val center = Offset(star.x * size.width, star.y * size.height)
                if (star.cross) {
                    val arm = star.radius * 3.2f * u
                    drawLine(
                        color = StarWhite.copy(alpha = alpha),
                        start = center - Offset(arm, 0f),
                        end = center + Offset(arm, 0f),
                        strokeWidth = 0.7f * u,
                    )
                    drawLine(
                        color = StarWhite.copy(alpha = alpha),
                        start = center - Offset(0f, arm),
                        end = center + Offset(0f, arm),
                        strokeWidth = 0.7f * u,
                    )
                } else {
                    drawCircle(
                        color = StarWhite.copy(alpha = alpha),
                        radius = star.radius * u,
                        center = center,
                    )
                }
            }

            for (index in 0..18) {
                val t = index / 20f
                val point = pointOnCurve(probe, control, earth, t)
                drawCircle(
                    color = Mint.copy(alpha = 0.08f + t * 0.12f),
                    radius = 0.8f * u,
                    center = point,
                )
            }
            val signal = pointOnCurve(probe, control, earth, signalProgress)
            drawCircle(Mint.copy(alpha = 0.09f), 13f * u, signal)
            drawCircle(Mint.copy(alpha = 0.25f), 6f * u, signal)
            drawCircle(Mint, 2.2f * u, signal)

            drawCircle(
                color = Mint.copy(alpha = (1f - wave) * 0.25f),
                radius = 24f * u + wave * 26f * u,
                center = earth,
                style = Stroke(width = 0.8f * u),
            )
            drawEarth(earth, 22f * u)
            drawText(
                textLayoutResult = earthLabel,
                topLeft = Offset(earth.x - earthLabel.size.width / 2f, earth.y + 34f * u),
                alpha = 0.85f,
            )

            if (greeted) {
                drawCircle(
                    color = Gold.copy(alpha = (1f - wave) * 0.22f),
                    radius = 50f * u + wave * 28f * u,
                    center = probe,
                    style = Stroke(width = 1f * u),
                )
            }
            drawVoyager(probe, u, phase)
            drawText(
                textLayoutResult = probeLabel,
                topLeft = Offset(probe.x - probeLabel.size.width / 2f, probe.y + 54f * u),
                alpha = 0.85f,
            )

            if (!greeted) {
                drawText(
                    textLayoutResult = hintLabel,
                    topLeft = Offset(
                        (size.width - hintLabel.size.width) / 2f,
                        size.height - 24f * u,
                    ),
                    alpha = 0.55f,
                )
            }

            if (greetingAlpha > 0.01f) {
                val bubbleWidth = 126f * u
                val bubbleHeight = 36f * u
                val bubbleLeft = (probe.x - bubbleWidth / 2f).coerceIn(12f * u, size.width - bubbleWidth - 12f * u)
                val bubbleTop = 15f * u
                drawRoundRect(
                    color = StarWhite.copy(alpha = greetingAlpha * 0.96f),
                    topLeft = Offset(bubbleLeft, bubbleTop),
                    size = Size(bubbleWidth, bubbleHeight),
                    cornerRadius = CornerRadius(18f * u),
                )
                val tail = Path().apply {
                    moveTo(probe.x - 5f * u, bubbleTop + bubbleHeight - 1f * u)
                    lineTo(probe.x + 5f * u, bubbleTop + bubbleHeight - 1f * u)
                    lineTo(probe.x, bubbleTop + bubbleHeight + 8f * u)
                    close()
                }
                drawPath(tail, StarWhite.copy(alpha = greetingAlpha * 0.96f))
                drawText(
                    textLayoutResult = greetingLabel,
                    topLeft = Offset(
                        bubbleLeft + (bubbleWidth - greetingLabel.size.width) / 2f,
                        bubbleTop + (bubbleHeight - greetingLabel.size.height) / 2f,
                    ),
                    alpha = greetingAlpha,
                )
                drawHeart(
                    center = Offset(probe.x + 62f * u, probe.y - 62f * u - wave * 7f * u),
                    size = 6f * u,
                    color = Color(0xFFF09CA7).copy(alpha = greetingAlpha),
                )
            }
        }

        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(Mint),
            )
            Text(
                text = stringResource(R.string.scene_region),
                modifier = Modifier.padding(start = 6.dp),
                color = Muted,
                fontSize = 9.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 1.3.sp,
            )
        }
        Text(
            text = stringResource(R.string.scene_scale_note),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 16.dp, bottom = 12.dp),
            color = Muted.copy(alpha = 0.5f),
            fontSize = 8.sp,
        )
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawEarth(center: Offset, radius: Float) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFF6ECBD8).copy(alpha = 0.2f), Color.Transparent),
            center = center,
            radius = radius * 2.3f,
        ),
        radius = radius * 2.3f,
        center = center,
    )
    drawCircle(Color(0xFF70B9CF), radius, center)
    val globe = Path().apply { addOval(Rect(center, radius)) }
    clipPath(globe) {
        drawPath(
            path = Path().apply {
                moveTo(center.x - radius * 0.7f, center.y - radius * 0.6f)
                cubicTo(
                    center.x - radius * 0.1f, center.y - radius,
                    center.x + radius * 0.35f, center.y - radius * 0.4f,
                    center.x + radius * 0.05f, center.y - radius * 0.05f,
                )
                cubicTo(
                    center.x - radius * 0.15f, center.y + radius * 0.15f,
                    center.x - radius * 0.5f, center.y + radius * 0.05f,
                    center.x - radius * 0.7f, center.y - radius * 0.6f,
                )
                close()
            },
            color = Color(0xFFA9D5AE),
        )
        drawPath(
            path = Path().apply {
                moveTo(center.x + radius * 0.35f, center.y + radius * 0.1f)
                cubicTo(
                    center.x + radius * 0.95f, center.y + radius * 0.05f,
                    center.x + radius * 0.7f, center.y + radius * 0.85f,
                    center.x + radius * 0.15f, center.y + radius * 0.65f,
                )
                close()
            },
            color = Color(0xFF91C9A5),
        )
        drawCircle(
            brush = Brush.linearGradient(
                colors = listOf(Color.Transparent, Color(0xFF12203B).copy(alpha = 0.55f)),
                start = Offset(center.x - radius, center.y),
                end = Offset(center.x + radius, center.y),
            ),
            radius = radius,
            center = center,
        )
    }
    drawCircle(
        color = Color(0xFFBDE9ED).copy(alpha = 0.65f),
        radius = radius,
        center = center,
        style = Stroke(width = radius * 0.035f),
    )
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawVoyager(
    center: Offset,
    u: Float,
    phase: Float,
) {
    withTransform({
        translate(center.x, center.y)
        rotate(degrees = sin(phase) * 3f)
    }) {
        drawLine(
            color = Color(0xFF7C879E),
            start = Offset(-18f * u, 18f * u),
            end = Offset(-69f * u, 38f * u),
            strokeWidth = 2f * u,
            cap = StrokeCap.Round,
        )
        drawCircle(Color(0xFFB6C0CC), 3f * u, Offset(-70f * u, 38.5f * u))

        drawLine(
            color = Color(0xFF818CA0),
            start = Offset(18f * u, 20f * u),
            end = Offset(67f * u, 35f * u),
            strokeWidth = 4f * u,
            cap = StrokeCap.Round,
        )
        for (index in 0..2) {
            drawRoundRect(
                color = Color(0xFF8994A5),
                topLeft = Offset((61f + index * 7f) * u, (28f + index * 2f) * u),
                size = Size(6f * u, 14f * u),
                cornerRadius = CornerRadius(2f * u),
            )
        }

        drawRoundRect(
            color = Color(0xFFC99545),
            topLeft = Offset(-23f * u, 2f * u),
            size = Size(46f * u, 42f * u),
            cornerRadius = CornerRadius(6f * u),
        )
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFFF3CD79), Color(0xFFAF7737)),
                start = Offset(-23f * u, 0f),
                end = Offset(23f * u, 35f * u),
            ),
            topLeft = Offset(-20f * u, 4f * u),
            size = Size(40f * u, 35f * u),
            cornerRadius = CornerRadius(4f * u),
        )
        for (index in 0..3) {
            drawLine(
                color = Color(0xFF8F642F).copy(alpha = 0.4f),
                start = Offset(-18f * u, (10f + index * 7f) * u),
                end = Offset(18f * u, (10f + index * 7f) * u),
                strokeWidth = 0.7f * u,
            )
        }
        drawHeart(Offset(0f, 23f * u), 4f * u, Color(0xFF7F5632))

        val dish = Path().apply {
            moveTo(-43f * u, -54f * u)
            quadraticTo(0f, -30f * u, 43f * u, -54f * u)
            quadraticTo(34f * u, -8f * u, 0f, 2f * u)
            quadraticTo(-34f * u, -8f * u, -43f * u, -54f * u)
            close()
        }
        drawPath(
            path = dish,
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFFFFF8E8), Color(0xFFCDC9BE)),
                startY = -55f * u,
                endY = 2f * u,
            ),
        )
        drawPath(dish, Color(0xFFF9F2DF), style = Stroke(width = 1.3f * u))
        drawLine(
            color = Color(0xFF7C8290),
            start = Offset(-34f * u, -49f * u),
            end = Offset(0f, -73f * u),
            strokeWidth = 1.2f * u,
        )
        drawLine(
            color = Color(0xFF7C8290),
            start = Offset(34f * u, -49f * u),
            end = Offset(0f, -73f * u),
            strokeWidth = 1.2f * u,
        )
        drawLine(
            color = Color(0xFF7C8290),
            start = Offset(0f, -31f * u),
            end = Offset(0f, -76f * u),
            strokeWidth = 1.3f * u,
        )
        drawCircle(Gold, 3.4f * u, Offset(0f, -76f * u))

        val blink = if (sin(phase * 5f) > 0.985f) 0.25f else 1f
        drawOval(
            color = Space,
            topLeft = Offset(-14.5f * u, (-37f - 2f * blink) * u),
            size = Size(4f * u, 5f * blink * u),
        )
        drawOval(
            color = Space,
            topLeft = Offset(10.5f * u, (-37f - 2f * blink) * u),
            size = Size(4f * u, 5f * blink * u),
        )
        drawCircle(Color(0xFFF0B1A7).copy(alpha = 0.65f), 3f * u, Offset(-20f * u, -28f * u))
        drawCircle(Color(0xFFF0B1A7).copy(alpha = 0.65f), 3f * u, Offset(20f * u, -28f * u))
        drawArc(
            color = Space,
            startAngle = 15f,
            sweepAngle = 150f,
            useCenter = false,
            topLeft = Offset(-6f * u, -32f * u),
            size = Size(12f * u, 9f * u),
            style = Stroke(width = 1.4f * u, cap = StrokeCap.Round),
        )
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawHeart(
    center: Offset,
    size: Float,
    color: Color,
) {
    val path = Path().apply {
        moveTo(center.x, center.y + size)
        cubicTo(
            center.x - size * 1.8f, center.y - size * 0.2f,
            center.x - size * 0.8f, center.y - size * 1.4f,
            center.x, center.y - size * 0.5f,
        )
        cubicTo(
            center.x + size * 0.8f, center.y - size * 1.4f,
            center.x + size * 1.8f, center.y - size * 0.2f,
            center.x, center.y + size,
        )
        close()
    }
    drawPath(path, color)
}

private fun pointOnCurve(start: Offset, control: Offset, end: Offset, t: Float): Offset {
    val inverse = 1f - t
    return Offset(
        x = inverse * inverse * start.x + 2f * inverse * t * control.x + t * t * end.x,
        y = inverse * inverse * start.y + 2f * inverse * t * control.y + t * t * end.y,
    )
}
