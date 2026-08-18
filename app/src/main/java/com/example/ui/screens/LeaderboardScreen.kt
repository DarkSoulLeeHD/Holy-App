package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.repository.FlavorUiModel
import com.example.ui.components.AnalyticsHeaderBanner
import com.example.ui.components.FlavorCard
import com.example.ui.components.LargeCategoryFilter
import com.example.ui.components.TastingDetailDialog
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.NeonGreen
import com.example.ui.util.rememberHaptics
import com.example.ui.viewmodel.ActiveUser
import com.example.ui.viewmodel.HolyViewModel
import com.example.ui.viewmodel.SortOption

@Composable
fun LeaderboardScreen(
    viewModel: HolyViewModel,
    modifier: Modifier = Modifier
) {
    val flavors by viewModel.filteredAndSortedFlavors.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val activeUser by viewModel.activeUser.collectAsState()
    val sortOption by viewModel.sortOption.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val onlyMustBuyFilter by viewModel.onlyMustBuyFilter.collectAsState()
    val analytics by viewModel.analytics.collectAsState()
    val user1Profile by viewModel.user1Profile.collectAsState()
    val user2Profile by viewModel.user2Profile.collectAsState()
    val haptics = rememberHaptics()

    var activeTastingFlavor by remember { mutableStateOf<FlavorUiModel?>(null) }
    var showSortMenu by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        // Entire screen is now smoothly scrollable inside LazyColumn
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .testTag("leaderboard_list"),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // 1. Analytical Overview Banner (Scrolls away smoothly)
            item(key = "header_analytics_banner") {
                AnalyticsHeaderBanner(
                    analytics = analytics,
                    isMustBuyFilterActive = onlyMustBuyFilter,
                    onToggleMustBuyFilter = {
                        haptics.click()
                        viewModel.toggleMustBuyFilter()
                    }
                )
            }

            // 2. Category Filter Chips (Scrolls away smoothly)
            item(key = "header_category_filter") {
                LargeCategoryFilter(
                    selectedCategory = selectedCategory,
                    onCategorySelected = { viewModel.setSelectedCategory(it) },
                    categoryProgressList = analytics?.categoryProgressList,
                    totalTestedCount = analytics?.totalTestedCount ?: 0
                )
            }

            // 3. Search & Sort Bar (Scrolls away smoothly)
            item(key = "header_search_and_sort") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Search Input Field
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { viewModel.setSearchQuery(it) },
                        placeholder = { Text("Sorte suchen...", fontSize = 12.sp, color = Color(0xFF6E6E85)) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Search",
                                tint = Color(0xFF8888A0),
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { viewModel.setSearchQuery("") }) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Clear",
                                        tint = Color(0xFF8888A0),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("search_flavors_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NeonGreen,
                            unfocusedBorderColor = Color(0xFF26263A),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedContainerColor = DarkSurfaceVariant,
                            unfocusedContainerColor = DarkSurfaceVariant
                        ),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )

                    // Sort Dropdown Button
                    Box {
                        Box(
                            modifier = Modifier
                                .height(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(DarkSurfaceVariant)
                                .border(1.dp, Color(0xFF2E2E44), RoundedCornerShape(12.dp))
                                .clickable {
                                    haptics.tick()
                                    showSortMenu = true
                                }
                                .padding(horizontal = 12.dp)
                                .testTag("sort_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Sort,
                                    contentDescription = "Sortieren",
                                    tint = NeonGreen,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = when (sortOption) {
                                        SortOption.RATING_DESC -> "Wertung"
                                        SortOption.MOST_DRANK -> "Getrunken"
                                        SortOption.REORDER_PRIORITY -> "Nachkauf"
                                        SortOption.DISAGREEMENT -> "Differenz"
                                        SortOption.ALPHABETICAL -> "A-Z"
                                    },
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }

                        DropdownMenu(
                            expanded = showSortMenu,
                            onDismissRequest = { showSortMenu = false },
                            modifier = Modifier.background(DarkSurfaceVariant)
                        ) {
                            SortOption.entries.forEach { option ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = option.label,
                                            color = if (sortOption == option) NeonGreen else Color.White,
                                            fontWeight = if (sortOption == option) FontWeight.Bold else FontWeight.Normal
                                        )
                                    },
                                    onClick = {
                                        haptics.click()
                                        viewModel.setSortOption(option)
                                        showSortMenu = false
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // 4. Leaderboard Flavor Cards
            itemsIndexed(flavors, key = { _, item -> item.flavor.id }) { index, item ->
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    FlavorCard(
                        item = item,
                        rank = index + 1,
                        activeUser = activeUser,
                        user1Profile = user1Profile,
                        user2Profile = user2Profile,
                        onCardClick = { activeTastingFlavor = item },
                        onDecrementSachet = { viewModel.decrementSachet(item.flavor.id) },
                        onIncrementSachet = { viewModel.incrementSachet(item.flavor.id) }
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    // Tasting / Rating Dialog Popup
    activeTastingFlavor?.let { currentItem ->
        TastingDetailDialog(
            item = currentItem,
            user1Profile = user1Profile,
            user2Profile = user2Profile,
            onDismiss = { activeTastingFlavor = null },
            onSaveRating = { u1Rating, u2Rating, u1Note, u2Note ->
                viewModel.updateRating(currentItem.flavor.id, u1Rating, u2Rating, u1Note, u2Note)
            },
            onDecrementSachet = { viewModel.decrementSachet(currentItem.flavor.id) },
            onIncrementSachet = { viewModel.incrementSachet(currentItem.flavor.id) }
        )
    }
}
