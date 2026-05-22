package com.example.data

import android.content.Context
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import java.util.UUID

class AppRepository(private val appDao: AppDao) {

    // Users
    fun getUserByIdFlow(userId: String): Flow<User?> = appDao.getUserByIdFlow(userId)
    suspend fun getUserById(userId: String): User? = appDao.getUserById(userId)
    suspend fun getUserByEmail(email: String): User? = appDao.getUserByEmail(email)
    suspend fun insertUser(user: User) = appDao.insertUser(user)
    suspend fun updateUser(user: User) = appDao.updateUser(user)
    fun getAllUsersFlow(): Flow<List<User>> = appDao.getAllUsersFlow()

    // Videos
    fun getAllVideosFlow(): Flow<List<Video>> = appDao.getAllVideosFlow()
    fun getVideosByCategoryFlow(category: String): Flow<List<Video>> = appDao.getVideosByCategoryFlow(category)
    fun searchVideosFlow(query: String): Flow<List<Video>> = appDao.searchVideosFlow(query)
    fun getVideosByCreatorFlow(creatorId: String): Flow<List<Video>> = appDao.getVideosByCreatorFlow(creatorId)
    fun getSavedVideosFlow(): Flow<List<Video>> = appDao.getSavedVideosFlow()
    suspend fun getVideoById(id: String): Video? = appDao.getVideoById(id)
    suspend fun insertVideo(video: Video) = appDao.insertVideo(video)
    suspend fun updateVideo(video: Video) = appDao.updateVideo(video)
    suspend fun deleteVideo(videoId: String) = appDao.deleteVideo(videoId)

    // Comments
    fun getCommentsForVideoFlow(videoId: String): Flow<List<Comment>> = appDao.getCommentsForVideoFlow(videoId)
    suspend fun insertComment(comment: Comment) = appDao.insertComment(comment)
    suspend fun updateComment(comment: Comment) = appDao.updateComment(comment)

    // Followers
    fun isFollowingFlow(userId: String, followerUserId: String): Flow<Boolean> = appDao.isFollowingFlow(userId, followerUserId)
    suspend fun insertFollower(userId: String, followerUserId: String) = appDao.insertFollower(Follower(userId = userId, followerUserId = followerUserId))
    suspend fun removeFollower(userId: String, followerUserId: String) = appDao.removeFollower(userId, followerUserId)

    // Notifications
    fun getAllNotificationsFlow(): Flow<List<Notification>> = appDao.getAllNotificationsFlow()
    suspend fun insertNotification(notification: Notification) = appDao.insertNotification(notification)
    suspend fun markAllNotificationsRead() = appDao.markAllNotificationsRead()

    // Watch History
    suspend fun insertWatchHistory(watchHistory: WatchHistory) = appDao.insertWatchHistory(watchHistory)
    fun getWatchHistoryFlow(userId: String): Flow<List<WatchHistory>> = appDao.getWatchHistoryFlow(userId)

    // Reports
    fun getAllReportsFlow(): Flow<List<Report>> = appDao.getAllReportsFlow()
    suspend fun insertReport(report: Report) = appDao.insertReport(report)
    suspend fun updateReport(report: Report) = appDao.updateReport(report)

