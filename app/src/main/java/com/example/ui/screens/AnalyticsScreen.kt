package com.example.ui.screens

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.ViewCarousel
import androidx.compose.material.icons.filled.ViewList
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.BadgeCatalog
import com.example.data.model.FlavorCategory
import com.example.ui.components.AchievementsDialog
import com.example.ui.components.ShoppingListDialog
import com.example.ui.components.WrappedStoryPlayer
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkSurfaceCard
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonPink
import com.example.ui.theme.NeonYellow
import com.example.ui.util.rememberHaptics
import com.example.ui.viewmodel.HolyViewModel
import java.util.Locale

@Composable
fun AnalyticsScreen(
    viewModel: HolyViewModel,
    modifier: Modifier = Modifier
) {
    val analytics by viewModel.analytics.collectAsState()
    val achievements by viewModel.achievements.collectAsState()
    val user1Profile by viewModel.user1Profile.collectAsState()
    val user2Profile by viewModel.user2Profile.collectAsState()
    val context = LocalContext.current
    val haptics = rememberHaptics()

    var isStoryViewActive by remember { mutableStateOf(true) }
    var showShoppingList by remember { mutableStateOf(false) }
    var showAchievementsDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(DarkBackground)
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .testTag("analytics_screen")
    ) {
        // Header & View Mode Switcher
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(NeonPink.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = NeonPink,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "HOLY WRAPPED",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp,
                        color = Color.White
                    )
                    Text(
                        text = if (isStoryViewActive) "Story-Erlebnis 🎬" else "Detaillierte Analyse 📊",
                        fontSize = 11.sp,
                        color = Color(0xFFA0A0B8)
                    )
                }
            }

            // Story / List Switcher Button
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF202034))
                    .border(1.dp, Color(0xFF33334A), RoundedCornerShape(10.dp))
                    .clickable {
                        haptics.tick()
                        isStoryViewActive = !isStoryViewActive
                    }
                    .padding(horizontal = 10.dp, vertical = 6.dp)
                    .testTag("toggle_story_mode_button")
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (isStoryViewActive) Icons.Default.ViewList else Icons.Default.ViewCarousel,
                        contentDescription = "Toggle",
                        tint = NeonGreen,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isStoryViewActive) "Tabelle" else "Story",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Quick Action Shortcuts: Badges & Shopping List
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Badges Shortcut
            val unlockedCount = achievements.map { it.badgeId }.toSet().size
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(DarkSurfaceCard)
                    .border(1.dp, NeonYellow.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                    .clickable {
                        haptics.click()
                        showAchievementsDialog = true
                    }
                    .padding(horizontal = 10.dp, vertical = 8.dp)
                    .testTag("open_achievements_button")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "🏆", fontSize = 16.sp)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "Badges", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                    Text(text = "$unlockedCount/6", fontSize = 11.sp, fontWeight = FontWeight.Black, color = NeonYellow)
                }
            }

            // Shopping List Shortcut
            val shoppingItemsCount = analytics?.mustBuyFullItems?.size ?: 0
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(DarkSurfaceCard)
                    .border(1.dp, NeonGreen.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                    .clickable {
                        haptics.click()
                        showShoppingList = true
                    }
                    .padding(horizontal = 10.dp, vertical = 8.dp)
                    .testTag("open_shopping_list_button")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "🛒", fontSize = 16.sp)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "Einkaufszettel", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                    Text(text = "$shoppingItemsCount", fontSize = 11.sp, fontWeight = FontWeight.Black, color = NeonGreen)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (analytics == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Lade Analysedaten...", color = Color.White)
            }
            return
        }

        val data = analytics!!

        if (isStoryViewActive) {
            // Instagram / Spotify Story Player View with Dynamic User Profiles
            WrappedStoryPlayer(
                analytics = data,
                user1Profile = user1Profile,
                user2Profile = user2Profile,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            // Detailed Analytics List View
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                // Match Score Hero Card
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .border(1.dp, NeonPink.copy(alpha = 0.5f), RoundedCornerShape(20.dp)),
                    colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    listOf(NeonPink.copy(alpha = 0.15f), DarkSurfaceCard)
                                )
                            )
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "${data.matchScorePercent}% TASTE MATCH",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Harmonie zwischen ${user1Profile.displayName} (${user1Profile.avatarEmoji}) und ${user2Profile.displayName} (${user2Profile.avatarEmoji})",
                            fontSize = 12.sp,
                            color = Color(0xFFA0A0B8)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Must-Buy Reorder List Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "🛍️ WIEDERKAUF-LISTE (>8.0 ⭐)",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black,
                                color = NeonGreen
                            )
                            Text(
                                text = "${data.mustBuyList.size} Sorten",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFA0A0B8)
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        if (data.mustBuyList.isNotEmpty()) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                data.mustBuyList.forEach { flavor ->
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Color(0xFF161626))
                                            .padding(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(text = "${flavor.emoji} ${flavor.name}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                            Text(text = flavor.category.displayName, fontSize = 10.sp, color = flavor.category.accentColor)
                                        }
                                    }
                                }
                            }
                        } else {
                            Text(
                                text = "Noch keine Sorte von beiden über 8.0 bewertet.",
                                fontSize = 11.sp,
                                color = Color(0xFF7A7A90)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Category Completeness Breakdown
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "KATEGORIE-FORTSCHRITT",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFFA0A0B8)
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        data.categoryProgressList.forEach { cp ->
                            Column(modifier = Modifier.padding(vertical = 4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "${cp.category.emoji} ${cp.category.displayName} (${cp.testedCount}/${cp.totalCount})",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    Text(
                                        text = if (cp.averageRating > 0) "${String.format(Locale.US, "%.1f", cp.averageRating)}⭐" else "-",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = cp.category.accentColor
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                LinearProgressIndicator(
                                    progress = { (cp.testedCount.toFloat() / cp.totalCount.toFloat()).coerceIn(0f, 1f) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(5.dp)
                                        .clip(CircleShape),
                                    color = cp.category.accentColor,
                                    trackColor = Color(0xFF222235)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Share Button with dynamic names
                Button(
                    onClick = {
                        haptics.heavyClick()
                        val shareText = "🥤 HOLY WRAPPED von ${user1Profile.displayName} & ${user2Profile.displayName}:\nMatch: ${data.matchScorePercent}%\nGetestet: ${data.totalTestedCount}/${data.totalFlavorsCount} Sorten!\nGeteilt aus der REMIX HOLY App!"
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, shareText)
                        }
                        context.startActivity(Intent.createChooser(intent, "HOLY Wrapped teilen"))
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = NeonGreen, contentColor = Color.Black),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(imageVector = Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("HIGHLIGHTS TEILEN", fontSize = 12.sp, fontWeight = FontWeight.Black)
                }

                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }

    // Dialogs
    if (showAchievementsDialog) {
        AchievementsDialog(
            unlockedEntities = achievements,
            onDismiss = { showAchievementsDialog = false }
        )
    }

    if (showShoppingList) {
        ShoppingListDialog(
            items = analytics?.mustBuyFullItems ?: emptyList(),
            onDismiss = { showShoppingList = false }
        )
    }
}
