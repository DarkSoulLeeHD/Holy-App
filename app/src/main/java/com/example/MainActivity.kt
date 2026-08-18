package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.ManageAccounts
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Science
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.UserProfileEntity
import com.example.ui.components.BadgeUnlockedBanner
import com.example.ui.components.ConfettiOverlay
import com.example.ui.components.ProfileSettingsDialog
import com.example.ui.components.SyncDialog
import com.example.ui.screens.AchievementsScreen
import com.example.ui.screens.AnalyticsScreen
import com.example.ui.screens.LeaderboardScreen
import com.example.ui.screens.MixologyScreen
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonPink
import com.example.ui.theme.NeonYellow
import com.example.ui.theme.RemixHolyTheme
import com.example.ui.util.rememberHaptics
import com.example.ui.viewmodel.ActiveUser
import com.example.ui.viewmodel.HolyViewModel

enum class MainTab(val title: String, val icon: ImageVector, val testTag: String) {
    LEADERBOARD("Leaderboard", Icons.Default.Leaderboard, "tab_leaderboard"),
    MIXOLOGY("Mixology", Icons.Default.Science, "tab_mixology"),
    WRAPPED("Wrapped", Icons.Default.AutoAwesome, "tab_wrapped"),
    ACHIEVEMENTS("Badges", Icons.Default.EmojiEvents, "tab_badges")
}

class MainActivity : ComponentActivity() {
    private val viewModel: HolyViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RemixHolyTheme {
                MainAppContent(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun MainAppContent(viewModel: HolyViewModel) {
    var currentTab by remember { mutableStateOf(MainTab.LEADERBOARD) }
    val activeUser by viewModel.activeUser.collectAsState()
    val isSyncing by viewModel.isSyncing.collectAsState()
    val syncMessage by viewModel.syncMessage.collectAsState()
    val webAppUrl by viewModel.webAppUrl.collectAsState()
    val apiKey by viewModel.apiKey.collectAsState()
    val latestUnlockedBadge by viewModel.latestUnlockedBadge.collectAsState()
    val showConfetti by viewModel.showConfetti.collectAsState()
    val user1Profile by viewModel.user1Profile.collectAsState()
    val user2Profile by viewModel.user2Profile.collectAsState()
    val haptics = rememberHaptics()

    var showSyncDialog by remember { mutableStateOf(false) }
    var showProfileDialog by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = DarkBackground,
            topBar = {
                TopBarSection(
                    activeUser = activeUser,
                    user1Profile = user1Profile,
                    user2Profile = user2Profile,
                    isSyncing = isSyncing,
                    onUserSwitch = { viewModel.setActiveUser(it) },
                    onSyncClick = {
                        haptics.click()
                        showSyncDialog = true
                    },
                    onProfileClick = {
                        haptics.click()
                        showProfileDialog = true
                    }
                )
            },
            bottomBar = {
                BottomNavBar(
                    currentTab = currentTab,
                    onTabSelected = {
                        haptics.tick()
                        currentTab = it
                    }
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when (currentTab) {
                    MainTab.LEADERBOARD -> LeaderboardScreen(viewModel = viewModel)
                    MainTab.MIXOLOGY -> MixologyScreen(viewModel = viewModel)
                    MainTab.WRAPPED -> AnalyticsScreen(viewModel = viewModel)
                    MainTab.ACHIEVEMENTS -> AchievementsScreen(viewModel = viewModel)
                }
            }
        }

        // Global Confetti Layer
        ConfettiOverlay(
            isVisible = showConfetti,
            modifier = Modifier.fillMaxSize()
        )

        // Global In-App Badge Unlocked Notification Banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(top = 54.dp)
                .align(Alignment.TopCenter)
        ) {
            BadgeUnlockedBanner(
                badge = latestUnlockedBadge,
                onDismiss = { viewModel.dismissUnlockedBadge() }
            )
        }
    }

    if (showProfileDialog) {
        ProfileSettingsDialog(
            user1 = user1Profile,
            user2 = user2Profile,
            onDismiss = { showProfileDialog = false },
            onSaveProfile = { userId, name, emoji ->
                val favCategory = if (userId == "user1") user1Profile.favoriteCategory else user2Profile.favoriteCategory
                viewModel.updateUserProfile(userId, name, emoji, favCategory)
                viewModel.syncWithGoogleSheets()
            },
            onTriggerSync = { viewModel.syncWithGoogleSheets() }
        )
    }

    if (showSyncDialog) {
        SyncDialog(
            initialUrl = webAppUrl,
            initialKey = apiKey,
            isSyncing = isSyncing,
            syncMessage = syncMessage,
            onDismiss = {
                showSyncDialog = false
                viewModel.clearSyncMessage()
            },
            onSaveConfigAndSync = { url, key ->
                viewModel.setSyncConfig(url, key)
                viewModel.syncWithGoogleSheets()
            }
        )
    }
}

@Composable
fun TopBarSection(
    activeUser: ActiveUser,
    user1Profile: UserProfileEntity,
    user2Profile: UserProfileEntity,
    isSyncing: Boolean,
    onUserSwitch: (ActiveUser) -> Unit,
    onSyncClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    var showUserMenu by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(DarkBackground)
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // App Logo & Name
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(NeonGreen, Color(0xFF00B0FF))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "⚡",
                        fontSize = 18.sp
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column {
                    Text(
                        text = "REMIX HOLY",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp,
                        color = Color.White
                    )
                    Text(
                        text = "DELUXE TASTING-LOG",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = NeonGreen,
                        letterSpacing = 0.5.sp
                    )
                }
            }

