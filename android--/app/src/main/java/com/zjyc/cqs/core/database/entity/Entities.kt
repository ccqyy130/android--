package com.zjyc.cqs.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "match_table")
data class MatchEntity(
    @PrimaryKey val id: String,
    val homeTeamId: String,
    val awayTeamId: String,
    val homeTeamName: String,
    val awayTeamName: String,
    val homeTeamLogo: String,
    val awayTeamLogo: String,
    val venueId: String,
    val venueName: String,
    val startTime: Long,
    val status: String,
    val homeScore: Int = 0,
    val awayScore: Int = 0,
    val groupName: String = "",
    val projectName: String = ""
)

@Entity(tableName = "team_table")
data class TeamEntity(
    @PrimaryKey val id: String,
    val name: String,
    val logoUrl: String,
    val groupName: String,
    val points: Int = 0,
    val foundYear: Int = 0,
    val played: Int = 0,
    val wins: Int = 0,
    val draws: Int = 0,
    val losses: Int = 0,
    val goalsFor: Int = 0,
    val goalsAgainst: Int = 0
)

@Entity(tableName = "player_table")
data class PlayerEntity(
    @PrimaryKey val id: String,
    val name: String,
    val teamId: String,
    val teamName: String,
    val avatarUrl: String,
    val jerseyNumber: Int = 0,
    val project: String = "",
    val totalPoints: Int = 0
)

@Entity(tableName = "notification_table")
data class NotificationEntity(
    @PrimaryKey val id: String,
    val title: String,
    val content: String,
    val isRead: Boolean = false,
    val createdAt: Long,
    val matchId: String? = null
)

@Entity(tableName = "favorite_match_table", primaryKeys = ["matchId", "userId"])
data class FavoriteMatchEntity(
    val matchId: String,
    val userId: String,
    val savedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "ticket_order_table")
data class TicketOrderEntity(
    @PrimaryKey val id: String,
    val matchId: String,
    val seatNo: String,
    val price: Double,
    val status: String,
    val createdAt: Long,
    val qrCode: String = ""
)

@Entity(tableName = "post_table")
data class PostEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val userName: String,
    val userAvatar: String,
    val title: String,
    val content: String,
    val images: String = "",
    val likes: Int = 0,
    val comments: Int = 0,
    val createdAt: Long
)

@Entity(tableName = "comment_table")
data class CommentEntity(
    @PrimaryKey val id: String,
    val postId: String,
    val userId: String,
    val userName: String,
    val userAvatar: String,
    val content: String,
    val createdAt: Long
)

@Entity(tableName = "prediction_table")
data class PredictionEntity(
    @PrimaryKey val id: String,
    val matchId: String,
    val userId: String,
    val homeScore: Int,
    val awayScore: Int,
    val isCorrect: Boolean = false,
    val points: Int = 0
)

@Entity(tableName = "user_table")
data class UserEntity(
    @PrimaryKey val id: String,
    val phone: String,
    val password: String = "",
    val nickname: String,
    val avatarUrl: String = "",
    val unit: String = "",
    val role: String = "audience",
    val points: Int = 0
)

@Entity(tableName = "venue_table")
data class VenueEntity(
    @PrimaryKey val id: String,
    val name: String,
    val address: String,
    val lat: Double,
    val lng: Double,
    val capacity: Int
)

@Entity(tableName = "match_seat_table", primaryKeys = ["matchId", "seatNo"])
data class MatchSeatEntity(
    val matchId: String,
    val seatNo: String,
    val isSold: Boolean = false,
    val price: Double
)

@Entity(tableName = "banner_table")
data class BannerEntity(
    @PrimaryKey val id: String,
    val imageUrl: String,
    val link: String = ""
)

@Entity(tableName = "announcement_table")
data class AnnouncementEntity(
    @PrimaryKey val id: String,
    val title: String,
    val content: String,
    val createdAt: Long
)

@Entity(tableName = "fan_event_table")
data class FanEventEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val location: String,
    val startTime: Long,
    val participants: Int = 0,
    val coverUrl: String = ""
)

@Entity(tableName = "fan_event_join_table", primaryKeys = ["eventId", "userId"])
data class FanEventJoinEntity(
    val eventId: String,
    val userId: String
)

@Entity(tableName = "post_like_table", primaryKeys = ["postId", "userId"])
data class PostLikeEntity(
    val postId: String,
    val userId: String
)

// 当前登录用户 (单行，id 固定为 "current")
@Entity(tableName = "session_table")
data class SessionEntity(
    @PrimaryKey val key: String = "current",
    val userId: String
)
