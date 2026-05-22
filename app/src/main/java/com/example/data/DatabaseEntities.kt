package com.example.data

import androidx.room.*

@Entity(tableName = "users")
data class User(
    @PrimaryKey val id: String,
    val username: String,
    val displayName: String,
    val email: String,
    val bio: String,
    val avatarUrl: String,
    val followersCount: Int = 0,
    val followingCount: Int = 0,
    val isCreatorVerified: Boolean = false,
    val isPremiumSubscriber: Boolean = false,
    val coins: Int = 100
)

@Entity(tableName = "videos")
data class Video(
    @PrimaryKey val id: String,
    val creatorId: String,
    val creatorName: String,
    val creatorAvatarUrl: String,
    val title: String,
    val caption: String,
    val category: String,
    val hashtags: String, // Comma-separated list
    val videoUrl: String,
    val thumbnailUrl: String,
    val musicTitle: String,
    val likesCount: Int = 0,
    val commentsCount: Int = 0,
    val sharesCount: Int = 0,
    val isLiked: Boolean = false,
    val isSaved: Boolean = false,
    val timestamp: Long = System.currentTimeMillis(),
    val isAiRecommended: Boolean = false
)

@Entity(tableName = "comments")
data class Comment(
    @PrimaryKey val id: String,
    val videoId: String,
    val userId: String,
    val userName: String,
    val userAvatarUrl: String,
    val content: String,
    val timestamp: Long = System.currentTimeMillis(),
    val likesCount: Int = 0,
    val parentId: String? = null, // Nested comments support
    val isPinned: Boolean = false,
    val theoryBadge: String? = null // Special badge for mystery theories (e.g. "Lead Sleuth", "Suspect Theory")
)

@Entity(tableName = "followers")
data class Follower(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: String, // the person being followed
    val followerUserId: String // the person following them
)

@Entity(tableName = "notifications")
data class Notification(
    @PrimaryKey val id: String,
    val title: String,
    val message: String,
    val type: String, // LIKED, COMMENTED, FOLLOWED, MYSTERY_ALERT, UPLOAD_SUCCESS
    val relativeId: String? = null,
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false
)

@Entity(tableName = "watch_history")
data class WatchHistory(
    @PrimaryKey val id: String,
    val userId: String,
    val videoId: String,
    val category: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "reports")
data class Report(
    @PrimaryKey val id: String,
    val videoId: String,
    val videoTitle: String,
    val reportedName: String,
    val reason: String,
    val timestamp: Long = System.currentTimeMillis(),
    val status: String = "PENDING" // PENDING, RESOLVED
)
