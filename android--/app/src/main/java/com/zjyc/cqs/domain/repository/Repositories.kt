package com.zjyc.cqs.domain.repository

import androidx.paging.PagingData
import com.zjyc.cqs.core.network.Result
import com.zjyc.cqs.domain.model.*
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    suspend fun login(phone: String, code: String): Result<String>
    suspend fun loginWithPassword(account: String, password: String): Result<String>
    suspend fun register(phone: String, code: String, password: String, role: String): Result<String>
    suspend fun sendSmsCode(phone: String): Result<Unit>
    suspend fun refreshToken(): Result<String>
}

interface MatchRepository {
    fun getMatches(date: String? = null, project: String? = null, group: String? = null, q: String? = null): Flow<PagingData<Match>>
    suspend fun getMatch(id: String): Result<Match>
    fun observeMatches(): Flow<List<Match>>
}

interface TeamRepository {
    fun getTeams(): Flow<List<Team>>
    suspend fun getTeam(id: String): Result<Team>
}

interface PlayerRepository {
    fun getPlayers(teamId: String? = null): Flow<List<Player>>
    suspend fun getPlayer(id: String): Result<Player>
}

interface VenueRepository {
    suspend fun getVenues(): Result<List<Venue>>
}

interface NotificationRepository {
    fun getNotifications(): Flow<PagingData<Notification>>
    fun unreadCount(): Flow<Int>
    suspend fun markAllRead(): Result<Unit>
    suspend fun deleteNotification(id: String)
    suspend fun addNotification(title: String, content: String, matchId: String? = null)
}

interface FavoriteRepository {
    fun getFavorites(userId: String): Flow<List<String>>
    fun isFavorite(matchId: String, userId: String): Flow<Boolean>
    suspend fun toggleFavorite(matchId: String, userId: String)
}

interface RankRepository {
    suspend fun getTeamRank(project: String? = null): Result<List<RankItem>>
    suspend fun getPlayerRank(project: String? = null): Result<List<RankItem>>
}

interface CommunityRepository {
    fun getPosts(): Flow<PagingData<Post>>
    suspend fun getPost(id: String): Result<Post>
    suspend fun createPost(title: String, content: String, images: String): Result<Post>
    suspend fun likePost(id: String): Result<Unit>
    fun getComments(postId: String): Flow<List<Comment>>
    suspend fun addComment(postId: String, content: String): Result<Comment>
    fun getPredictions(): Flow<List<Prediction>>
    suspend fun submitPrediction(matchId: String, homeScore: Int, awayScore: Int): Result<Prediction>
    fun getFanEvents(): Flow<PagingData<FanEvent>>
    suspend fun getFanEvent(id: String): Result<FanEvent>
    suspend fun joinEvent(id: String): Result<Unit>
}

interface TicketRepository {
    suspend fun getSeats(matchId: String): Result<List<TicketSeat>>
    suspend fun getRemainingTickets(matchId: String): Result<Int>
    suspend fun createOrder(matchId: String, seatNos: List<String>, payMethod: String): Result<Order>
    fun getOrders(): Flow<List<Order>>
}

interface ProfileRepository {
    suspend fun getProfile(): Result<UserProfile>
    suspend fun updateProfile(nickname: String, unit: String): Result<UserProfile>
    suspend fun uploadAvatar(part: okhttp3.MultipartBody.Part): Result<String>
}

interface HomeRepository {
    fun getBanners(): Flow<List<Banner>>
    fun getAnnouncements(): Flow<List<Announcement>>
}
