package com.example.ui.components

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.local.UserProfileEntity
import com.example.data.repository.FlavorUiModel
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkSurfaceCard
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonOrange
import com.example.ui.theme.NeonPink
import com.example.ui.theme.NeonYellow
import com.example.ui.util.rememberHaptics
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun TastingDetailDialog(
    item: FlavorUiModel,
    onDismiss: () -> Unit,
    onSaveRating: (u1Rating: Double, u2Rating: Double, u1Note: String, u2Note: String) -> Unit,
    onDecrementSachet: () -> Unit,
    onIncrementSachet: () -> Unit,
    user1Profile: UserProfileEntity = UserProfileEntity("user1", "Alex", "⚡", "Energy"),
    user2Profile: UserProfileEntity = UserProfileEntity("user2", "Sarah", "💖", "Iced Tea")
) {
    val flavor = item.flavor
    val haptics = rememberHaptics()

    var user1Rating by remember { mutableFloatStateOf(item.rating.user1Rating.toFloat()) }
    var user2Rating by remember { mutableFloatStateOf(item.rating.user2Rating.toFloat()) }
    var user1Note by remember { mutableStateOf(item.rating.user1Note) }
    var user2Note by remember { mutableStateOf(item.rating.user2Note) }

    val liveDiff = abs(user1Rating - user2Rating)
    val isLiveMustBuy = user1Rating >= 8.0f && user2Rating >= 8.0f

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
                .clip(RoundedCornerShape(24.dp))
                .border(1.dp, flavor.color.copy(alpha = 0.5f), RoundedCornerShape(24.dp))
                .testTag("tasting_dialog_${flavor.id}"),
            colors = CardDefaults.cardColors(containerColor = DarkBackground)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp)
            ) {
                // Header with Emoji, Name, Category & Close
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    Brush.radialGradient(
                                        listOf(flavor.color.copy(alpha = 0.6f), Color(0xFF181828))
                                    )
                                )
                                .border(1.dp, flavor.color, RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = flavor.emoji, fontSize = 24.sp)
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column {
                            Text(
                                text = flavor.name,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White
                            )
                            Text(
                                text = "${flavor.category.displayName} • ${flavor.category.caffeineInfo}",
                                fontSize = 11.sp,
                                color = flavor.category.accentColor,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_tasting_dialog")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = Color.White
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Description
                Text(
                    text = flavor.description,
                    fontSize = 12.sp,
                    color = Color(0xFFC0C0D4),
                    lineHeight = 16.sp
                )

                Spacer(modifier = Modifier.height(14.dp))

                // ==========================================
                // DEEP ANALYTICS BOX (The Comparison Engine)
                // ==========================================
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF121220))
                        .border(1.dp, Color(0xFF242438), RoundedCornerShape(14.dp))
                        .padding(12.dp)
                ) {
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = NeonGreen,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "DEEP TASTE ANALYTICS",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Black,
                                    color = NeonGreen,
                                    letterSpacing = 0.5.sp
                                )
                            }

                            if (isLiveMustBuy) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(NeonGreen.copy(alpha = 0.2f))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "🛍️ WIEDERKAUF-TIPP",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Black,
                                        color = NeonGreen
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Metric 1: Opinion Difference & Classification
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Meinungs-Differenz:",
                                fontSize = 11.sp,
                                color = Color(0xFF9E9EB6)
                            )
                            val diffClassification = when {
                                user1Rating == 0f || user2Rating == 0f -> "Noch offen"
                                liveDiff < 0.5f -> "Perfekte Einigkeit 🤝 (Δ ${String.format(Locale.US, "%.1f", liveDiff)})"
                                liveDiff < 1.5f -> "Ähnlicher Geschmack ✨ (Δ ${String.format(Locale.US, "%.1f", liveDiff)})"
                                liveDiff < 3.0f -> "Geteilte Meinung 🤔 (Δ ${String.format(Locale.US, "%.1f", liveDiff)})"
                                else -> "Geschmacks-Duell! 🌶️ (Δ ${String.format(Locale.US, "%.1f", liveDiff)})"
                            }
                            Text(
                                text = diffClassification,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (liveDiff < 1.5f) NeonGreen else NeonOrange
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        // Metric 2: Detailed Reviewer with real names
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Längere Notiz:",
                                fontSize = 11.sp,
                                color = Color(0xFF9E9EB6)
                            )
                            val u1Len = user1Note.trim().length
                            val u2Len = user2Note.trim().length
                            val detailText = when {
                                u1Len > u2Len && u2Len == 0 -> "${user1Profile.avatarEmoji} ${user1Profile.displayName} ($u1Len Z)"
                                u2Len > u1Len && u1Len == 0 -> "${user2Profile.avatarEmoji} ${user2Profile.displayName} ($u2Len Z)"
                                u1Len > u2Len -> "${user1Profile.avatarEmoji} ${user1Profile.displayName} (+${u1Len - u2Len} Z)"
                                u2Len > u1Len -> "${user2Profile.avatarEmoji} ${user2Profile.displayName} (+${u2Len - u1Len} Z)"
                                u1Len > 0 -> "Exakt gleich lang (${u1Len} Z)"
                                else -> "Keine Notizen vorhanden"
                            }
                            Text(
                                text = detailText,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color.White
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        // Metric 3: Vorrat & Getrunkene Tütchen
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Tasting-Verbrauch:",
                                fontSize = 11.sp,
                                color = Color(0xFF9E9EB6)
                            )
                            Text(
                                text = "${item.sachetsConsumed} von ${flavor.defaultSachets} Tütchen getrunken (${item.inventory.sachetCount} übrig)",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = NeonCyan
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // ==========================================
                // USER 1 RATING SECTION (Personalized Name & Avatar)
                // ==========================================
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(DarkSurfaceCard)
                        .border(1.dp, NeonCyan.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                        .padding(14.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(text = user1Profile.avatarEmoji, fontSize = 18.sp)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = user1Profile.displayName,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = NeonCyan
                                )
                            }
                            Text(
                                text = if (user1Rating > 0) "${String.format(Locale.US, "%.1f", user1Rating)} / 10 ⭐" else "Nicht bewertet",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Black,
                                color = if (user1Rating > 0) NeonYellow else Color(0xFF8888A0)
                            )
                        }

                        Slider(
                            value = user1Rating,
                            onValueChange = {
                                val newVal = (it * 10f).roundToInt() / 10f
                                if (newVal != user1Rating) {
                                    haptics.tick()
                                    user1Rating = newVal
                                }
                            },
                            valueRange = 0f..10f,
                            steps = 99,
                            colors = SliderDefaults.colors(
                                thumbColor = NeonCyan,
                                activeTrackColor = NeonCyan,
                                inactiveTrackColor = Color(0xFF26263A)
                            ),
                            modifier = Modifier.testTag("user1_rating_slider")
                        )

                        OutlinedTextField(
                            value = user1Note,
                            onValueChange = { user1Note = it },
                            placeholder = { Text("${user1Profile.displayName}s Tasting-Eindrücke...", fontSize = 11.sp, color = Color(0xFF666680)) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(68.dp)
                                .testTag("user1_note_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = NeonCyan,
                                unfocusedBorderColor = Color(0xFF2A2A40),
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedContainerColor = Color(0xFF141422),
                                unfocusedContainerColor = Color(0xFF141422)
                            ),
                            shape = RoundedCornerShape(10.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // ==========================================
                // USER 2 RATING SECTION (Personalized Name & Avatar)
                // ==========================================
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(DarkSurfaceCard)
                        .border(1.dp, NeonPink.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                        .padding(14.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(text = user2Profile.avatarEmoji, fontSize = 18.sp)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = user2Profile.displayName,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = NeonPink
                                )
                            }
                            Text(
                                text = if (user2Rating > 0) "${String.format(Locale.US, "%.1f", user2Rating)} / 10 ⭐" else "Nicht bewertet",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Black,
                                color = if (user2Rating > 0) NeonYellow else Color(0xFF8888A0)
                            )
                        }

                        Slider(
                            value = user2Rating,
                            onValueChange = {
                                val newVal = (it * 10f).roundToInt() / 10f
                                if (newVal != user2Rating) {
                                    haptics.tick()
                                    user2Rating = newVal
                                }
                            },
                            valueRange = 0f..10f,
                            steps = 99,
                            colors = SliderDefaults.colors(
                                thumbColor = NeonPink,
                                activeTrackColor = NeonPink,
                                inactiveTrackColor = Color(0xFF26263A)
                            ),
                            modifier = Modifier.testTag("user2_rating_slider")
                        )

                        OutlinedTextField(
                            value = user2Note,
                            onValueChange = { user2Note = it },
                            placeholder = { Text("${user2Profile.displayName}s Tasting-Eindrücke...", fontSize = 11.sp, color = Color(0xFF666680)) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(68.dp)
                                .testTag("user2_note_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = NeonPink,
                                unfocusedBorderColor = Color(0xFF2A2A40),
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedContainerColor = Color(0xFF141422),
                                unfocusedContainerColor = Color(0xFF141422)
                            ),
                            shape = RoundedCornerShape(10.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Sachet Inventory Management in Dialog with Haptics
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF141422))
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.LocalDrink,
                            contentDescription = null,
                            tint = NeonCyan,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Tütchen im Vorrat: ${item.inventory.sachetCount}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF28283C))
                                .clickable {
                                    haptics.click()
                                    onDecrementSachet()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(imageVector = Icons.Default.Remove, contentDescription = "Trinken (-1)", tint = Color.White, modifier = Modifier.size(14.dp))
                        }
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF28283C))
                                .clickable {
                                    haptics.click()
                                    onIncrementSachet()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(imageVector = Icons.Default.Add, contentDescription = "Auffüllen (+1)", tint = Color.White, modifier = Modifier.size(14.dp))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Save Rating Button with Haptics
                Button(
                    onClick = {
                        haptics.heavyClick()
                        onSaveRating(user1Rating.toDouble(), user2Rating.toDouble(), user1Note, user2Note)
                        onDismiss()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("save_tasting_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = NeonGreen)
                ) {
                    Text(
                        text = "💾 TASTING-LOG SPEICHERN",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.Black,
                        letterSpacing = 0.5.sp
                    )
                }
            }
        }
    }
}
