package com.example.data.remote

data class SheetsApiResponse(
    val status: String? = null,
    val message: String? = null,
    val timestamp: String? = null,
    val data: SheetsDataPayload? = null
)

data class SheetsDataPayload(
    val ratings: List<RatingDto>? = null,
    val inventory: List<InventoryDto>? = null,
    val mixes: List<MixDto>? = null,
    val achievements: List<AchievementDto>? = null,
    val profiles: List<UserProfileDto>? = null
)

data class UserProfileDto(
    val userId: String = "",
    val displayName: String = "",
    val avatarEmoji: String = "",
    val favoriteCategory: String = "All",
    val lastUpdated: String = ""
)


data class RatingDto(
    val flavorId: String = "",
    val user1Rating: Double = 0.0,
    val user2Rating: Double = 0.0,
    val user1Note: String = "",
    val user2Note: String = "",
    val timestamp: String = ""
)

data class InventoryDto(
    val flavorId: String = "",
    val sachetCount: Int = 0,
    val lastUpdated: String = ""
)

data class MixDto(
    val mixName: String = "",
    val flavorA: String = "",
    val flavorB: String = "",
    val ratio: String = "50/50",
    val rating: Double = 0.0,
    val timestamp: String = ""
)

data class AchievementDto(
    val userId: String = "",
    val badgeId: String = "",
    val date: String = ""
)

data class SyncPostPayload(
    val apiKey: String = "",
    val action: String = "sync_all",
    val data: SheetsDataPayload
)
