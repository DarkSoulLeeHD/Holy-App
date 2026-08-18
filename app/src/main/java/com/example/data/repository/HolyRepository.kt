package com.example.data.repository

import com.example.data.local.AchievementDao
import com.example.data.local.AchievementEntity
import com.example.data.local.AppDatabase
import com.example.data.local.FlavorInventoryDao
import com.example.data.local.FlavorInventoryEntity
import com.example.data.local.FlavorRatingDao
import com.example.data.local.FlavorRatingEntity
import com.example.data.local.MixRecipeDao
import com.example.data.local.MixRecipeEntity
import com.example.data.model.FlavorCategory
import com.example.data.model.HolyFlavor
import com.example.data.model.HolyFlavorsCatalog
import com.example.data.local.UserProfileDao
import com.example.data.local.UserProfileEntity
import com.example.data.remote.UserProfileDto
import com.example.data.remote.AchievementDto
import com.example.data.remote.InventoryDto
import com.example.data.remote.MixDto
import com.example.data.remote.RatingDto
import com.example.data.remote.SheetsDataPayload
import com.example.data.remote.SheetsSyncService
import com.example.data.remote.SyncResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.temporal.ChronoUnit
import kotlin.math.abs

data class FlavorUiModel(
    val flavor: HolyFlavor,
    val rating: FlavorRatingEntity,
    val inventory: FlavorInventoryEntity
) {
    val averageScore: Double
        get() = rating.averageRating

    val isTested: Boolean
        get() = rating.isTestedByAnyone

    val isTestedByBoth: Boolean
        get() = rating.isTestedByBoth

    val isOutOfStock: Boolean
        get() = inventory.sachetCount <= 0

    val ratingDifference: Double
        get() = abs(rating.user1Rating - rating.user2Rating)

    val isMustBuy: Boolean
        get() = rating.user1Rating >= 8.0 && rating.user2Rating >= 8.0

    val sachetsConsumed: Int
        get() = (flavor.defaultSachets - inventory.sachetCount).coerceAtLeast(0)

    val user1NoteLength: Int
        get() = rating.user1Note.trim().length

    val user2NoteLength: Int
        get() = rating.user2Note.trim().length

    val opinionAgreementTitle: String
        get() = when {
            !isTestedByBoth -> "Noch nicht von beiden bewertet"
            ratingDifference < 0.5 -> "Perfekte Einigkeit 🤝"
            ratingDifference < 1.5 -> "Ähnlicher Geschmack ✨"
            ratingDifference < 3.0 -> "Geteilte Meinung 🤔"
            else -> "Geschmacks-Duell! 🌶️"
        }

    fun getMoreDetailedReviewer(user1Name: String, user2Name: String): String {
        return when {
            user1NoteLength > user2NoteLength && user2NoteLength == 0 -> "Nur $user1Name hat eine Notiz hinterlassen"
            user2NoteLength > user1NoteLength && user1NoteLength == 0 -> "Nur $user2Name hat eine Notiz hinterlassen"
            user1NoteLength > user2NoteLength -> "$user1Name war ausführlicher (+${user1NoteLength - user2NoteLength} Zeichen)"
            user2NoteLength > user1NoteLength -> "$user2Name war ausführlicher (+${user2NoteLength - user1NoteLength} Zeichen)"
            user1NoteLength > 0 -> "Beide Notizen sind exakt gleich lang!"
            else -> "Noch keine Tasting-Notizen eingetragen"
        }
    }

    val moreDetailedReviewer: String
        get() = getMoreDetailedReviewer("User 1", "User 2")
}

data class CategoryProgress(
    val category: FlavorCategory,
    val testedCount: Int,
    val totalCount: Int,
    val isComplete: Boolean,
    val averageRating: Double
)

data class MustBuyItem(
    val flavor: HolyFlavor,
    val averageRating: Double,
    val sachetsRemaining: Int,
    val isOutOfStock: Boolean,
    val isTopRatedBoth: Boolean
)

