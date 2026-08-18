package com.example.ui.components

import android.content.Context
import android.content.Intent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.UserProfileEntity
import com.example.data.repository.AnalyticsUiModel
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkSurfaceCard
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonOrange
import com.example.ui.theme.NeonPink
import com.example.ui.theme.NeonYellow
import com.example.ui.util.rememberHaptics
import java.util.Locale

@Composable
fun WrappedStoryPlayer(
    analytics: AnalyticsUiModel,
    modifier: Modifier = Modifier,
    user1Profile: UserProfileEntity = UserProfileEntity("user1", "Alex", "⚡", "Energy"),
    user2Profile: UserProfileEntity = UserProfileEntity("user2", "Sarah", "💖", "Iced Tea")
) {
    val totalStories = 4
    var currentStoryIndex by remember { mutableIntStateOf(0) }
    val context = LocalContext.current
    val haptics = rememberHaptics()

    Box(
        modifier = modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(24.dp))
            .background(DarkSurfaceVariant)
            .border(1.dp, Color(0xFF2A2A44), RoundedCornerShape(24.dp))
            .testTag("wrapped_story_player")
    ) {
        // Story Content with smooth transitions
        AnimatedContent(
            targetState = currentStoryIndex,
            transitionSpec = { fadeIn(animationSpec = tween(250)) togetherWith fadeOut(animationSpec = tween(250)) },
            label = "story_transition",
            modifier = Modifier.fillMaxSize()
        ) { storyIndex ->
            when (storyIndex) {
                0 -> Top3StorySlide(analytics = analytics, user1 = user1Profile, user2 = user2Profile)
                1 -> DisagreementStorySlide(analytics = analytics, user1 = user1Profile, user2 = user2Profile)
                2 -> TasteMatchStorySlide(analytics = analytics, user1 = user1Profile, user2 = user2Profile)
                3 -> BoxJourneyStorySlide(analytics = analytics, context = context, user1 = user1Profile, user2 = user2Profile)
                else -> Top3StorySlide(analytics = analytics, user1 = user1Profile, user2 = user2Profile)
            }
        }

        // Top Story Progress Indicators (Instagram Style)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            for (i in 0 until totalStories) {
                val isActive = i <= currentStoryIndex
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(if (isActive) NeonGreen else Color(0xFF3E3E58))
                )
            }
        }

        // Tap Left & Right Touch Areas for Navigation with Haptics
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 40.dp, bottom = 60.dp)
        ) {
            // Left Tap (Previous)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        if (currentStoryIndex > 0) {
                            haptics.tick()
                            currentStoryIndex--
                        }
                    }
            )

            // Right Tap (Next)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        if (currentStoryIndex < totalStories - 1) {
                            haptics.tick()
                            currentStoryIndex++
                        }
                    }
            )
        }

        // Bottom Navigation Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = {
                    if (currentStoryIndex > 0) {
                        haptics.tick()
                        currentStoryIndex--
                    }
                },
                enabled = currentStoryIndex > 0
            ) {
                Icon(
                    imageVector = Icons.Default.ChevronLeft,
                    contentDescription = "Zurück",
                    tint = if (currentStoryIndex > 0) Color.White else Color(0xFF44445A)
                )
            }

            Text(
                text = "Story ${currentStoryIndex + 1} von $totalStories",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFA0A0B8)
            )

            IconButton(
                onClick = {
                    if (currentStoryIndex < totalStories - 1) {
                        haptics.tick()
                        currentStoryIndex++
                    }
                },
                enabled = currentStoryIndex < totalStories - 1
            ) {
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = "Weiter",
                    tint = if (currentStoryIndex < totalStories - 1) Color.White else Color(0xFF44445A)
                )
            }
        }
    }
}

