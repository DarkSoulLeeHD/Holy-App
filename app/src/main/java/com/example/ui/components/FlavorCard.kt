package com.example.ui.components

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.UserProfileEntity
import com.example.data.repository.FlavorUiModel
import com.example.ui.theme.DarkSurfaceCard
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonOrange
import com.example.ui.theme.NeonPink
import com.example.ui.theme.NeonYellow
import com.example.ui.util.rememberHaptics
import com.example.ui.viewmodel.ActiveUser
import java.util.Locale

@Composable
fun FlavorCard(
    item: FlavorUiModel,
    rank: Int,
    activeUser: ActiveUser,
    onCardClick: () -> Unit,
    onDecrementSachet: () -> Unit,
    onIncrementSachet: () -> Unit,
    modifier: Modifier = Modifier,
    user1Profile: UserProfileEntity = UserProfileEntity("user1", "Alex", "⚡", "Energy"),
    user2Profile: UserProfileEntity = UserProfileEntity("user2", "Sarah", "💖", "Iced Tea")
) {
    val flavor = item.flavor
    val rating = item.rating
    val inventory = item.inventory
    val haptics = rememberHaptics()

    val scoreToDisplay = when (activeUser) {
        ActiveUser.USER_1 -> rating.user1Rating
        ActiveUser.USER_2 -> rating.user2Rating
        ActiveUser.DUAL -> item.averageScore
    }

    val isOutOfStock = item.isOutOfStock
    val isMustBuy = item.isMustBuy

    val cardBorderColor = when {
        isMustBuy -> NeonGreen.copy(alpha = 0.85f)
        rank == 1 && scoreToDisplay > 0 -> NeonYellow.copy(alpha = 0.85f)
        else -> Color(0xFF222236)
    }

    val glowGradient = Brush.horizontalGradient(
        colors = listOf(
            flavor.color.copy(alpha = 0.18f),
            DarkSurfaceCard,
            DarkSurfaceCard
        )
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .border(1.dp, cardBorderColor, RoundedCornerShape(18.dp))
            .background(glowGradient)
            .animateContentSize()
            .clickable {
                haptics.tick()
                onCardClick()
            }
            .padding(12.dp)
            .testTag("flavor_card_${flavor.id}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Main Top Row: Rank, Flavor Icon with Spotify Glow, Name, Category, Score
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Rank Badge (1, 2, 3 or #)
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(
                            when (rank) {
                                1 -> NeonYellow.copy(alpha = 0.25f)
                                2 -> Color(0xFFC0C0C0).copy(alpha = 0.25f)
                                3 -> Color(0xFFCD7F32).copy(alpha = 0.25f)
                                else -> Color(0xFF1E1E2E)
                            }
                        )
                        .border(
                            1.dp,
                            when (rank) {
                                1 -> NeonYellow.copy(alpha = 0.6f)
                                2 -> Color(0xFFC0C0C0).copy(alpha = 0.6f)
                                3 -> Color(0xFFCD7F32).copy(alpha = 0.6f)
                                else -> Color(0xFF2A2A3E)
                            },
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (scoreToDisplay > 0) "#$rank" else "-",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                        color = when (rank) {
                            1 -> NeonYellow
                            2 -> Color(0xFFE0E0E0)
                            3 -> Color(0xFFFFB366)
                            else -> Color(0xFF8888A0)
                        }
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                // Flavor Avatar Box with Spotify-style Glow
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            Brush.radialGradient(
                                listOf(
                                    flavor.color.copy(alpha = 0.5f),
                                    Color(0xFF161626)
                                )
                            )
                        )
                        .border(1.5.dp, flavor.color.copy(alpha = 0.7f), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = flavor.emoji,
                        fontSize = 24.sp
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                // Center Info: Name & Category
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = flavor.name,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1
                    )

                    Spacer(modifier = Modifier.height(3.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        // Category Badge
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(flavor.category.accentColor.copy(alpha = 0.15f))
                                .border(0.5.dp, flavor.category.accentColor.copy(alpha = 0.4f), RoundedCornerShape(6.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = flavor.category.displayName,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = flavor.category.accentColor
                            )
                        }

                        // Caffeine indicator
                        Text(
                            text = if (flavor.caffeineMg > 0) "${flavor.caffeineMg}mg" else "0mg",
                            fontSize = 9.sp,
                            color = Color(0xFF8E8EA6)
                        )

                        if (isMustBuy) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(NeonGreen.copy(alpha = 0.2f))
                                    .border(0.5.dp, NeonGreen.copy(alpha = 0.6f), RoundedCornerShape(6.dp))
                                    .padding(horizontal = 5.dp, vertical = 2.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.ShoppingBag,
                                        contentDescription = "Must Buy",
                                        tint = NeonGreen,
                                        modifier = Modifier.size(10.dp)
                                    )
                                    Spacer(modifier = Modifier.width(2.dp))
                                    Text(
                                        text = "MUST BUY",
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Black,
                                        color = NeonGreen
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Primary Rating Pill
                if (item.isTested) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        NeonGreen.copy(alpha = 0.25f),
                                        NeonCyan.copy(alpha = 0.2f)
                                    )
                                )
                            )
                            .border(1.dp, NeonGreen.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                            .padding(horizontal = 8.dp, vertical = 5.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = "Rating",
                                tint = NeonYellow,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = String.format(Locale.US, "%.1f", item.averageScore),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White
                            )
                        }
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF1E1E2C))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "Ungetestet",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF8888A0)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Comparative Dual-Insight Bar: User 1 vs User 2 side-by-side with real names + Sachet Counter
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF12121E))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // User 1 Pill (Dynamic Name & Avatar)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(NeonCyan.copy(alpha = 0.15f))
                            .border(0.5.dp, NeonCyan.copy(alpha = 0.4f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 6.dp, vertical = 3.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "${user1Profile.avatarEmoji} ${user1Profile.displayName}",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = NeonCyan
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (rating.user1Rating > 0) "${String.format(Locale.US, "%.1f", rating.user1Rating)}⭐" else "-",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    // User 2 Pill (Dynamic Name & Avatar)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(NeonPink.copy(alpha = 0.15f))
                            .border(0.5.dp, NeonPink.copy(alpha = 0.4f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 6.dp, vertical = 3.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "${user2Profile.avatarEmoji} ${user2Profile.displayName}",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = NeonPink
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (rating.user2Rating > 0) "${String.format(Locale.US, "%.1f", rating.user2Rating)}⭐" else "-",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White
                            )
                        }
                    }

                    if (item.isTestedByBoth) {
                        Spacer(modifier = Modifier.width(6.dp))
                        // Opinion Delta Badge
                        val delta = item.ratingDifference
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (delta < 1.0) NeonGreen.copy(alpha = 0.15f) else NeonOrange.copy(alpha = 0.15f))
                                .padding(horizontal = 5.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "Δ ${String.format(Locale.US, "%.1f", delta)}",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (delta < 1.0) NeonGreen else NeonOrange
                            )
                        }
                    }
                }

                // Sachet Inventory Controls on the right with Haptics
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isOutOfStock) {
                        Text(
                            text = "0 übrig",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = NeonOrange
                        )
                    } else {
                        Text(
                            text = "${inventory.sachetCount} übrig",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFFAAAAAA)
                        )
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    // Quick -1 Sachet Button
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(if (inventory.sachetCount > 0) Color(0xFF28283C) else Color(0xFF181822))
                            .clickable(enabled = inventory.sachetCount > 0) {
                                haptics.click()
                                onDecrementSachet()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Remove,
                            contentDescription = "Sachet trinken (-1)",
                            tint = if (inventory.sachetCount > 0) Color.White else Color(0xFF48485C),
                            modifier = Modifier.size(12.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(3.dp))

                    // Quick +1 Sachet Button
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF28283C))
                            .clickable {
                                haptics.click()
                                onIncrementSachet()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Sachet auffüllen (+1)",
                            tint = Color.White,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }
            }
        }
    }
}