    // Prepupulate Mock Data with highly realistic DarkVerse Thriller Content
    suspend fun prepopulateIfNeeded() {
        val allVideos = appDao.getAllVideosFlow().firstOrNull()
        if (allVideos.isNullOrEmpty()) {
            // Insert Creators
            val creators = listOf(
                User(
                    id = "creator_sherlock",
                    username = "sherlock_investigates",
                    displayName = "Sherlock Investigative Team",
                    email = "sherlock@darkverse.com",
                    bio = "Deconstructing psychological crimes, serial mysteries, and forensic slip-ups. Trust no alibi.",
                    avatarUrl = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=150",
                    followersCount = 48200,
                    followingCount = 142,
                    isCreatorVerified = true,
                    isPremiumSubscriber = false
                ),
                User(
                    id = "creator_mafiahistory",
                    username = "gangland_files",
                    displayName = "Gangland & Underworld Chronicles",
                    email = "mafia@darkverse.com",
                    bio = "The dark underbelly of history. Inside the codes, alliances, and downfall of Indian Mafia & international cartels.",
                    avatarUrl = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=150",
                    followersCount = 125900,
                    followingCount = 89,
                    isCreatorVerified = true,
                    isPremiumSubscriber = true
                ),
                User(
                    id = "creator_darkweb",
                    username = "cyber_anomaly",
                    displayName = "Cyber Crime & Scam Expose",
                    email = "scams@darkverse.com",
                    bio = "Shedding light on the unseen. Exposing phishing networks, Dark Web undergrounds, and complex digital scams.",
                    avatarUrl = "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?w=150",
                    followersCount = 67300,
                    followingCount = 44,
                    isCreatorVerified = true,
                    isPremiumSubscriber = true
                ),
                User(
                    id = "creator_horror",
                    username = "paranormal_logs",
                    displayName = "The Horror Files",
                    email = "horror@darkverse.com",
                    bio = "Real urban legends, bone-chilling supernatural investigations, and tapes that defy science.",
                    avatarUrl = "https://images.unsplash.com/photo-1438761681033-6461ffad8d80?w=150",
                    followersCount = 203400,
                    followingCount = 12,
                    isCreatorVerified = false,
                    isPremiumSubscriber = false
                )
            )

            for (creator in creators) {
                appDao.insertUser(creator)
            }

            // Insert initial high-fidelity videos matching the requested categories and Mixkit vertical URLs
            val initialVideos = listOf(
                Video(
                    id = "video_1",
                    creatorId = "creator_sherlock",
                    creatorName = "Sherlock Investigative team",
                    creatorAvatarUrl = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=150",
                    title = "The Zodiac's Unsolved 340 Cipher Decryption",
                    caption = "For 51 years, the Zodiac killer's cipher taunted investigators. In 2020, a trio of sleuths finally cracked the code, exposing a chilling, direct threat. #serialkillers #unsolved #mystery",
                    category = "Serial Killers",
                    hashtags = "serialkillers,unsolved,mystery",
                    videoUrl = "https://assets.mixkit.co/videos/preview/mixkit-security-camera-at-night-in-a-parking-lot-44755-large.mp4",
                    thumbnailUrl = "https://images.unsplash.com/photo-1509248961158-e54f6934749c?w=400",
                    musicTitle = "Ambient Suspect Track - DarkVerse Audio",
                    likesCount = 24500,
                    commentsCount = 892,
                    sharesCount = 1200,
                    isLiked = false,
                    isSaved = false,
                    isAiRecommended = true
                ),
                Video(
                    id = "video_2",
                    creatorId = "creator_mafiahistory",
                    creatorName = "Gangland & Underworld Chronicles",
                    creatorAvatarUrl = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=150",
                    title = "The Rise and Reign of Mumbai's Underworld",
                    caption = "How the 1980s gold smuggling syndicates evolved into the modern mafia empire. A story of codes, extreme street battles, and absolute power. #indianmafia #gangster #darkhistory",
                    category = "Indian Mafia",
                    hashtags = "indianmafia,gangster,darkhistory",
                    videoUrl = "https://assets.mixkit.co/videos/preview/mixkit-mysterious-foggy-forest-with-pines-39828-large.mp4",
                    thumbnailUrl = "https://images.unsplash.com/photo-1453728013993-6d66e9c9123a?w=400",
                    musicTitle = "Underworld Requiem - DJ DarkPulse",
                    likesCount = 89100,
                    commentsCount = 3105,
                    sharesCount = 15900,
                    isLiked = true,
                    isSaved = true,
                    isAiRecommended = false
                ),
                Video(
                    id = "video_3",
                    creatorId = "creator_darkweb",
                    creatorName = "Cyber Crime & Scam Expose",
                    creatorAvatarUrl = "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?w=150",
                    title = "The Silk Road Dark Web Empire Collapse",
                    caption = "Inside the FBI raid that brought down Ross Ulbricht. How a simple coding error in the marketplace server leaked his coordinates to authorities. #darkweb #scamexpose #cybercrime",
                    category = "Dark Web",
                    hashtags = "darkweb,scamexpose,cybercrime",
                    videoUrl = "https://assets.mixkit.co/videos/preview/mixkit-cyberpunk-city-street-with-neon-lights-42289-large.mp4",
                    thumbnailUrl = "https://images.unsplash.com/photo-1526374965328-7f61d4dc18c5?w=400",
                    musicTitle = "Cyber Security Glitch - TechBeat",
                    likesCount = 104500,
                    commentsCount = 5780,
                    sharesCount = 20500,
                    isLiked = false,
                    isSaved = false,
                    isAiRecommended = true
                ),
                Video(
                    id = "video_4",
                    creatorId = "creator_horror",
                    creatorName = "The Horror Files",
                    creatorAvatarUrl = "https://images.unsplash.com/photo-1438761681033-6461ffad8d80?w=150",
                    title = "The Dyatlov Pass Mystery Explained",
                    caption = "9 hikers mysteriously ripped their tent from inside and ran barefoot into freezing subzero winds. What truly frightened them that night in the Urals? #horrorfiles #unsolvedmystery #unexplained",
                    category = "Unsolved Mystery",
                    hashtags = "horrorfiles,unsolvedmystery,unexplained",
                    videoUrl = "https://assets.mixkit.co/videos/preview/mixkit-mysterious-forest-foggy-daylight-44754-large.mp4",
                    thumbnailUrl = "https://images.unsplash.com/photo-1518005020951-eccb494ad742?w=400",
                    musicTitle = "Silent Night Spooky - NightCrawler",
                    likesCount = 312000,
                    commentsCount = 14210,
                    sharesCount = 68400,
                    isLiked = false,
                    isSaved = false,
                    isAiRecommended = true
                ),
                Video(
                    id = "video_5",
                    creatorId = "creator_darkweb",
                    creatorName = "Cyber Crime & Scam Expose",
                    creatorAvatarUrl = "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?w=150",
                    title = "The $4 Billion Crypto Queen Scam",
                    caption = "Dr. Ruja Ignatova convinced millions to invest in 'OneCoin' - a fake cryptocurrency. She boarded a flight to Greece in 2017 and vanished forever with the cash. #scamexpose #psychological #scam",
                    category = "Scam Expose",
                    hashtags = "scamexpose,psychological,scam",
                    videoUrl = "https://assets.mixkit.co/videos/preview/mixkit-rain-on-a-window-at-night-with-city-lights-44720-large.mp4",
                    thumbnailUrl = "https://images.unsplash.com/photo-1621416894569-0f39ed31d247?w=400",
                    musicTitle = "Corporate Greed - Synthwave Mystery",
                    likesCount = 56200,
                    commentsCount = 1890,
                    sharesCount = 6720,
                    isLiked = false,
                    isSaved = false,
                    isAiRecommended = false
                ),
                Video(
                    id = "video_6",
                    creatorId = "creator_sherlock",
                    creatorName = "Sherlock Investigative Team",
                    creatorAvatarUrl = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=150",
                    title = "The Spy Who Left No Fingerprints",
                    caption = "How the KGB agent code-named 'Spectre' successfully penetrated governmental vaults in the Cold War without leaving a trace of DNA behind. #spystories #spy #coldwar",
                    category = "Spy Stories",
                    hashtags = "spystories,spy,coldwar",
                    videoUrl = "https://assets.mixkit.co/videos/preview/mixkit-spooky-shadowy-trees-on-a-windy-night-44753-large.mp4",
                    thumbnailUrl = "https://images.unsplash.com/photo-1478760329108-5c3ed9d495a0?w=400",
                    musicTitle = "Espionage Suspect Synth - MI6 Track",
                    likesCount = 38900,
                    commentsCount = 621,
                    sharesCount = 3300,
                    isLiked = false,
                    isSaved = false,
                    isAiRecommended = true
                )
            )

            for (video in initialVideos) {
                appDao.insertVideo(video)
            }

            // Insert initial interactive comments
            val comments = listOf(
                Comment(
                    id = "comment_1",
                    videoId = "video_1",
                    userId = "user_brian",
                    userName = "Detective_Brian",
                    userAvatarUrl = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=150",
                    content = "The deciphering was revolutionary! The 9-step diagonal shift was incredibly brilliant to solve. Who knew Zodiac was using such mathematical schemes?",
                    likesCount = 4210,
                    timestamp = System.currentTimeMillis() - 86400000,
                    isPinned = true,
                    theoryBadge = "Sleuth Lead"
                ),
                Comment(
                    id = "comment_2",
                    videoId = "video_1",
                    userId = "user_mystery_hunter",
                    userName = "mystery_hunter",
                    userAvatarUrl = "https://images.unsplash.com/photo-1570295999919-56ceb5ecca61?w=150",
                    content = "I still feel Zodiac wasn't just one person. There are too many inconsistencies in descriptions of witnesses.",
                    likesCount = 1205,
                    timestamp = System.currentTimeMillis() - 36000000,
                    isPinned = false,
                    theoryBadge = "Theory Master"
                ),
                Comment(
                    id = "comment_3",
                    videoId = "video_2",
                    userId = "user_history_geek",
                    userName = "history_buff_india",
                    userAvatarUrl = "https://images.unsplash.com/photo-1527980965255-d3b416303d12?w=150",
                    content = "Absolute masterclass report! The 70s-80s gold smuggling routes were heavily integrated into high shipping channels.",
                    likesCount = 890,
                    timestamp = System.currentTimeMillis() - 43200000
                ),
                Comment(
                    id = "comment_4",
                    videoId = "video_4",
                    userId = "user_physics",
                    userName = "subzero_science",
                    userAvatarUrl = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=150",
                    content = "Kármán vortex street theory explains the infrasound inducing terrifying panic and causing them to rip the tent to run. The wind resonance mimics fear frequencies!",
                    likesCount = 12050,
                    timestamp = System.currentTimeMillis() - 10000000,
                    isPinned = true,
                    theoryBadge = "Infrasound Theory"
                )
            )

            for (comment in comments) {
                appDao.insertComment(comment)
            }

            // Insert initial notifications
            val notifications = listOf(
                Notification(
                    id = "notif_1",
                    title = "🚨 New Dark Case Added",
                    message = "Underworld Chronicles posted a new story: 'The Gangster King of Delhi'. Watch now!",
                    type = "MYSTERY_ALERT",
                    relativeId = "video_2",
                    timestamp = System.currentTimeMillis() - 1800000
                ),
                Notification(
                    id = "notif_2",
                    title = "👤 New Follower",
                    message = "dark_detective_99 started following you yesterday.",
                    type = "FOLLOWED",
                    relativeId = "creator_sherlock",
                    timestamp = System.currentTimeMillis() - 3600000 * 4
                ),
                Notification(
                    id = "notif_3",
                    title = "⚡ Video Trending",
                    message = "Your comment on 'Dyatlov Pass Mystery' is blowin' up! 12K+ users liked your theory.",
                    type = "LIKED",
                    relativeId = "video_4",
                    timestamp = System.currentTimeMillis() - 3600000 * 8
                )
            )

            for (notif in notifications) {
                appDao.insertNotification(notif)
            }
        }
    }
}
