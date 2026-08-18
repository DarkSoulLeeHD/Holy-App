package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AchievementEntity
import com.example.data.local.AppDatabase
import com.example.data.local.MixRecipeEntity
import com.example.data.local.SyncConfigStore
import com.example.data.local.UserProfileEntity
import com.example.data.model.BadgeCatalog
import com.example.data.model.BadgeDefinition
import com.example.data.model.FlavorCategory
import com.example.data.remote.SyncResult
import com.example.data.repository.AnalyticsUiModel
import com.example.data.repository.CategoryProgress
import com.example.data.repository.FlavorUiModel
import com.example.data.repository.HolyRepository
import com.example.data.repository.MustBuyItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class ActiveUser(val key: String) {
    USER_1("user1"),
    USER_2("user2"),
    DUAL("dual")
}

enum class SortOption(val label: String) {

    RATING_DESC("Höchste Wertung"),
    MOST_DRANK("Meistgetrunken"),
    REORDER_PRIORITY("Wiederkauf-Priorität"),
    DISAGREEMENT("Größte Differenz"),
    ALPHABETICAL("A-Z")
}

data class FilterCriteria(
    val category: FlavorCategory?,
    val sort: SortOption,
    val query: String,
    val user: ActiveUser,
    val mustBuyOnly: Boolean
)

class HolyViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getDatabase(application, viewModelScope)
    private val repository = HolyRepository(database)
    private val syncConfigStore = SyncConfigStore(application)

    init {
        viewModelScope.launch(Dispatchers.IO) {
            repository.ensureDatabaseSeeded()
        }
        // Load persisted sync config (URL + key survive app restarts)
        viewModelScope.launch {
            try {
                val saved = syncConfigStore.config.first()
                _webAppUrl.value = saved.webAppUrl
                if (saved.apiKey.isNotBlank()) {
                    _apiKey.value = saved.apiKey
                }
            } catch (_: Exception) {
                // DataStore read failure must never crash app startup -
                // fall back to defaults, config can be re-entered.
            }
        }
    }

    private val _activeUser = MutableStateFlow(ActiveUser.DUAL)
    val activeUser: StateFlow<ActiveUser> = _activeUser.asStateFlow()

    private val _selectedCategory = MutableStateFlow<FlavorCategory?>(null)
    val selectedCategory: StateFlow<FlavorCategory?> = _selectedCategory.asStateFlow()

    private val _sortOption = MutableStateFlow(SortOption.RATING_DESC)
    val sortOption: StateFlow<SortOption> = _sortOption.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _onlyMustBuyFilter = MutableStateFlow(false)
    val onlyMustBuyFilter: StateFlow<Boolean> = _onlyMustBuyFilter.asStateFlow()

    private val _webAppUrl = MutableStateFlow("")
    val webAppUrl: StateFlow<String> = _webAppUrl.asStateFlow()

    private val _apiKey = MutableStateFlow("REMIX_HOLY_SECRET_2026")
    val apiKey: StateFlow<String> = _apiKey.asStateFlow()

    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    private val _syncMessage = MutableStateFlow<String?>(null)
    val syncMessage: StateFlow<String?> = _syncMessage.asStateFlow()

    private val _latestUnlockedBadge = MutableStateFlow<BadgeDefinition?>(null)
    val latestUnlockedBadge: StateFlow<BadgeDefinition?> = _latestUnlockedBadge.asStateFlow()

    private val _showConfetti = MutableStateFlow(false)
    val showConfetti: StateFlow<Boolean> = _showConfetti.asStateFlow()

    val rawFlavors: StateFlow<List<FlavorUiModel>> = repository.flavorsUiList
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userProfiles: StateFlow<List<UserProfileEntity>> = repository.userProfiles
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val user1Profile: StateFlow<UserProfileEntity> = repository.userProfiles
        .map { list -> list.find { it.userId == "user1" } ?: UserProfileEntity("user1", "Alex", "⚡", "Energy") }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserProfileEntity("user1", "Alex", "⚡", "Energy"))

    val user2Profile: StateFlow<UserProfileEntity> = repository.userProfiles
        .map { list -> list.find { it.userId == "user2" } ?: UserProfileEntity("user2", "Sarah", "💖", "Iced Tea") }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserProfileEntity("user2", "Sarah", "💖", "Iced Tea"))

    val achievements: StateFlow<List<AchievementEntity>> = repository.achievementsList
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val filterCriteria = combine(
        _selectedCategory,
        _sortOption,
        _searchQuery,
        _activeUser
    ) { category, sort, query, user ->
        FilterCriteria(category, sort, query, user, false)
    }.combine(_onlyMustBuyFilter) { criteria, mustBuy ->
        criteria.copy(mustBuyOnly = mustBuy)
    }

    val filteredAndSortedFlavors: StateFlow<List<FlavorUiModel>> = combine(
        rawFlavors,
        filterCriteria
    ) { flavors, criteria ->
        var list = flavors

        if (criteria.category != null) {
            list = list.filter { it.flavor.category == criteria.category }
        }

        if (criteria.mustBuyOnly) {
            list = list.filter { it.isMustBuy }
        }

        if (criteria.query.isNotBlank()) {
            val q = criteria.query.trim().lowercase()
            list = list.filter {
                it.flavor.name.lowercase().contains(q) ||
                it.flavor.description.lowercase().contains(q) ||
                it.flavor.category.displayName.lowercase().contains(q)
            }
        }

        list = when (criteria.sort) {
            SortOption.RATING_DESC -> {
                list.sortedWith(
                    compareByDescending<FlavorUiModel> {
                        when (criteria.user) {
                            ActiveUser.USER_1 -> it.rating.user1Rating
                            ActiveUser.USER_2 -> it.rating.user2Rating
                            ActiveUser.DUAL -> it.averageScore
                        }
                    }.thenBy { it.flavor.name }
                )
            }
            SortOption.MOST_DRANK -> {
                list.sortedByDescending { it.sachetsConsumed }
            }
            SortOption.REORDER_PRIORITY -> {
                list.sortedWith(
                    compareBy<FlavorUiModel> { it.inventory.sachetCount }
                        .thenByDescending { it.averageScore }
                )
            }
            SortOption.DISAGREEMENT -> {
                list.sortedByDescending { it.ratingDifference }
            }
            SortOption.ALPHABETICAL -> {
                list.sortedBy { it.flavor.name }
            }
        }

        list
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val mixes: StateFlow<List<MixRecipeEntity>> = repository.mixesList
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val analytics: StateFlow<AnalyticsUiModel?> = repository.analytics
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun setActiveUser(user: ActiveUser) {
        _activeUser.value = user
    }

    fun setSelectedCategory(category: FlavorCategory?) {
        _selectedCategory.value = category
    }

    fun setSortOption(option: SortOption) {
        _sortOption.value = option
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun toggleMustBuyFilter() {
        _onlyMustBuyFilter.value = !_onlyMustBuyFilter.value
    }

    fun setSyncConfig(url: String, key: String) {
        val trimmedUrl = url.trim()
        val trimmedKey = key.trim()
        _webAppUrl.value = trimmedUrl
        _apiKey.value = trimmedKey
        // Persist so the config survives app restarts
        viewModelScope.launch {
            syncConfigStore.save(trimmedUrl, trimmedKey)
        }
    }

    fun clearSyncMessage() {
        _syncMessage.value = null
    }

    fun dismissUnlockedBadge() {
        _latestUnlockedBadge.value = null
        _showConfetti.value = false
    }

    fun updateRating(
        flavorId: String,
        u1Rating: Double,
        u2Rating: Double,
        u1Note: String,
        u2Note: String
    ) {
        viewModelScope.launch {
            val newlyUnlocked = repository.updateRating(flavorId, u1Rating, u2Rating, u1Note, u2Note)
            triggerBadgeAlertIfAny(newlyUnlocked)
        }
    }

    fun decrementSachet(flavorId: String) {
        viewModelScope.launch {
            repository.decrementSachet(flavorId)
        }
    }

    fun incrementSachet(flavorId: String) {
        viewModelScope.launch {
            repository.incrementSachet(flavorId)
        }
    }

    fun saveMix(name: String, flavorA: String, flavorB: String, ratio: String, rating: Double) {
        viewModelScope.launch {
            val newlyUnlocked = repository.saveMix(name, flavorA, flavorB, ratio, rating)
            triggerBadgeAlertIfAny(newlyUnlocked)
        }
    }

    private fun triggerBadgeAlertIfAny(newlyUnlocked: List<String>) {
        if (newlyUnlocked.isNotEmpty()) {
            val badgeDef = BadgeCatalog.getBadgeById(newlyUnlocked.first())
            if (badgeDef != null) {
                _latestUnlockedBadge.value = badgeDef
                _showConfetti.value = true
            }
        }
    }

    fun deleteMix(id: Long) {
        viewModelScope.launch {
            repository.deleteMix(id)
        }
    }

    fun updateUserProfile(
        userId: String,
        displayName: String,
        avatarEmoji: String,
        favoriteCategory: String = "All"
    ) {
        viewModelScope.launch {
            repository.updateUserProfile(userId, displayName, avatarEmoji, favoriteCategory)
        }
    }

    fun syncWithGoogleSheets() {
        viewModelScope.launch {
            _isSyncing.value = true
            _syncMessage.value = "Synchronisiere mit Google Sheet..."
            val result = repository.syncWithGoogleSheets(_webAppUrl.value, _apiKey.value)
            _isSyncing.value = false
            when (result) {
                is SyncResult.Success -> {
                    _syncMessage.value = result.message
                }
                is SyncResult.Error -> {
                    _syncMessage.value = result.errorMessage
                }
            }
        }
    }
}
