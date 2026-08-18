package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "ratings")
data class FlavorRatingEntity(
    @PrimaryKey
    val flavorId: String,
    val user1Rating: Double = 0.0,
    val user2Rating: Double = 0.0,
    val user1Note: String = "",
    val user2Note: String = "",
    val timestamp: String = ""
) {
    val averageRating: Double
        get() {
            val has1 = user1Rating > 0.0
            val has2 = user2Rating > 0.0
            return when {
                has1 && has2 -> (user1Rating + user2Rating) / 2.0
                has1 -> user1Rating
                has2 -> user2Rating
                else -> 0.0
            }
        }
    
    val isTestedByBoth: Boolean
        get() = user1Rating > 0.0 && user2Rating > 0.0

    val isTestedByAnyone: Boolean
        get() = user1Rating > 0.0 || user2Rating > 0.0
}

@Entity(tableName = "inventory")
data class FlavorInventoryEntity(
    @PrimaryKey
    val flavorId: String,
    val sachetCount: Int = 2,
    val lastUpdated: String = ""
)

@Entity(tableName = "mixes")
data class MixRecipeEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val mixName: String,
    val flavorA: String,
    val flavorB: String,
    val ratio: String = "50/50",
    val rating: Double = 0.0,
    val timestamp: String = ""
)

@Entity(tableName = "achievements")
data class AchievementEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val userId: String,
    val badgeId: String,
    val date: String
)

@Entity(tableName = "user_profiles")
data class UserProfileEntity(
    @PrimaryKey
    val userId: String, // "user1" or "user2"
    val displayName: String,
    val avatarEmoji: String,
    val favoriteCategory: String = "All",
    val lastUpdated: String = ""
)