// ==========================================
// STORY SLIDE 1: TOP 3 COMBINED FLAVORS
// ==========================================
@Composable
private fun Top3StorySlide(
    analytics: AnalyticsUiModel,
    user1: UserProfileEntity,
    user2: UserProfileEntity
) {
    val top3 = analytics.top3Flavors

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF2A1B00),
                        DarkSurfaceCard,
                        DarkBackground
                    )
                )
            )
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(NeonYellow.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.EmojiEvents,
                    contentDescription = null,
                    tint = NeonYellow,
                    modifier = Modifier.size(30.dp)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "TOP 3 FAVORITEN",
                fontSize = 18.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.sp,
                color = NeonYellow
            )

            Text(
                text = "${user1.displayName} & ${user2.displayName}s Geschmacks-Champions",
                fontSize = 12.sp,
                color = Color(0xFFC0C0D4)
            )

            Spacer(modifier = Modifier.height(20.dp))

            if (top3.isEmpty()) {
                Text(
                    text = "Noch keine Sorten bewertet.\nStartet euer erstes Tasting!",
                    fontSize = 13.sp,
                    color = Color(0xFF8888A0),
                    textAlign = TextAlign.Center
                )
            } else {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    top3.forEachIndexed { index, (flavor, score) ->
                        val medal = when (index) {
                            0 -> "🥇 #1 Gold"
                            1 -> "🥈 #2 Silber"
                            else -> "🥉 #3 Bronze"
                        }
                        val medalColor = when (index) {
                            0 -> NeonYellow
                            1 -> Color(0xFFE0E0E0)
                            else -> Color(0xFFFFB366)
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xFF18182A))
                                .border(1.dp, medalColor.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                                .padding(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(text = flavor.emoji, fontSize = 26.sp)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = medal,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Black,
                                            color = medalColor
                                        )
                                        Text(
                                            text = flavor.name,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                        Text(
                                            text = flavor.category.displayName,
                                            fontSize = 10.sp,
                                            color = flavor.category.accentColor
                                        )
                                    }
                                }

                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(medalColor.copy(alpha = 0.2f))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "${String.format(Locale.US, "%.1f", score)} ⭐",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Black,
                                        color = medalColor
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// STORY SLIDE 2: BIGGEST DISAGREEMENT
// ==========================================
@Composable
private fun DisagreementStorySlide(
    analytics: AnalyticsUiModel,
    user1: UserProfileEntity,
    user2: UserProfileEntity
) {
    val dispute = analytics.biggestDisagreement

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF331100),
                        DarkSurfaceCard,
                        DarkBackground
                    )
                )
            )
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(NeonOrange.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.TrendingDown,
                    contentDescription = null,
                    tint = NeonOrange,
                    modifier = Modifier.size(30.dp)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "DIE GRÖSSTE KONTROVERSE",
                fontSize = 18.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.sp,
                color = NeonOrange
            )

            Text(
                text = "Hier scheiden sich ${user1.displayName}s & ${user2.displayName}s Geister!",
                fontSize = 12.sp,
                color = Color(0xFFC0C0D4)
            )

            Spacer(modifier = Modifier.height(24.dp))

            if (dispute != null) {
                val flavor = dispute.first
                val diff = dispute.second

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xFF1A1A2C))
                        .border(1.5.dp, NeonOrange.copy(alpha = 0.8f), RoundedCornerShape(20.dp))
                        .padding(18.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = flavor.emoji, fontSize = 42.sp)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = flavor.name,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                        Text(
                            text = flavor.category.displayName,
                            fontSize = 11.sp,
                            color = flavor.category.accentColor,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(NeonOrange.copy(alpha = 0.2f))
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "Δ ${String.format(Locale.US, "%.1f", diff)} PUNKTE DIFFERENZ 🌶️",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black,
                                color = NeonOrange
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "Der eine liebt es, der andere verzieht das Gesicht!",
                            fontSize = 11.sp,
                            color = Color(0xFFA0A0B8),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                Text(
                    text = "Noch keine Kontroverse entdeckt.\nBeide müssen mehr Sorten testen!",
                    fontSize = 13.sp,
                    color = Color(0xFF8888A0),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

// ==========================================
// STORY SLIDE 3: TASTE MATCH % (HARMONIE)
// ==========================================
@Composable
private fun TasteMatchStorySlide(
    analytics: AnalyticsUiModel,
    user1: UserProfileEntity,
    user2: UserProfileEntity
) {
    val match = analytics.matchScorePercent

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF330022),
                        DarkSurfaceCard,
                        DarkBackground
                    )
                )
            )
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(NeonPink.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Favorite,
                    contentDescription = null,
                    tint = NeonPink,
                    modifier = Modifier.size(30.dp)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "HARMONIE-SCORE",
                fontSize = 18.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.sp,
                color = NeonPink
            )

            Text(
                text = "${user1.avatarEmoji} ${user1.displayName} & ${user2.avatarEmoji} ${user2.displayName}",
                fontSize = 12.sp,
                color = Color(0xFFC0C0D4)
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Glowing Score Ring
            Box(
                modifier = Modifier
                    .size(130.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(
                                NeonPink.copy(alpha = 0.3f),
                                Color(0xFF1C142A)
                            )
                        )
                    )
                    .border(3.dp, NeonPink, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$match%",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                    Text(
                        text = "MATCH",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = NeonPink,
                        letterSpacing = 1.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = when {
                    match >= 90 -> "❤️ Perfektes Geschmackspaar! Ihr bestellt blind denselben Shaker."
                    match >= 75 -> "✨ Hohe Einigkeit mit spannenden individuellen Nuancen!"
                    match >= 50 -> "⚡ Bunte Mischung! Langeweile ist beim Tasting ausgeschlossen."
                    else -> "😂 Komplette Gegensätze! Zeit für einen epischen Shaker-Showdown!"
                },
                fontSize = 13.sp,
                color = Color.White,
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Medium,
                lineHeight = 18.sp,
                modifier = Modifier.padding(horizontal = 12.dp)
            )
        }
    }
}

