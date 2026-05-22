package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {
    // Users
    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    fun getUserByIdFlow(userId: String): Flow<User?>

    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    suspend fun getUserById(userId: String): User?

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): User?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: User)

    @Update
    suspend fun updateUser(user: User)

    @Query("SELECT * FROM users")
    fun getAllUsersFlow(): Flow<List<User>>

    // Videos
    @Query("SELECT * FROM videos ORDER BY timestamp DESC")
    fun getAllVideosFlow(): Flow<List<Video>>

    @Query("SELECT * FROM videos WHERE category = :category ORDER BY timestamp DESC")
    fun getVideosByCategoryFlow(category: String): Flow<List<Video>>

    @Query("SELECT * FROM videos WHERE title LIKE '%' || :query || '%' OR caption LIKE '%' || :query || '%' OR hashtags LIKE '%' || :query || '%'")
    fun searchVideosFlow(query: String): Flow<List<Video>>

    @Query("SELECT * FROM videos WHERE creatorId = :creatorId ORDER BY timestamp DESC")
    fun getVideosByCreatorFlow(creatorId: String): Flow<List<Video>>

    @Query("SELECT * FROM videos WHERE id = :id LIMIT 1")
    suspend fun getVideoById(id: String): Video?

    @Query("SELECT * FROM videos WHERE isSaved = 1 ORDER BY timestamp DESC")
    fun getSavedVideosFlow(): Flow<List<Video>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVideo(video: Video)

    @Query("DELETE FROM videos WHERE id = :videoId")
    suspend fun deleteVideo(videoId: String)

    @Update
    suspend fun updateVideo(video: Video)

    // Comments
    @Query("SELECT * FROM comments WHERE videoId = :videoId ORDER BY isPinned DESC, timestamp DESC")
    fun getCommentsForVideoFlow(videoId: String): Flow<List<Comment>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComment(comment: Comment)

    @Update
    suspend fun updateComment(comment: Comment)

    // Followers
    @Query("SELECT EXISTS(SELECT 1 FROM followers WHERE userId = :userId AND followerUserId = :followerUserId)")
    fun isFollowingFlow(userId: String, followerUserId: String): Flow<Boolean>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFollower(follower: Follower)

    @Query("DELETE FROM followers WHERE userId = :userId AND followerUserId = :followerUserId")
    suspend fun removeFollower(userId: String, followerUserId: String)

    // Notifications
    @Query("SELECT * FROM notifications ORDER BY timestamp DESC")
    fun getAllNotificationsFlow(): Flow<List<Notification>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: Notification)

    @Query("UPDATE notifications SET isRead = 1")
    suspend fun markAllNotificationsRead()

    // Watch History
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWatchHistory(watchHistory: WatchHistory)

    @Query("SELECT * FROM watch_history WHERE userId = :userId ORDER BY timestamp DESC")
    fun getWatchHistoryFlow(userId: String): Flow<List<WatchHistory>>

    // Reports
    @Query("SELECT * FROM reports ORDER BY timestamp DESC")
    fun getAllReportsFlow(): Flow<List<Report>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReport(report: Report)

    @Update
    suspend fun updateReport(report: Report)
}
