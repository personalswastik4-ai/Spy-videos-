package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import com.example.service.GeminiClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

sealed class Screen {
    object Home : Screen()
    object Explore : Screen()
    object Upload : Screen()
    object Notifications : Screen()
    object Profile : Screen()
    object Admin : Screen()
    object Premium : Screen()
    data class CategoryDetail(val categoryName: String) : Screen()
    data class VideoViewer(val videoId: String) : Screen()
}

class DarkVerseViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    val repository = AppRepository(db.appDao())

    // UI Screen Navigation State
    private val _currentScreen = MutableStateFlow<Screen>(Screen.Home)
    val currentScreen: StateFlow<Screen> = _currentScreen.asStateFlow()

    private val navigationStack = mutableListOf<Screen>()

    fun navigateTo(screen: Screen) {
        navigationStack.add(_currentScreen.value)
        _currentScreen.value = screen
    }

    fun navigateBack(): Boolean {
        return if (navigationStack.isNotEmpty()) {
            _currentScreen.value = navigationStack.removeAt(navigationStack.size - 1)
            true
        } else {
            false
        }
    }

    // Active Tab (inside custom bottom navigation)
    private val _activeTab = MutableStateFlow("Home")
    val activeTab: StateFlow<String> = _activeTab.asStateFlow()

    fun selectTab(tab: String) {
        _activeTab.value = tab
        when (tab) {
            "Home" -> _currentScreen.value = Screen.Home
            "Explore" -> _currentScreen.value = Screen.Explore
            "Upload" -> _currentScreen.value = Screen.Upload
            "Notifications" -> _currentScreen.value = Screen.Notifications
            "Profile" -> _currentScreen.value = Screen.Profile
        }
    }

    // Current Session / Logged In User
    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    // Global Videos Flow
    val allVideos: StateFlow<List<Video>> = repository.getAllVideosFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Selected category for video list
    private val _selectedCategory = MutableStateFlow("Serial Killers")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    val categoryVideos: StateFlow<List<Video>> = _selectedCategory
        .flatMapLatest { cat -> repository.getVideosByCategoryFlow(cat) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Active Playing Index (for vertical full-screen feeding)
    private val _activeVideoIndex = MutableStateFlow(0)
    val activeVideoIndex: StateFlow<Int> = _activeVideoIndex.asStateFlow()

    fun setActiveVideoIndex(index: Int) {
        _activeVideoIndex.value = index
    }

    // Comments list for active video
    private val _activeVideoIdForComments = MutableStateFlow<String?>(null)
    val activeVideoComments: StateFlow<List<Comment>> = _activeVideoIdForComments
        .filterNotNull()
        .flatMapLatest { videoId -> repository.getCommentsForVideoFlow(videoId) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setActiveVideoForComments(videoId: String?) {
        _activeVideoIdForComments.value = videoId
    }

    // Search Query State
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val searchResults: StateFlow<List<Video>> = _searchQuery
        .debounce(300)
        .flatMapLatest { query ->
            if (query.isBlank()) {
                flowOf(emptyList())
            } else {
                repository.searchVideosFlow(query)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    // Notifications Flow
    val notifications: StateFlow<List<Notification>> = repository.getAllNotificationsFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Reports Flow
    val reports: StateFlow<List<Report>> = repository.getAllReportsFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Saved Videos
    val savedVideos: StateFlow<List<Video>> = repository.getSavedVideosFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Upload Panel States
    private val _uploadTitle = MutableStateFlow("")
    val uploadTitle = _uploadTitle.asStateFlow()
    private val _uploadCategory = MutableStateFlow("Serial Killers")
    val uploadCategory = _uploadCategory.asStateFlow()
    private val _uploadHashtags = MutableStateFlow("mystery, crimesolved")
    val uploadHashtags = _uploadHashtags.asStateFlow()
    private val _uploadCaption = MutableStateFlow("")
    val uploadCaption = _uploadCaption.asStateFlow()
    private val _uploadProgress = MutableStateFlow<Float?>(null)
    val uploadProgress = _uploadProgress.asStateFlow()
    private val _isGeneratingAICaption = MutableStateFlow(false)
    val isGeneratingAICaption = _isGeneratingAICaption.asStateFlow()

    fun updateUploadFields(title: String, category: String, hashtags: String, caption: String) {
        _uploadTitle.value = title
        _uploadCategory.value = category
        _uploadHashtags.value = hashtags
        _uploadCaption.value = caption
    }

    // AI Caption Generator
    fun triggerAICaptionGeneration() {
        val title = _uploadTitle.value
        val category = _uploadCategory.value
        val hashtags = _uploadHashtags.value
        if (title.isBlank()) {
            _uploadCaption.value = "Please fill in the title first to let the AI analyze!"
            return
        }

        _isGeneratingAICaption.value = true
        viewModelScope.launch {
            val generated = GeminiClient.generateCaption(category, title, hashtags)
            _uploadCaption.value = generated
            _isGeneratingAICaption.value = false
        }
    }

    // Watch History Recommendations
    private val _aiRecommendationAlert = MutableStateFlow<String>("Tap to retrieve customized AI Mystery Alerts...")
    val aiRecommendationAlert = _aiRecommendationAlert.asStateFlow()
    private val _retrievingRecommendations = MutableStateFlow(false)
    val retrievingRecommendations = _retrievingRecommendations.asStateFlow()

    fun fetchPersonalizedAIRecommendations() {
        val user = _currentUser.value ?: return
        _retrievingRecommendations.value = true
        viewModelScope.launch {
            val watchedList = repository.getWatchHistoryFlow(user.id).firstOrNull() ?: emptyList()
            val categories = watchedList.map { it.category }.distinct()
            val defaultCategories = if (categories.isEmpty()) listOf("Serial Killers", "Dark Web") else categories
            val response = GeminiClient.getRecommendations(defaultCategories)
            _aiRecommendationAlert.value = response
            _retrievingRecommendations.value = false
        }
    }

    // Initialization
    init {
        viewModelScope.launch {
            // First time pre-populate
            repository.prepopulateIfNeeded()

            // Setup default active user session
            val defaultId = "user_swastik"
            var user = repository.getUserById(defaultId)
            if (user == null) {
                user = User(
                    id = defaultId,
                    username = "swastik_noir",
                    displayName = "Swastik Detective",
                    email = "personalswastik4@gmail.com",
                    bio = "A mystery enthusiast and DarkVerse lead examiner. Scrolling through criminal legends.",
                    avatarUrl = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=150",
                    followersCount = 0,
                    followingCount = 4,
                    isCreatorVerified = false,
                    isPremiumSubscriber = false,
                    coins = 200
                )
                repository.insertUser(user)
            }
            _currentUser.value = user
        }
    }

    // Social actions persistence
    fun toggleLikeVideo(video: Video) {
        viewModelScope.launch {
            val user = _currentUser.value ?: return@launch
            val updatedVideo = video.copy(
                isLiked = !video.isLiked,
                likesCount = if (video.isLiked) video.likesCount - 1 else video.likesCount + 1
            )
            repository.updateVideo(updatedVideo)

            // Auto-trigger a social notification if liking
            if (updatedVideo.isLiked) {
                repository.insertNotification(
                    Notification(
                        id = UUID.randomUUID().toString(),
                        title = "❤️ Video Liked",
                        message = "${user.displayName} liked your post: '${updatedVideo.title}'",
                        type = "LIKED",
                        relativeId = updatedVideo.id,
                        timestamp = System.currentTimeMillis()
                    )
                )
            }
        }
    }

    fun toggleSaveVideo(video: Video) {
        viewModelScope.launch {
            val updatedVideo = video.copy(isSaved = !video.isSaved)
            repository.updateVideo(updatedVideo)
        }
    }

    fun toggleFollowCreator(creatorId: String, currentFollowState: Boolean) {
        viewModelScope.launch {
            val user = _currentUser.value ?: return@launch
            if (currentFollowState) {
                repository.removeFollower(creatorId, user.id)
            } else {
                repository.insertFollower(creatorId, user.id)
                // Trigger followed notification
                repository.insertNotification(
                    Notification(
                        id = UUID.randomUUID().toString(),
                        title = "👤 New Follower",
                        message = "${user.displayName} started following you!",
                        type = "FOLLOWED",
                        relativeId = creatorId,
                        timestamp = System.currentTimeMillis()
                    )
                )
            }

            // Update local user's following count
            val updatedUser = user.copy(
                followingCount = if (currentFollowState) (user.followingCount - 1).coerceAtLeast(0) else user.followingCount + 1
            )
            repository.updateUser(updatedUser)
            _currentUser.value = updatedUser

            // Also update the target creator in our DB if they exist
            val creator = repository.getUserById(creatorId)
            if (creator != null) {
                val updatedCreator = creator.copy(
                    followersCount = if (currentFollowState) (creator.followersCount - 1).coerceAtLeast(0) else creator.followersCount + 1
                )
                repository.updateUser(updatedCreator)
            }
        }
    }

    // Add Comment with custom Discussion Theory
    fun addComment(videoId: String, content: String, isTheory: Boolean) {
        val user = _currentUser.value ?: return
        if (content.isBlank()) return

        viewModelScope.launch {
            val id = UUID.randomUUID().toString()
            val badge = if (isTheory) "Mystery Theory" else null
            val newComment = Comment(
                id = id,
                videoId = videoId,
                userId = user.id,
                userName = user.displayName,
                userAvatarUrl = user.avatarUrl,
                content = content,
                likesCount = 0,
                timestamp = System.currentTimeMillis(),
                theoryBadge = badge
            )
            repository.insertComment(newComment)

            // Trigger notification to creator
            val video = repository.getVideoById(videoId)
            if (video != null) {
                val updatedVideo = video.copy(commentsCount = video.commentsCount + 1)
                repository.updateVideo(updatedVideo)

                repository.insertNotification(
                    Notification(
                        id = UUID.randomUUID().toString(),
                        title = "💬 New Theory Discussed",
                        message = "${user.displayName} commented: \"$content\" on '${video.title}'",
                        type = "COMMENTED",
                        relativeId = video.id,
                        timestamp = System.currentTimeMillis()
                    )
                )
            }
        }
    }

    // Add Watch History Entry
    fun markVideoWatched(videoId: String, category: String) {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            repository.insertWatchHistory(
                WatchHistory(
                    id = UUID.randomUUID().toString(),
                    userId = user.id,
                    videoId = videoId,
                    category = category,
                    timestamp = System.currentTimeMillis()
                )
            )
        }
    }

    // Report Content
    fun reportVideo(videoId: String, videoTitle: String, reporterName: String, reason: String) {
        viewModelScope.launch {
            val report = Report(
                id = UUID.randomUUID().toString(),
                videoId = videoId,
                videoTitle = videoTitle,
                reportedName = reporterName,
                reason = reason,
                timestamp = System.currentTimeMillis(),
                status = "PENDING"
            )
            repository.insertReport(report)
        }
    }

    // Admin Tools
    fun deleteVideoByAdmin(videoId: String) {
        viewModelScope.launch {
            repository.deleteVideo(videoId)
        }
    }

    fun verifyCreatorByAdmin(userId: String) {
        viewModelScope.launch {
            val user = repository.getUserById(userId)
            if (user != null) {
                repository.updateUser(user.copy(isCreatorVerified = true))
            }
        }
    }

    fun blockUserByAdmin(userId: String) {
        viewModelScope.launch {
            // Simulated user ban
            repository.insertNotification(
                Notification(
                    id = UUID.randomUUID().toString(),
                    title = "⚠️ Content Moderated",
                    message = "User $userId has been flagged and suspended for safety guidelines violation.",
                    type = "MYSTERY_ALERT",
                    timestamp = System.currentTimeMillis()
                )
            )
        }
    }

    fun loadCategory(category: String) {
        _selectedCategory.value = category
    }

    // Authentication Simulations
    fun simulateLogin(email: String, name: String) {
        viewModelScope.launch {
            val existing = repository.getUserByEmail(email)
            if (existing != null) {
                _currentUser.value = existing
            } else {
                val newUser = User(
                    id = "user_" + UUID.randomUUID().toString().take(6),
                    username = email.substringBefore("@") + "_noir",
                    displayName = name,
                    email = email,
                    bio = "Newly enlisted investigator in the DarkVerse network.",
                    avatarUrl = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=150",
                    followersCount = 0,
                    followingCount = 1,
                    isCreatorVerified = false,
                    isPremiumSubscriber = false,
                    coins = 100
                )
                repository.insertUser(newUser)
                _currentUser.value = newUser
            }
        }
    }

    fun simulateLogout() {
        _currentUser.value = null
    }

    // Monetization System
    fun earnCoinsByAd() {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            val updatedUser = user.copy(coins = user.coins + 50)
            repository.updateUser(updatedUser)
            _currentUser.value = updatedUser

            repository.insertNotification(
                Notification(
                    id = UUID.randomUUID().toString(),
                    title = "🪙 Coins Earned",
                    message = "You watched an ad and received 50 DarkCoins! Total: ${updatedUser.coins}",
                    type = "UPLOAD_SUCCESS",
                    timestamp = System.currentTimeMillis()
                )
            )
        }
    }

    fun activatePremiumMembership() {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            val updatedUser = user.copy(isPremiumSubscriber = true, coins = user.coins + 500)
            repository.updateUser(updatedUser)
            _currentUser.value = updatedUser

            repository.insertNotification(
                Notification(
                    id = UUID.randomUUID().toString(),
                    title = "💎 Premium Unlocked",
                    message = "Welcome to DarkVerse Elite! Ad-free browsing, special documentaries, and 500 coins added.",
                    type = "MYSTERY_ALERT",
                    timestamp = System.currentTimeMillis()
                )
            )
        }
    }

    // Video uploads completion
    fun uploadVideoNow() {
        val user = _currentUser.value ?: return
        val title = _uploadTitle.value
        val category = _uploadCategory.value
        val hashtags = _uploadHashtags.value
        val caption = _uploadCaption.value

        if (title.isBlank() || caption.isBlank()) return

        viewModelScope.launch {
            _uploadProgress.value = 0.1f
            // Simulate progression
            withContext(Dispatchers.Default) {
                Thread.sleep(300)
                _uploadProgress.value = 0.4f
                Thread.sleep(300)
                _uploadProgress.value = 0.8f
                Thread.sleep(200)
                _uploadProgress.value = 1.0f
            }

            val newVideo = Video(
                id = "video_" + UUID.randomUUID().toString().take(6),
                creatorId = user.id,
                creatorName = user.displayName,
                creatorAvatarUrl = user.avatarUrl,
                title = title,
                caption = caption,
                category = category,
                hashtags = hashtags,
                videoUrl = "https://assets.mixkit.co/videos/preview/mixkit-security-camera-at-night-in-a-parking-lot-44755-large.mp4",
                thumbnailUrl = "https://images.unsplash.com/photo-1541701494587-cb58502866ab?w=400",
                musicTitle = "Original Audio - " + user.displayName,
                likesCount = 0,
                commentsCount = 0,
                sharesCount = 0,
                isLiked = false,
                isSaved = false,
                isAiRecommended = false
            )

            repository.insertVideo(newVideo)
            _uploadProgress.value = null

            // Clean up fields
            _uploadTitle.value = ""
            _uploadCaption.value = ""

            repository.insertNotification(
                Notification(
                    id = UUID.randomUUID().toString(),
                    title = "📤 Upload Successful",
                    message = "Your mystery report \"$title\" was processed and uploaded to the $category files!",
                    type = "UPLOAD_SUCCESS",
                    relativeId = newVideo.id,
                    timestamp = System.currentTimeMillis()
                )
            )

            selectTab("Home")
        }
    }
}
