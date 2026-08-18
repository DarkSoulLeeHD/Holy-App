package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface FlavorRatingDao {
    @Query("SELECT * FROM ratings")
    fun getAllRatings(): Flow<List<FlavorRatingEntity>>

    @Query("SELECT * FROM ratings")
    suspend fun getAllRatingsList(): List<FlavorRatingEntity>

    @Query("SELECT * FROM ratings WHERE flavorId = :flavorId LIMIT 1")
    fun getRating(flavorId: String): Flow<FlavorRatingEntity?>

    @Query("SELECT * FROM ratings WHERE flavorId = :flavorId LIMIT 1")
    suspend fun getRatingSync(flavorId: String): FlavorRatingEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(rating: FlavorRatingEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateAll(ratings: List<FlavorRatingEntity>)
}

@Dao
interface FlavorInventoryDao {
    @Query("SELECT * FROM inventory")
    fun getAllInventory(): Flow<List<FlavorInventoryEntity>>

    @Query("SELECT * FROM inventory")
    suspend fun getAllInventoryList(): List<FlavorInventoryEntity>

    @Query("SELECT * FROM inventory WHERE flavorId = :flavorId LIMIT 1")
    fun getInventory(flavorId: String): Flow<FlavorInventoryEntity?>

    @Query("SELECT * FROM inventory WHERE flavorId = :flavorId LIMIT 1")
    suspend fun getInventorySync(flavorId: String): FlavorInventoryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(inventory: FlavorInventoryEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateAll(inventories: List<FlavorInventoryEntity>)
}

@Dao
interface MixRecipeDao {
    @Query("SELECT * FROM mixes ORDER BY id DESC")
    fun getAllMixes(): Flow<List<MixRecipeEntity>>

    @Query("SELECT * FROM mixes")
    suspend fun getAllMixesList(): List<MixRecipeEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMix(mix: MixRecipeEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMixes(mixes: List<MixRecipeEntity>)

    @Query("DELETE FROM mixes WHERE id = :id")
    suspend fun deleteMix(id: Long)
}

@Dao
interface AchievementDao {
    @Query("SELECT * FROM achievements")
    fun getAllAchievements(): Flow<List<AchievementEntity>>

    @Query("SELECT * FROM achievements")
    suspend fun getAllAchievementsList(): List<AchievementEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAchievement(achievement: AchievementEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAchievements(achievements: List<AchievementEntity>)
}

@Dao
interface UserProfileDao {
    @Query("SELECT * FROM user_profiles")
    fun getAllProfiles(): Flow<List<UserProfileEntity>>

    @Query("SELECT * FROM user_profiles")
    suspend fun getAllProfilesList(): List<UserProfileEntity>

    @Query("SELECT * FROM user_profiles WHERE userId = :userId LIMIT 1")
    fun getProfile(userId: String): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profiles WHERE userId = :userId LIMIT 1")
    suspend fun getProfileSync(userId: String): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(profile: UserProfileEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateAll(profiles: List<UserProfileEntity>)
}