data class AnalyticsUiModel(
    val matchScorePercent: Int,
    val biggestDisagreement: Pair<HolyFlavor, Double>?,
    val categoryAverages: Map<FlavorCategory, Double>,
    val categoryProgressList: List<CategoryProgress>,
    val bestOverallFlavor: Pair<HolyFlavor, Double>?,
    val top3Flavors: List<Pair<HolyFlavor, Double>>,
    val mustBuyList: List<HolyFlavor>,
    val mustBuyFullItems: List<MustBuyItem>,
    val totalTestedCount: Int,
    val totalFlavorsCount: Int = 29,
    val totalSachetsRemaining: Int,
    val totalSachetsConsumed: Int
)

class HolyRepository(
    private val database: AppDatabase,
    private val syncService: SheetsSyncService = SheetsSyncService()
) {
    private val ratingDao: FlavorRatingDao = database.flavorRatingDao()
    private val inventoryDao: FlavorInventoryDao = database.flavorInventoryDao()
    private val mixDao: MixRecipeDao = database.mixRecipeDao()
    private val achievementDao: AchievementDao = database.achievementDao()
    private val userProfileDao: UserProfileDao = database.userProfileDao()

    val userProfiles: Flow<List<UserProfileEntity>> = userProfileDao.getAllProfiles()

    val flavorsUiList: Flow<List<FlavorUiModel>> = combine(
        ratingDao.getAllRatings(),
        inventoryDao.getAllInventory()
    ) { ratings, inventories ->
        val ratingsMap = ratings.associateBy { it.flavorId }
        val inventoryMap = inventories.associateBy { it.flavorId }
        val now = getIsoTimestamp()

        HolyFlavorsCatalog.ALL_FLAVORS.map { flavor ->
            val rating = ratingsMap[flavor.id] 
                ?: ratingsMap[getOldFlavorId(flavor.id)]
                ?: FlavorRatingEntity(flavorId = flavor.id, timestamp = now)
            val inventory = inventoryMap[flavor.id] 
                ?: inventoryMap[getOldFlavorId(flavor.id)]
                ?: FlavorInventoryEntity(flavorId = flavor.id, sachetCount = flavor.defaultSachets, lastUpdated = now)
            FlavorUiModel(
                flavor = flavor,
                rating = rating,
                inventory = inventory
            )
        }
    }

    private fun getOldFlavorId(currentId: String): String {
        return when (currentId) {
            "sour_cherry" -> "cherry"
            "acai_hibiscus_tea" -> "acai"
            "raspberry_vanilla_hibiscus_tea" -> "raspberry_vanilla"
            "lime_mint_matcha_green_tea" -> "lime_mint_matcha"
            "apple_green_tea" -> "classic_green_tea"
            "mango_passionfruit_black_tea" -> "mango_passionfruit"
            "lemon_honey_black_tea" -> "peach_black_tea"
            else -> currentId
        }
    }

    val mixesList: Flow<List<MixRecipeEntity>> = mixDao.getAllMixes()
    val achievementsList: Flow<List<AchievementEntity>> = achievementDao.getAllAchievements()

    val analytics: Flow<AnalyticsUiModel> = flavorsUiList.combine(inventoryDao.getAllInventory()) { uiList, inventories ->
        calculateAnalytics(uiList, inventories)
    }

    suspend fun ensureDatabaseSeeded() = withContext(Dispatchers.IO) {
        AppDatabase.ensureDefaultProfiles(database)
        AppDatabase.ensureCatalogSynchronized(database)
    }

    suspend fun updateRating(
        flavorId: String,
        user1Rating: Double,
        user2Rating: Double,
        user1Note: String,
        user2Note: String
    ): List<String> {
        val entity = FlavorRatingEntity(
            flavorId = flavorId,
            user1Rating = user1Rating,
            user2Rating = user2Rating,
            user1Note = user1Note,
            user2Note = user2Note,
            timestamp = getIsoTimestamp()
        )
        ratingDao.insertOrUpdate(entity)
        return checkAndTriggerAchievements()
    }

    suspend fun decrementSachet(flavorId: String) {
        val current = inventoryDao.getInventorySync(flavorId)
        val count = current?.sachetCount ?: 2
        val newCount = (count - 1).coerceAtLeast(0)
        inventoryDao.insertOrUpdate(
            FlavorInventoryEntity(
                flavorId = flavorId,
                sachetCount = newCount,
                lastUpdated = getIsoTimestamp()
            )
        )
    }

    suspend fun incrementSachet(flavorId: String) {
        val current = inventoryDao.getInventorySync(flavorId)
        val count = current?.sachetCount ?: 2
        inventoryDao.insertOrUpdate(
            FlavorInventoryEntity(
                flavorId = flavorId,
                sachetCount = count + 1,
                lastUpdated = getIsoTimestamp()
            )
        )
    }

    suspend fun saveMix(
        name: String,
        flavorA: String,
        flavorB: String,
        ratio: String,
        rating: Double
    ): List<String> {
        val mix = MixRecipeEntity(
            mixName = name,
            flavorA = flavorA,
            flavorB = flavorB,
            ratio = ratio,
            rating = rating,
            timestamp = getIsoTimestamp()
        )
        mixDao.insertMix(mix)
        return checkAndTriggerAchievements()
    }

    suspend fun deleteMix(id: Long) {
        mixDao.deleteMix(id)
    }

    suspend fun updateUserProfile(
        userId: String,
        displayName: String,
        avatarEmoji: String,
        favoriteCategory: String = "All"
    ) {
        val entity = UserProfileEntity(
            userId = userId,
            displayName = displayName.trim(),
            avatarEmoji = avatarEmoji.trim(),
            favoriteCategory = favoriteCategory,
            lastUpdated = getIsoTimestamp()
        )
        userProfileDao.insertOrUpdate(entity)
    }

    suspend fun getUserProfilesList(): List<UserProfileEntity> {
        return userProfileDao.getAllProfilesList()
    }

    suspend fun syncWithGoogleSheets(
        webAppUrl: String,
        apiKey: String
    ): SyncResult {
        val localRatings = ratingDao.getAllRatingsList().map {
            RatingDto(
                flavorId = it.flavorId,
                user1Rating = it.user1Rating,
                user2Rating = it.user2Rating,
                user1Note = it.user1Note,
                user2Note = it.user2Note,
                timestamp = it.timestamp
            )
        }

        val localInventory = inventoryDao.getAllInventoryList().map {
            InventoryDto(
                flavorId = it.flavorId,
                sachetCount = it.sachetCount,
                lastUpdated = it.lastUpdated
            )
        }

        val localMixes = mixDao.getAllMixesList().map {
            MixDto(
                mixName = it.mixName,
                flavorA = it.flavorA,
                flavorB = it.flavorB,
                ratio = it.ratio,
                rating = it.rating,
                timestamp = it.timestamp
            )
        }

        val localAchievements = achievementDao.getAllAchievementsList().map {
            AchievementDto(
                userId = it.userId,
                badgeId = it.badgeId,
                date = it.date
            )
        }

        val localProfiles = userProfileDao.getAllProfilesList().map {
            UserProfileDto(
                userId = it.userId,
                displayName = it.displayName,
                avatarEmoji = it.avatarEmoji,
                favoriteCategory = it.favoriteCategory,
                lastUpdated = it.lastUpdated
            )
        }

        val payload = SheetsDataPayload(
            ratings = localRatings,
            inventory = localInventory,
            mixes = localMixes,
            achievements = localAchievements,
            profiles = localProfiles
        )

        val result = syncService.pushAndPull(webAppUrl, apiKey, payload)
        if (result is SyncResult.Success) {
            val remote = result.remoteData
            remote.ratings?.let { list ->
                val entities = list.filter { it.flavorId.isNotBlank() }.map {
                    FlavorRatingEntity(
                        flavorId = it.flavorId,
                        user1Rating = it.user1Rating,
                        user2Rating = it.user2Rating,
                        user1Note = it.user1Note,
                        user2Note = it.user2Note,
                        timestamp = it.timestamp
                    )
                }
                ratingDao.insertOrUpdateAll(entities)
            }

            remote.inventory?.let { list ->
                val entities = list.filter { it.flavorId.isNotBlank() }.map {
                    FlavorInventoryEntity(
                        flavorId = it.flavorId,
                        sachetCount = it.sachetCount,
                        lastUpdated = it.lastUpdated
                    )
                }
                inventoryDao.insertOrUpdateAll(entities)
            }

            remote.mixes?.let { list ->
                // FIX: dedupe incoming mixes against local ones to prevent
                // duplicate rows on every sync (id is autoGenerate, so a
                // plain insert would always create new rows).
                val existingSignatures = mixDao.getAllMixesList()
                    .map { "${it.mixName}|${it.flavorA}|${it.flavorB}" }
                    .toSet()
                val entities = list
                    .filter { it.mixName.isNotBlank() }
                    .filter { "${it.mixName}|${it.flavorA}|${it.flavorB}" !in existingSignatures }
                    .map {
                        MixRecipeEntity(
                            mixName = it.mixName,
                            flavorA = it.flavorA,
                            flavorB = it.flavorB,
                            ratio = it.ratio,
                            rating = it.rating,
                            timestamp = it.timestamp
                        )
                    }
                if (entities.isNotEmpty()) {
                    mixDao.insertMixes(entities)
                }
            }

            remote.achievements?.let { list ->
                // FIX: same dedupe issue - id is autoGenerate, IGNORE can't
                // dedupe on (userId, badgeId). Filter before insert.
                val existingKeys = achievementDao.getAllAchievementsList()
                    .map { "${it.userId}|${it.badgeId}" }
                    .toSet()
                val entities = list
                    .filter { it.badgeId.isNotBlank() }
                    .filter { "${it.userId}|${it.badgeId}" !in existingKeys }
                    .map {
                        AchievementEntity(
                            userId = it.userId,
                            badgeId = it.badgeId,
                            date = it.date
                        )
                    }
                if (entities.isNotEmpty()) {
                    achievementDao.insertAchievements(entities)
                }
            }

            remote.profiles?.let { list ->
                val entities = list.filter { it.userId.isNotBlank() }.map {
                    UserProfileEntity(
                        userId = it.userId,
                        displayName = it.displayName,
                        avatarEmoji = it.avatarEmoji,
                        favoriteCategory = it.favoriteCategory,
                        lastUpdated = it.lastUpdated
                    )
                }
                if (entities.isNotEmpty()) {
                    userProfileDao.insertOrUpdateAll(entities)
                }
            }
        }
        return result
    }

    suspend fun checkAndTriggerAchievements(): List<String> {
        val existingBadges = achievementDao.getAllAchievementsList().map { it.badgeId }.toSet()
        val ratings = ratingDao.getAllRatingsList()
        val mixes = mixDao.getAllMixesList()
        val testedCount = ratings.count { it.isTestedByAnyone }
        val totalFlavors = HolyFlavorsCatalog.ALL_FLAVORS.size
        val now = getIsoTimestamp()
        val newlyUnlocked = mutableListOf<String>()

        suspend fun tryUnlock(badgeId: String) {
            if (!existingBadges.contains(badgeId)) {
                achievementDao.insertAchievement(AchievementEntity(userId = "all", badgeId = badgeId, date = now))
                newlyUnlocked.add(badgeId)
            }
        }

        if (testedCount >= 1) tryUnlock("first_sip")
        if (testedCount >= 10) tryUnlock("tasting_pro")
        if (testedCount >= totalFlavors) tryUnlock("deluxe_box_conquered")

        val totalEnergy = HolyFlavorsCatalog.ALL_FLAVORS.count { it.category == FlavorCategory.ENERGY }
        val energyTested = ratings.count { r ->
            val flavor = HolyFlavorsCatalog.getFlavorById(r.flavorId)
            flavor?.category == FlavorCategory.ENERGY && r.isTestedByAnyone
        }
        if (energyTested >= totalEnergy) tryUnlock("energy_overload")

        val totalTea = HolyFlavorsCatalog.ALL_FLAVORS.count { it.category == FlavorCategory.ICED_TEA }
        val teaTested = ratings.count { r ->
            val flavor = HolyFlavorsCatalog.getFlavorById(r.flavorId)
            flavor?.category == FlavorCategory.ICED_TEA && r.isTestedByAnyone
        }
        if (teaTested >= totalTea) tryUnlock("tea_master")

        if (mixes.isNotEmpty()) tryUnlock("master_mixologist")

        return newlyUnlocked
    }

    private fun calculateAnalytics(
        uiList: List<FlavorUiModel>,
        inventories: List<FlavorInventoryEntity>
    ): AnalyticsUiModel {
        val testedList = uiList.filter { it.isTested }
        val bothTestedList = uiList.filter { it.rating.isTestedByBoth }

        // Match Score %
        val matchScore = if (bothTestedList.isNotEmpty()) {
            val totalDiff = bothTestedList.sumOf { abs(it.rating.user1Rating - it.rating.user2Rating) }
            val maxPossibleDiff = bothTestedList.size * 10.0
            val agreementRatio = 1.0 - (totalDiff / maxPossibleDiff)
            (agreementRatio * 100).toInt().coerceIn(0, 100)
        } else {
            100
        }

        // Biggest Disagreement
        val biggestDiffPair = bothTestedList.maxByOrNull { abs(it.rating.user1Rating - it.rating.user2Rating) }?.let {
            Pair(it.flavor, abs(it.rating.user1Rating - it.rating.user2Rating))
        }

        // Category Averages and Progress
        val catAverages = FlavorCategory.entries.associateWith { category ->
            val catFlavors = uiList.filter { it.flavor.category == category && it.averageScore > 0 }
            if (catFlavors.isNotEmpty()) {
                catFlavors.map { it.averageScore }.average()
            } else {
                0.0
            }
        }

        val catProgressList = FlavorCategory.entries.map { cat ->
            val flavorsInCat = uiList.filter { it.flavor.category == cat }
            val tested = flavorsInCat.count { it.isTested }
            val total = flavorsInCat.size
            val avg = if (tested > 0) flavorsInCat.filter { it.averageScore > 0 }.map { it.averageScore }.average() else 0.0
            CategoryProgress(
                category = cat,
                testedCount = tested,
                totalCount = total,
                isComplete = tested >= total && total > 0,
                averageRating = if (avg.isNaN()) 0.0 else avg
            )
        }

        // Top 3 Flavors
        val top3Flavors = testedList
            .sortedByDescending { it.averageScore }
            .take(3)
            .map { Pair(it.flavor, it.averageScore) }

        // Must Buy List (both rated >= 8.0)
        val mustBuyList = uiList.filter { it.isMustBuy }.map { it.flavor }

        // Full Shopping List (Must Buy OR 0 Sachets remaining)
        val mustBuyFullItems = uiList
            .filter { it.isMustBuy || it.isOutOfStock }
            .map {
                MustBuyItem(
                    flavor = it.flavor,
                    averageRating = it.averageScore,
                    sachetsRemaining = it.inventory.sachetCount,
                    isOutOfStock = it.isOutOfStock,
                    isTopRatedBoth = it.isMustBuy
                )
            }

        val bestOverall = top3Flavors.firstOrNull()

        val totalRemaining = inventories.sumOf { it.sachetCount }
        val totalInitial = HolyFlavorsCatalog.ALL_FLAVORS.sumOf { it.defaultSachets }
        val totalConsumed = (totalInitial - totalRemaining).coerceAtLeast(0)

        return AnalyticsUiModel(
            matchScorePercent = matchScore,
            biggestDisagreement = biggestDiffPair,
            categoryAverages = catAverages,
            categoryProgressList = catProgressList,
            bestOverallFlavor = bestOverall,
            top3Flavors = top3Flavors,
            mustBuyList = mustBuyList,
            mustBuyFullItems = mustBuyFullItems,
            totalTestedCount = testedList.size,
            totalFlavorsCount = HolyFlavorsCatalog.ALL_FLAVORS.size,
            totalSachetsRemaining = totalRemaining,
            totalSachetsConsumed = totalConsumed
        )
    }

    private fun getIsoTimestamp(): String {
        // Real UTC (Instant), no fake 'Z' on local time
        return Instant.now().truncatedTo(ChronoUnit.SECONDS).toString()
    }
}
