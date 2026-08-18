package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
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
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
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
import com.example.data.model.HolyFlavor
import com.example.data.model.HolyFlavorsCatalog
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkSurfaceCard
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonPink
import com.example.ui.theme.NeonYellow
import com.example.ui.util.rememberHaptics
import com.example.ui.viewmodel.HolyViewModel
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun MixologyScreen(
    viewModel: HolyViewModel,
    modifier: Modifier = Modifier
) {
    val mixes by viewModel.mixes.collectAsState()
    val allFlavors = HolyFlavorsCatalog.ALL_FLAVORS
    val haptics = rememberHaptics()

    var flavorA by remember { mutableStateOf(allFlavors[0]) } // Raspberry Raptor
    var flavorB by remember { mutableStateOf(allFlavors[1]) } // Citrus Cobra
    var ratioA by remember { mutableFloatStateOf(0.5f) }
    var mixName by remember { mutableStateOf("") }
    var mixRating by remember { mutableFloatStateOf(8.5f) }
    var validationError by remember { mutableStateOf<String?>(null) }

    var showFlavorAMenu by remember { mutableStateOf(false) }
    var showFlavorBMenu by remember { mutableStateOf(false) }

    // Color Blending Engine: interpolates RGB channels dynamically according to ratio
    val blendedColor = blendColors(flavorA.color, flavorB.color, ratioA)
    val animatedBlendedColor by animateColorAsState(targetValue = blendedColor, label = "color_blend")

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(DarkBackground)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .testTag("mixology_screen")
    ) {
        // Header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(NeonPink.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Science,
                    contentDescription = null,
                    tint = NeonPink,
                    modifier = Modifier.size(24.dp)
                )
            }
            Column {
                Text(
                    text = "MIXOLOGY LAB",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.sp,
                    color = Color.White
                )
                Text(
                    text = "Experimentiere & erschaffe Hybrid-Flavors",
                    fontSize = 12.sp,
                    color = Color(0xFFA0A0B8)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Virtual Liquid Shaker / Color Preview Cup with Glow
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            animatedBlendedColor.copy(alpha = 0.35f),
                            DarkSurfaceCard,
                            DarkSurfaceCard
                        )
                    )
                )
                .border(1.5.dp, animatedBlendedColor.copy(alpha = 0.8f), RoundedCornerShape(22.dp))
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Shaker Glass Visual
                Box(
                    modifier = Modifier
                        .size(90.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    animatedBlendedColor,
                                    animatedBlendedColor.copy(alpha = 0.5f),
                                    Color.Black
                                )
                            )
                        )
                        .border(3.dp, Color.White.copy(alpha = 0.8f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${flavorA.emoji} + ${flavorB.emoji}",
                        fontSize = 26.sp
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "VISUELLE MISCHFARBE",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.sp,
                    color = animatedBlendedColor
                )

                Text(
                    text = "${(ratioA * 100).roundToInt()}% ${flavorA.name} + ${(100 - ratioA * 100).roundToInt()}% ${flavorB.name}",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Ingredient Selectors
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Flavor A Picker
            Box(modifier = Modifier.weight(1f)) {
                FlavorPickerCard(
                    label = "Zutat A (${(ratioA * 100).roundToInt()}%)",
                    flavor = flavorA,
                    onClick = {
                        haptics.tick()
                        showFlavorAMenu = true
                    },
                    modifier = Modifier.testTag("picker_flavor_a")
                )
                DropdownMenu(
                    expanded = showFlavorAMenu,
                    onDismissRequest = { showFlavorAMenu = false },
                    modifier = Modifier.background(DarkSurfaceVariant)
                ) {
                    allFlavors.forEach { f ->
                        DropdownMenuItem(
                            text = { Text("${f.emoji} ${f.name}", color = Color.White, fontSize = 13.sp) },
                            onClick = {
                                haptics.click()
                                flavorA = f
                                showFlavorAMenu = false
                            }
                        )
                    }
                }
            }

            // Flavor B Picker
            Box(modifier = Modifier.weight(1f)) {
                FlavorPickerCard(
                    label = "Zutat B (${(100 - ratioA * 100).roundToInt()}%)",
                    flavor = flavorB,
                    onClick = {
                        haptics.tick()
                        showFlavorBMenu = true
                    },
                    modifier = Modifier.testTag("picker_flavor_b")
                )
                DropdownMenu(
                    expanded = showFlavorBMenu,
                    onDismissRequest = { showFlavorBMenu = false },
                    modifier = Modifier.background(DarkSurfaceVariant)
                ) {
                    allFlavors.forEach { f ->
                        DropdownMenuItem(
                            text = { Text("${f.emoji} ${f.name}", color = Color.White, fontSize = 13.sp) },
                            onClick = {
                                haptics.click()
                                flavorB = f
                                showFlavorBMenu = false
                            }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Ratio Slider
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "Mischverhältnis", fontSize = 12.sp, color = Color(0xFFA0A0B8))
                    Text(
                        text = "${(ratioA * 100).roundToInt()} / ${(100 - ratioA * 100).roundToInt()}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = NeonGreen
                    )
                }
                Slider(
                    value = ratioA,
                    onValueChange = {
                        val rounded = (it * 20).roundToInt() / 20f
                        if (rounded != ratioA) {
                            haptics.tick()
                            ratioA = rounded
                        }
                    },
                    valueRange = 0.1f..0.9f,
                    colors = SliderDefaults.colors(
                        thumbColor = animatedBlendedColor,
                        activeTrackColor = flavorA.color,
                        inactiveTrackColor = flavorB.color
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("mix_ratio_slider")
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Save Mix Form
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "Mix-Rezept speichern",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = mixName,
                    onValueChange = { mixName = it },
                    placeholder = { Text("z.B. Toxic Raptor Supreme", fontSize = 12.sp, color = Color(0xFF6E6E85)) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("mix_name_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonGreen,
                        unfocusedBorderColor = Color(0xFF2E2E44),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedContainerColor = DarkSurfaceVariant,
                        unfocusedContainerColor = DarkSurfaceVariant
                    ),
                    shape = RoundedCornerShape(10.dp),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "Bewertung: ${String.format(Locale.US, "%.1f", mixRating)} ⭐", fontSize = 12.sp, color = Color.White)
                    Slider(
                        value = mixRating,
                        onValueChange = {
                            val newVal = (it * 10).roundToInt() / 10f
                            if (newVal != mixRating) {
                                haptics.tick()
                                mixRating = newVal
                            }
                        },
                        valueRange = 0f..10f,
                        modifier = Modifier
                            .width(180.dp)
                            .testTag("mix_rating_slider"),
                        colors = SliderDefaults.colors(thumbColor = NeonYellow, activeTrackColor = NeonYellow)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                validationError?.let { error ->
                    Text(
                        text = "⚠️ $error",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = NeonPink,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                            .testTag("mix_validation_error")
                    )
                }

                Button(
                    onClick = {
                        haptics.heavyClick()
                        // FIX: validate before saving (same flavor twice / no rating)
                        when {
                            flavorA.id == flavorB.id -> {
                                validationError = "Wähle zwei VERSCHIEDENE Sorten für deinen Mix!"
                            }
                            mixRating <= 0f -> {
                                validationError = "Gib dem Mix eine Bewertung (0.5–10), bevor du speicherst!"
                            }
                            else -> {
                                validationError = null
                                val finalName = if (mixName.isNotBlank()) mixName.trim() else "${flavorA.name} x ${flavorB.name}"
                                val ratioStr = "${(ratioA * 100).roundToInt()}/${(100 - ratioA * 100).roundToInt()}"
                                viewModel.saveMix(finalName, flavorA.id, flavorB.id, ratioStr, mixRating.toDouble())
                                mixName = ""
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("save_mix_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = NeonGreen, contentColor = Color.Black),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("REZEPT SPEICHERN", fontSize = 12.sp, fontWeight = FontWeight.Black)
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Saved Mixes List
        Text(
            text = "GESPEICHERTE MIX-REZEPTE (${mixes.size})",
            fontSize = 13.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 1.sp,
            color = Color(0xFFA0A0B8)
        )

        Spacer(modifier = Modifier.height(8.dp))

        if (mixes.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(DarkSurfaceCard)
                    .padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Noch keine Mixe kreiert. Mixe oben zwei Sorten und speichere dein erstes Rezept!",
                    fontSize = 12.sp,
                    color = Color(0xFF7E7E95)
                )
            }
        } else {
            mixes.forEach { recipe ->
                val f1 = HolyFlavorsCatalog.getFlavorById(recipe.flavorA)
                val f2 = HolyFlavorsCatalog.getFlavorById(recipe.flavorB)

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = recipe.mixName,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "${f1?.emoji ?: "❓"} ${f1?.name ?: recipe.flavorA} (${recipe.ratio}) + ${f2?.emoji ?: "❓"} ${f2?.name ?: recipe.flavorB}",
                                fontSize = 11.sp,
                                color = Color(0xFFA0A0B8)
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(NeonYellow.copy(alpha = 0.2f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "⭐ ${String.format(Locale.US, "%.1f", recipe.rating)}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = NeonYellow
                                )
                            }

                            IconButton(onClick = {
                                haptics.click()
                                viewModel.deleteMix(recipe.id)
                            }) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Löschen",
                                    tint = Color(0xFF6E6E85),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FlavorPickerCard(
    label: String,
    flavor: HolyFlavor,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(DarkSurfaceCard)
            .border(1.dp, flavor.color.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .padding(12.dp)
    ) {
        Column {
            Text(text = label, fontSize = 11.sp, color = Color(0xFFA0A0B8))
            Spacer(modifier = Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = flavor.emoji, fontSize = 20.sp)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = flavor.name,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1
                )
            }
        }
    }
}

private fun blendColors(colorA: Color, colorB: Color, ratioA: Float): Color {
    val ratioB = 1f - ratioA
    val r = (colorA.red * ratioA + colorB.red * ratioB).coerceIn(0f, 1f)
    val g = (colorA.red * ratioA + colorB.red * ratioB).coerceIn(0f, 1f)
    val b = (colorA.blue * ratioA + colorB.blue * ratioB).coerceIn(0f, 1f)
    return Color(red = r, green = g, blue = b, alpha = 1f)
}
