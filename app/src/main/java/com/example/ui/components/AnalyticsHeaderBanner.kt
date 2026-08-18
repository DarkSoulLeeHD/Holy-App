package com.example.ui.components

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.FlavorCategory
import com.example.data.repository.AnalyticsUiModel
import com.example.ui.theme.DarkSurfaceCard
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonOrange
import com.example.ui.theme.NeonPink
import com.example.ui.theme.NeonYellow
import java.util.Locale

@Composable
fun AnalyticsHeaderBanner(
    analytics: AnalyticsUiModel?,
    isMustBuyFilterActive: Boolean = false,
    onToggleMustBuyFilter: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    if (analytics == null) return

    val progress = (analytics.totalTestedCount.toFloat() / analytics.totalFlavorsCount.toFloat()).coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(targetValue = progress, label = "progress")

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(20.dp))
            .border(1.dp, Color(0xFF2E2E48), RoundedCornerShape(20.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        DarkSurfaceVariant.copy(alpha = 0.8f),
                        DarkSurfaceCard
                    )
                )
            )
            .animateContentSize()
            .padding(14.dp)
            .testTag("analytics_header_banner")
    ) {
        Column {
            // Header Title with Live Status
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(NeonGreen.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "Analytics",
                            tint = NeonGreen,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "DELUXE BOX ANALYTICS",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp,
                        color = NeonGreen
                    )
                }

                Text(
                    text = "${analytics.totalTestedCount}/${analytics.totalFlavorsCount} Getestet",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Overall Progress Bar
            LinearProgressIndicator(
                progress = { animatedProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape),
                color = NeonGreen,
                trackColor = Color(0xFF222234),
                strokeCap = StrokeCap.Round
            )

            Spacer(modifier = Modifier.height(12.dp))

            // 3 Analytical Metric Badges
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Metric 1: Taste Match %
                MetricBox(
                    modifier = Modifier.weight(1f),
                    title = "Taste Match",
                    value = "${analytics.matchScorePercent}%",
                    iconColor = NeonPink,
                    icon = Icons.Default.Favorite,
                    subtitle = "Harmonie"
                )

                // Metric 2: Top Flavor
                val topFlavorName = analytics.bestOverallFlavor?.first?.name?.split(" ")?.firstOrNull() ?: "-"
                val topScore = analytics.bestOverallFlavor?.second ?: 0.0
                val topScoreFormatted = if (topScore > 0) String.format(Locale.US, "%.1f", topScore) else "-"
                MetricBox(
                    modifier = Modifier.weight(1f),
                    title = "#1 Favorit",
                    value = if (topScore > 0) "$topFlavorName ⭐$topScoreFormatted" else "-",
                    iconColor = NeonYellow,
                    icon = Icons.Default.Stars,
                    subtitle = analytics.bestOverallFlavor?.first?.emoji ?: "🏆"
                )

                // Metric 3: Sachets Left
                MetricBox(
                    modifier = Modifier.weight(1f),
                    title = "Vorrat",
                    value = "${analytics.totalSachetsRemaining} Stk",
                    iconColor = NeonCyan,
                    icon = Icons.Default.LocalDrink,
                    subtitle = "${analytics.totalSachetsConsumed} getrunken"
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Category Completeness Pills Scrollable Row
            val categoryScroll = rememberScrollState()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(categoryScroll),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                analytics.categoryProgressList.forEach { cp ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (cp.isComplete) cp.category.accentColor.copy(alpha = 0.2f) else Color(0xFF1B1B2A))
                            .border(
                                1.dp,
                                if (cp.isComplete) cp.category.accentColor else Color(0xFF28283E),
                                RoundedCornerShape(8.dp)
                            )
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = cp.category.emoji, fontSize = 11.sp)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${cp.category.displayName}: ${cp.testedCount}/${cp.totalCount}",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (cp.isComplete) cp.category.accentColor else Color(0xFFD0D0E0)
                            )
                            if (cp.isComplete) {
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(text = "✓", fontSize = 10.sp, color = cp.category.accentColor, fontWeight = FontWeight.Black)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Must-Buy Reorder List Toggle Banner
            val mustBuyCount = analytics.mustBuyList.size
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (isMustBuyFilterActive) NeonGreen.copy(alpha = 0.25f) else Color(0xFF1A1A28))
                    .border(
                        1.dp,
                        if (isMustBuyFilterActive) NeonGreen else Color(0xFF33334A),
                        RoundedCornerShape(10.dp)
                    )
                    .clickable { onToggleMustBuyFilter() }
                    .padding(horizontal = 10.dp, vertical = 6.dp)
                    .testTag("toggle_must_buy_button")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.ShoppingBag,
                            contentDescription = "Must Buy",
                            tint = if (isMustBuyFilterActive) NeonGreen else NeonYellow,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isMustBuyFilterActive) "🛍️ Wiederkauf-Filter AKTIV" else "🛍️ Wiederkauf-Liste (Beide > 8.0⭐)",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isMustBuyFilterActive) NeonGreen else Color.White
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (isMustBuyFilterActive) NeonGreen else Color(0xFF2E2E44))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "$mustBuyCount Sorten",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            color = if (isMustBuyFilterActive) Color.Black else NeonYellow
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricBox(
    title: String,
    value: String,
    subtitle: String,
    iconColor: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF141422))
            .border(1.dp, Color(0xFF252538), RoundedCornerShape(12.dp))
            .padding(horizontal = 8.dp, vertical = 8.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(12.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = title,
                    fontSize = 10.sp,
                    color = Color(0xFFA0A0B8),
                    fontWeight = FontWeight.Medium,
                    maxLines = 1
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 1
            )
            Text(
                text = subtitle,
                fontSize = 9.sp,
                color = Color(0xFF7A7A90),
                maxLines = 1
            )
        }
    }
}
