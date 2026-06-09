package com.zjyc.cqs.domain.model

data class Match(
    val id: String,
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

data class Team(
    val id: String,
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

data class Player(
    val id: String,
    val name: String,
    val teamId: String,
    val teamName: String,
    val avatarUrl: String,
    val jerseyNumber: Int = 0,
    val project: String = "",
    val totalPoints: Int = 0
)

data class Venue(
    val id: String,
    val name: String,
    val address: String,
    val lat: Double,
    val lng: Double,
    val capacity: Int,
    val todayMatchCount: Int = 0
)

data class Notification(
    val id: String,
    val title: String,
    val content: String,
    val isRead: Boolean = false,
    val createdAt: Long,
    val matchId: String? = null
)

data class RankItem(
    val rank: Int,
    val id: String,
    val name: String,
    val logoUrl: String,
    val points: Int,
    val change: Int = 0,
    val subtitle: String = ""   // 团体榜: "8胜2平0负 进22球", 个人榜: "球队名"
)

data class Post(
    val id: String,
    val userId: String,
    val userName: String,
    val userAvatar: String,
    val title: String,
    val content: String,
    val images: List<String> = emptyList(),
    val likes: Int = 0,
    val comments: Int = 0,
    val createdAt: Long
)

data class Comment(
    val id: String,
    val postId: String,
    val userId: String,
    val userName: String,
    val userAvatar: String,
    val content: String,
    val createdAt: Long
)

data class Prediction(
    val id: String,
    val matchId: String,
    val userId: String,
    val homeScore: Int,
    val awayScore: Int,
    val isCorrect: Boolean = false,
    val points: Int = 0
)

data class FanEvent(
    val id: String,
    val title: String,
    val description: String,
    val location: String,
    val startTime: Long,
    val participants: Int,
    val coverUrl: String = ""
)

data class TicketSeat(val seatNo: String, val isSold: Boolean, val price: Double)

data class Order(
    val id: String,
    val matchId: String,
    val seatNo: String,
    val price: Double,
    val status: String,
    val createdAt: Long,
    val qrCode: String = ""
)

data class UserProfile(
    val id: String,
    val nickname: String,
    val phone: String,
    val avatarUrl: String,
    val unit: String = "",
    val points: Int = 0
)

data class Banner(val id: String, val imageUrl: String, val link: String)
data class Announcement(val id: String, val title: String, val content: String, val createdAt: Long)