// ==========================================
// STORY SLIDE 4: BOX JOURNEY & SOCIAL SHARE
// ==========================================
@Composable
private fun BoxJourneyStorySlide(
    analytics: AnalyticsUiModel,
    context: Context,
    user1: UserProfileEntity,
    user2: UserProfileEntity
) {
    val haptics = rememberHaptics()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF002A1E),
                        DarkSurfaceCard,
                        DarkBackground
                    )
                )
            )
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(NeonGreen.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = NeonGreen,
                    modifier = Modifier.size(30.dp)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "DIE DELUXE REISE",
                fontSize = 18.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.sp,
                color = NeonGreen
            )

            Text(
                text = "${analytics.totalTestedCount} von ${analytics.totalFlavorsCount} Sorten durchprobiert",
                fontSize = 12.sp,
                color = Color(0xFFC0C0D4)
            )

            Spacer(modifier = Modifier.height(20.dp))

            // 2 Summary Boxes
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF141A24))
                        .border(1.dp, Color(0xFF243044), RoundedCornerShape(14.dp))
                        .padding(12.dp)
                ) {
                    Column {
                        Text(text = "🥤 Getrunken", fontSize = 11.sp, color = Color(0xFFA0A0B8))
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = "${analytics.totalSachetsConsumed} Tütchen", fontSize = 14.sp, fontWeight = FontWeight.Black, color = Color(0xFF00E5FF))
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF141A24))
                        .border(1.dp, Color(0xFF243044), RoundedCornerShape(14.dp))
                        .padding(12.dp)
                ) {
                    Column {
                        Text(text = "🛍️ Must-Buys", fontSize = 11.sp, color = Color(0xFFA0A0B8))
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = "${analytics.mustBuyList.size} Sorten", fontSize = 14.sp, fontWeight = FontWeight.Black, color = NeonGreen)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 9:16 Social Export Share Button
            Button(
                onClick = {
                    haptics.heavyClick()
                    val shareText = buildString {
                        append("🥤 ${user1.displayName} (${user1.avatarEmoji}) & ${user2.displayName} (${user2.avatarEmoji})s REMIX HOLY WRAPPED 🥤\n\n")
                        append("👥 Taste Match: ${analytics.matchScorePercent}%\n")
                        analytics.bestOverallFlavor?.let {
                            append("🏆 #1 Favorit: ${it.first.emoji} ${it.first.name} (${String.format(Locale.US, "%.1f", it.second)}/10)\n")
                        }
                        analytics.biggestDisagreement?.let {
                            append("🌶️ Größter Streitpunkt: ${it.first.emoji} ${it.first.name} (Δ ${String.format(Locale.US, "%.1f", it.second)} Differenz)\n")
                        }
                        append("📦 Getestet: ${analytics.totalTestedCount}/${analytics.totalFlavorsCount} Sorten (${analytics.totalSachetsConsumed} Sachets getrunken)\n")
                        if (analytics.mustBuyList.isNotEmpty()) {
                            append("🛍️ Wiederkauf-Favoriten: ${analytics.mustBuyList.joinToString(", ") { it.name }}\n")
                        }
                        append("\n🔥 Erstellt mit der REMIX HOLY App!")
                    }
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, shareText)
                    }
                    context.startActivity(Intent.createChooser(intent, "HOLY Wrapped Story teilen"))
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("social_export_button"),
                colors = ButtonDefaults.buttonColors(containerColor = NeonGreen, contentColor = Color.Black),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(imageVector = Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("STORY ALS 9:16 HIGHLIGHT TEILEN", fontSize = 12.sp, fontWeight = FontWeight.Black)
            }
        }
    }
}
