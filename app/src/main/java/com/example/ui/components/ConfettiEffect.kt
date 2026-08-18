package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.BadgeDefinition
import com.example.ui.theme.DarkSurfaceCard
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonYellow
import kotlinx.coroutines.delay
import kotlin.random.Random

private data class ConfettiParticle(
    val x: Float,
    val initialY: Float,
    val speed: Float,
    val size: Float,
    val color: Color,
    val rotationSpeed: Float
)

@Composable
fun ConfettiOverlay(
    isVisible: Boolean,
    modifier: Modifier = Modifier
) {
    if (!isVisible) return

    val particles = remember {
        List(60) {
            ConfettiParticle(
                x = Random.nextFloat(),
                initialY = Random.nextFloat() * -0.5f,
                speed = 0.4f + Random.nextFloat() * 0.6f,
                size = 6f + Random.nextFloat() * 10f,
                color = listOf(
                    Color(0xFF00FF7F),
                    Color(0xFFFF007F),
                    Color(0xFF00E5FF),
                    Color(0xFFFFD700),
                    Color(0xFFFF8C00),
                    Color(0xFF9D00FF)
                ).random(),
                rotationSpeed = Random.nextFloat() * 360f
            )
        }
    }

    val progress = remember { Animatable(0f) }

    LaunchedEffect(isVisible) {
        if (isVisible) {
            progress.snapTo(0f)
            progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 2800, easing = LinearEasing)
            )
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height
        val currentProgress = progress.value

        particles.forEach { p ->
            val curY = (p.initialY + currentProgress * (1.2f + p.speed)) * height
            val curX = (p.x + kotlin.math.sin((currentProgress * 6f + p.x * 10f).toDouble()).toFloat() * 0.05f) * width

            if (curY in 0f..height) {
                drawRect(
                    color = p.color.copy(alpha = (1f - currentProgress * 0.7f).coerceIn(0f, 1f)),
                    topLeft = Offset(curX, curY),
                    size = Size(p.size, p.size * 1.5f)
                )
            }
        }
    }
}

@Composable
fun BadgeUnlockedBanner(
    badge: BadgeDefinition?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = badge != null,
        enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
        modifier = modifier
    ) {
        if (badge != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                badge.accentColor.copy(alpha = 0.3f),
                                DarkSurfaceCard,
                                DarkSurfaceCard
                            )
                        )
                    )
                    .border(1.5.dp, badge.accentColor, RoundedCornerShape(18.dp))
                    .clickable { onDismiss() }
                    .padding(14.dp)
                    .testTag("badge_unlocked_banner")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = badge.emoji, fontSize = 32.sp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "BADGE FREIGESCHALTET!",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Black,
                                    color = badge.accentColor,
                                    letterSpacing = 1.sp
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(text = "🎉", fontSize = 12.sp)
                            }
                            Text(
                                text = badge.title,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = badge.description,
                                fontSize = 11.sp,
                                color = Color(0xFFC8C8DC)
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(badge.accentColor.copy(alpha = 0.2f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "OK",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = badge.accentColor
                        )
                    }
                }
            }
        }
    }
}
