package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.model.HolyFlavorsCatalog
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.temporal.ChronoUnit

@Database(
    entities = [
        FlavorRatingEntity::class,
        FlavorInventoryEntity::class,
        MixRecipeEntity::class,
        AchievementEntity::class,
        UserProfileEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun flavorRatingDao(): FlavorRatingDao
    abstract fun flavorInventoryDao(): FlavorInventoryDao
    abstract fun mixRecipeDao(): MixRecipeDao
    abstract fun achievementDao(): AchievementDao
    abstract fun userProfileDao(): UserProfileDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "remix_holy_database"
                )
                .addCallback(DatabaseCallback(scope))
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback(
            private val scope: CoroutineScope
        ) : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                scope.launch(Dispatchers.IO) {
                    INSTANCE?.let { database ->
                        populateInitialData(database)
                    }
                }
            }

            override fun onOpen(db: SupportSQLiteDatabase) {
                super.onOpen(db)
                scope.launch(Dispatchers.IO) {
                    INSTANCE?.let { database ->
                        ensureDefaultProfiles(database)
                        ensureCatalogSynchronized(database)
                    }
                }
            }
        }

        suspend fun ensureDefaultProfiles(database: AppDatabase) = kotlinx.coroutines.withContext(Dispatchers.IO) {
            val profiles = database.userProfileDao().getAllProfilesList()
            if (profiles.isEmpty()) {
                val now = Instant.now().truncatedTo(ChronoUnit.SECONDS).toString()
                database.userProfileDao().insertOrUpdateAll(
                    listOf(
                        UserProfileEntity(
                            userId = "user1",
                            displayName = "Alex",
                            avatarEmoji = "⚡",
                            favoriteCategory = "Energy",
                            lastUpdated = now
                        ),
                        UserProfileEntity(
                            userId = "user2",
                            displayName = "Sarah",
                            avatarEmoji = "💖",
                            favoriteCategory = "Iced Tea",
                            lastUpdated = now
                        )
                    )
                )
            }
        }

        suspend fun ensureCatalogSynchronized(database: AppDatabase) = kotlinx.coroutines.withContext(Dispatchers.IO) {
            val now = Instant.now().truncatedTo(ChronoUnit.SECONDS).toString()
            val existingInventory = database.flavorInventoryDao().getAllInventoryList().associateBy { it.flavorId }
            val existingRatings = database.flavorRatingDao().getAllRatingsList().associateBy { it.flavorId }

            val newInventory = mutableListOf<FlavorInventoryEntity>()
            val newRatings = mutableListOf<FlavorRatingEntity>()

            for (flavor in HolyFlavorsCatalog.ALL_FLAVORS) {
                if (!existingInventory.containsKey(flavor.id)) {
                    newInventory.add(
                        FlavorInventoryEntity(
                            flavorId = flavor.id,
                            sachetCount = flavor.defaultSachets,
                            lastUpdated = now
                        )
                    )
                }
                if (!existingRatings.containsKey(flavor.id)) {
                    newRatings.add(
                        FlavorRatingEntity(
                            flavorId = flavor.id,
                            user1Rating = 0.0,
                            user2Rating = 0.0,
                            user1Note = "",
                            user2Note = "",
                            timestamp = now
                        )
                    )
                }
            }

            if (newInventory.isNotEmpty()) {
                database.flavorInventoryDao().insertOrUpdateAll(newInventory)
            }
            if (newRatings.isNotEmpty()) {
                database.flavorRatingDao().insertOrUpdateAll(newRatings)
            }
        }

        suspend fun populateInitialData(database: AppDatabase) = kotlinx.coroutines.withContext(Dispatchers.IO) {
            val now = Instant.now().truncatedTo(ChronoUnit.SECONDS).toString()
            
            // Seed default user profiles
            database.userProfileDao().insertOrUpdateAll(
                listOf(
                    UserProfileEntity(
                        userId = "user1",
                        displayName = "Alex",
                        avatarEmoji = "⚡",
                        favoriteCategory = "Energy",
                        lastUpdated = now
                    ),
                    UserProfileEntity(
                        userId = "user2",
                        displayName = "Sarah",
                        avatarEmoji = "💖",
                        favoriteCategory = "Iced Tea",
                        lastUpdated = now
                    )
                )
            )

            // Seed all 29 flavors with initial inventory
            val initialInventory = HolyFlavorsCatalog.ALL_FLAVORS.map { flavor ->
                FlavorInventoryEntity(
                    flavorId = flavor.id,
                    sachetCount = flavor.defaultSachets,
                    lastUpdated = now
                )
            }
            database.flavorInventoryDao().insertOrUpdateAll(initialInventory)

            // Seed empty ratings placeholder
            val initialRatings = HolyFlavorsCatalog.ALL_FLAVORS.map { flavor ->
                FlavorRatingEntity(
                    flavorId = flavor.id,
                    user1Rating = 0.0,
                    user2Rating = 0.0,
                    user1Note = "",
                    user2Note = "",
                    timestamp = now
                )
            }
            database.flavorRatingDao().insertOrUpdateAll(initialRatings)
        }
    }
}
