package com.example.ui.components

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
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.example.data.model.FlavorCategory
import com.example.data.model.HolyFlavorsCatalog
import com.example.data.repository.CategoryProgress
import com.example.ui.theme.DarkSurfaceCard
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.NeonGreen
import com.example.ui.util.rememberHaptics

@Composable
fun LargeCategoryFilter(
    selectedCategory: FlavorCategory?,
    onCategorySelected: (FlavorCategory?) -> Unit,
    categoryProgressList: List<CategoryProgress>? = null,
    totalTestedCount: Int = 0,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    val progressMap = categoryProgressList?.associateBy { it.category }
    val haptics = rememberHaptics()

    val totalFlavors = HolyFlavorsCatalog.ALL_FLAVORS.size
    val energyTotal = HolyFlavorsCatalog.ALL_FLAVORS.count { it.category == FlavorCategory.ENERGY }
    val hydrationTotal = HolyFlavorsCatalog.ALL_FLAVORS.count { it.category == FlavorCategory.HYDRATION }
    val teaTotal = HolyFlavorsCatalog.ALL_FLAVORS.count { it.category == FlavorCategory.ICED_TEA }
    val shakeTotal = HolyFlavorsCatalog.ALL_FLAVORS.count { it.category == FlavorCategory.MILKSHAKE }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(scrollState)
            .padding(horizontal = 16.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // "GLOBAL" Option (Alle 29 Sorten)
        CategoryCard(
            title = "GLOBAL",
            emoji = "🌐",
            count = totalFlavors,
            testedCount = totalTestedCount,
            accentColor = NeonGreen,
            isSelected = selectedCategory == null,
            onClick = {
                haptics.tick()
                onCategorySelected(null)
            },
            subtitle = "Alle Sorten",
            modifier = Modifier.testTag("category_chip_all")
        )

        // Energy (11)
        val energyProgress = progressMap?.get(FlavorCategory.ENERGY)
        CategoryCard(
            title = "ENERGY",
            emoji = FlavorCategory.ENERGY.emoji,
            count = energyTotal,
            testedCount = energyProgress?.testedCount ?: 0,
            accentColor = FlavorCategory.ENERGY.accentColor,
            isSelected = selectedCategory == FlavorCategory.ENERGY,
            onClick = {
                haptics.tick()
                onCategorySelected(FlavorCategory.ENERGY)
            },
            subtitle = if (energyProgress?.isComplete == true) "Komplett! 🎉" else "160mg Koffein",
            modifier = Modifier.testTag("category_chip_energy")
        )

        // Hydration (7)
        val hydrationProgress = progressMap?.get(FlavorCategory.HYDRATION)
        CategoryCard(
            title = "HYDRATION",
            emoji = FlavorCategory.HYDRATION.emoji,
            count = hydrationTotal,
            testedCount = hydrationProgress?.testedCount ?: 0,
            accentColor = FlavorCategory.HYDRATION.accentColor,
            isSelected = selectedCategory == FlavorCategory.HYDRATION,
            onClick = {
                haptics.tick()
                onCategorySelected(FlavorCategory.HYDRATION)
            },
            subtitle = if (hydrationProgress?.isComplete == true) "Komplett! 🎉" else "0mg Koffein",
            modifier = Modifier.testTag("category_chip_hydration")
        )

        // Iced Tea (6)
        val teaProgress = progressMap?.get(FlavorCategory.ICED_TEA)
        CategoryCard(
            title = "ICED TEA",
            emoji = FlavorCategory.ICED_TEA.emoji,
            count = teaTotal,
            testedCount = teaProgress?.testedCount ?: 0,
            accentColor = FlavorCategory.ICED_TEA.accentColor,
            isSelected = selectedCategory == FlavorCategory.ICED_TEA,
            onClick = {
                haptics.tick()
                onCategorySelected(FlavorCategory.ICED_TEA)
            },
            subtitle = if (teaProgress?.isComplete == true) "Komplett! 🎉" else "Tee-Extrakte",
            modifier = Modifier.testTag("category_chip_tea")
        )

        // Milkshake (5)
        val shakeProgress = progressMap?.get(FlavorCategory.MILKSHAKE)
        CategoryCard(
            title = "MILKSHAKE",
            emoji = FlavorCategory.MILKSHAKE.emoji,
            count = shakeTotal,
            testedCount = shakeProgress?.testedCount ?: 0,
            accentColor = FlavorCategory.MILKSHAKE.accentColor,
            isSelected = selectedCategory == FlavorCategory.MILKSHAKE,
            onClick = {
                haptics.tick()
                onCategorySelected(FlavorCategory.MILKSHAKE)
            },
            subtitle = if (shakeProgress?.isComplete == true) "Komplett! 🎉" else "Creamy Shake",
            modifier = Modifier.testTag("category_chip_shake")
        )
    }
}

@Composable
private fun CategoryCard(
    title: String,
    emoji: String,
    count: Int,
    testedCount: Int,
    accentColor: Color,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null
) {
    val shape = RoundedCornerShape(16.dp)
    val backgroundBrush = if (isSelected) {
        Brush.verticalGradient(
            colors = listOf(
                accentColor.copy(alpha = 0.28f),
                DarkSurfaceCard
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                DarkSurfaceCard,
                DarkSurfaceVariant.copy(alpha = 0.5f)
            )
        )
    }

    val borderModifier = if (isSelected) {
        Modifier.border(1.5.dp, accentColor, shape)
    } else {
        Modifier.border(1.dp, Color(0xFF26263A), shape)
    }

    Box(
        modifier = modifier
            .clip(shape)
            .then(borderModifier)
            .background(backgroundBrush)
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 8.dp)
            .height(56.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            // Spotify Glow Effect behind Category Icon
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        Brush.radialGradient(
                            listOf(
                                accentColor.copy(alpha = if (isSelected) 0.55f else 0.25f),
                                if (isSelected) accentColor.copy(alpha = 0.2f) else Color(0xFF1E1E2C)
                            )
                        )
                    )
                    .border(1.dp, accentColor.copy(alpha = if (isSelected) 0.8f else 0.3f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = emoji,
                    fontSize = 20.sp
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column(verticalArrangement = Arrangement.Center) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = title,
                        fontSize = 13.sp,
                        fontWeight = if (isSelected) FontWeight.Black else FontWeight.Bold,
                        color = if (isSelected) accentColor else Color.White
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (isSelected) accentColor.copy(alpha = 0.25f) else Color(0xFF252538))
                            .padding(horizontal = 5.dp, vertical = 1.dp)
                    ) {
                        Text(
                            text = "$testedCount/$count",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            color = if (isSelected) accentColor else Color(0xFFB0B0C4)
                        )
                    }
                }
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        fontSize = 10.sp,
                        color = if (isSelected) accentColor.copy(alpha = 0.9f) else Color(0xFF8E8EA6)
                    )
                }
            }
        }
    }
}