            // Right Actions: User Switcher, Profile Management & Cloud Sync
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // User Profile Switcher Pill
                Box {
                    val activeUserEmoji = when (activeUser) {
                        ActiveUser.USER_1 -> user1Profile.avatarEmoji
                        ActiveUser.USER_2 -> user2Profile.avatarEmoji
                        ActiveUser.DUAL -> "👥"
                    }
                    val activeUserName = when (activeUser) {
                        ActiveUser.USER_1 -> user1Profile.displayName
                        ActiveUser.USER_2 -> user2Profile.displayName
                        ActiveUser.DUAL -> "Dual"
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(DarkSurfaceVariant)
                            .border(1.dp, Color(0xFF333348), RoundedCornerShape(20.dp))
                            .clickable { showUserMenu = true }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                            .testTag("user_switcher_pill"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = activeUserEmoji, fontSize = 14.sp)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = activeUserName,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = showUserMenu,
                        onDismissRequest = { showUserMenu = false },
                        modifier = Modifier.background(DarkSurfaceVariant)
                    ) {
                        DropdownMenuItem(
                            text = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(user1Profile.avatarEmoji, fontSize = 14.sp)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        user1Profile.displayName,
                                        color = if (activeUser == ActiveUser.USER_1) NeonCyan else Color.White,
                                        fontWeight = if (activeUser == ActiveUser.USER_1) FontWeight.Bold else FontWeight.Normal
                                    )
                                }
                            },
                            onClick = {
                                onUserSwitch(ActiveUser.USER_1)
                                showUserMenu = false
                            }
                        )

                        DropdownMenuItem(
                            text = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(user2Profile.avatarEmoji, fontSize = 14.sp)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        user2Profile.displayName,
                                        color = if (activeUser == ActiveUser.USER_2) NeonPink else Color.White,
                                        fontWeight = if (activeUser == ActiveUser.USER_2) FontWeight.Bold else FontWeight.Normal
                                    )
                                }
                            },
                            onClick = {
                                onUserSwitch(ActiveUser.USER_2)
                                showUserMenu = false
                            }
                        )

                        DropdownMenuItem(
                            text = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("👥", fontSize = 14.sp)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        "Dual (Vergleich)",
                                        color = if (activeUser == ActiveUser.DUAL) NeonGreen else Color.White,
                                        fontWeight = if (activeUser == ActiveUser.DUAL) FontWeight.Bold else FontWeight.Normal
                                    )
                                }
                            },
                            onClick = {
                                onUserSwitch(ActiveUser.DUAL)
                                showUserMenu = false
                            }
                        )
                    }
                }

                // Profile Settings Button
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(DarkSurfaceVariant)
                        .border(1.dp, Color(0xFF333348), CircleShape)
                        .clickable { onProfileClick() }
                        .testTag("open_profile_dialog_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.ManageAccounts,
                        contentDescription = "Profile bearbeiten",
                        tint = NeonCyan,
                        modifier = Modifier.size(18.dp)
                    )
                }

                // Cloud Sync Button
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(if (isSyncing) NeonGreen.copy(alpha = 0.2f) else DarkSurfaceVariant)
                        .border(1.dp, Color(0xFF333348), CircleShape)
                        .clickable { onSyncClick() }
                        .testTag("open_sync_dialog_button"),
                    contentAlignment = Alignment.Center
                ) {
                    if (isSyncing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = NeonGreen,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.CloudSync,
                            contentDescription = "Cloud Sync",
                            tint = NeonGreen,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BottomNavBar(
    currentTab: MainTab,
    onTabSelected: (MainTab) -> Unit
) {
    NavigationBar(
        containerColor = DarkSurface,
        contentColor = Color.White,
        tonalElevation = 8.dp,
        modifier = Modifier
            .border(width = 0.5.dp, color = Color(0xFF20202F))
            .testTag("bottom_nav_bar")
    ) {
        MainTab.entries.forEach { tab ->
            val isSelected = currentTab == tab
            NavigationBarItem(
                selected = isSelected,
                onClick = { onTabSelected(tab) },
                icon = {
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = tab.title,
                        modifier = Modifier.size(22.dp)
                    )
                },
                label = {
                    Text(
                        text = tab.title,
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = NeonGreen,
                    selectedTextColor = NeonGreen,
                    indicatorColor = Color(0xFF1E2F26),
                    unselectedIconColor = Color(0xFF7E7E94),
                    unselectedTextColor = Color(0xFF7E7E94)
                ),
                modifier = Modifier.testTag(tab.testTag)
            )
        }
    }
}
