package com.zjyc.cqs.core.database.dao

import androidx.paging.PagingSource
import androidx.room.*
import com.zjyc.cqs.core.database.entity.*
import kotlinx.coroutines.flow.Flow

@Dao
interface MatchDao {
    @Query("SELECT * FROM match_table ORDER BY CASE status WHEN 'pending' THEN 0 WHEN 'ongoing' THEN 1 ELSE 2 END ASC, startTime ASC")
    fun getAll(): Flow<List<MatchEntity>>

    @Query("SELECT COUNT(*) FROM match_table")
    fun count(): Flow<Int>

    @Query("SELECT * FROM match_table WHERE id = :id")
    suspend fun getById(id: String): MatchEntity?

    @Query("SELECT * FROM match_table WHERE homeTeamName LIKE '%' || :q || '%' OR awayTeamName LIKE '%' || :q || '%'")
    fun search(q: String): Flow<List<MatchEntity>>

    @Upsert
    suspend fun upsertAll(matches: List<MatchEntity>)

    @Query("DELETE FROM match_table")
    suspend fun deleteAll()
}

@Dao
interface TeamDao {
    @Query("SELECT * FROM team_table ORDER BY points DESC")
    fun getAll(): Flow<List<TeamEntity>>

    @Query("SELECT * FROM team_table WHERE id = :id")
    suspend fun getById(id: String): TeamEntity?

    @Upsert
    suspend fun upsertAll(teams: List<TeamEntity>)
}

@Dao
interface PlayerDao {
    @Query("SELECT * FROM player_table WHERE teamId = :teamId")
    fun getByTeam(teamId: String): Flow<List<PlayerEntity>>

    @Query("SELECT * FROM player_table ORDER BY totalPoints DESC")
    fun getAll(): Flow<List<PlayerEntity>>

    @Upsert
    suspend fun upsertAll(players: List<PlayerEntity>)
}

@Dao
interface NotificationDao {
    @Query("SELECT * FROM notification_table ORDER BY createdAt DESC")
    fun pagingSource(): PagingSource<Int, NotificationEntity>

    @Query("SELECT COUNT(*) FROM notification_table WHERE isRead = 0")
    fun unreadCount(): Flow<Int>

    @Query("UPDATE notification_table SET isRead = 1")
    suspend fun markAllRead()

    @Query("DELETE FROM notification_table WHERE id = :id")
    suspend fun delete(id: String)

    @Upsert
    suspend fun upsertAll(notifications: List<NotificationEntity>)
}

@Dao
interface FavoriteMatchDao {
    @Query("SELECT * FROM favorite_match_table WHERE userId = :userId")
    fun getByUser(userId: String): Flow<List<FavoriteMatchEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM favorite_match_table WHERE matchId = :matchId AND userId = :userId)")
    fun isFavorite(matchId: String, userId: String): Flow<Boolean>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: FavoriteMatchEntity)

    @Query("DELETE FROM favorite_match_table WHERE matchId = :matchId AND userId = :userId")
    suspend fun delete(matchId: String, userId: String)
}

@Dao
interface TicketOrderDao {
    @Query("SELECT * FROM ticket_order_table ORDER BY createdAt DESC")
    fun getAll(): Flow<List<TicketOrderEntity>>

    @Upsert
    suspend fun upsert(order: TicketOrderEntity)
}

@Dao
interface PostDao {
    @Query("SELECT * FROM post_table ORDER BY createdAt DESC")
    fun pagingSource(): PagingSource<Int, PostEntity>

    @Upsert
    suspend fun upsertAll(posts: List<PostEntity>)
}

@Dao
interface CommentDao {
    @Query("SELECT * FROM comment_table WHERE postId = :postId ORDER BY createdAt ASC")
    fun getByPost(postId: String): Flow<List<CommentEntity>>

    @Upsert
    suspend fun upsertAll(comments: List<CommentEntity>)
}

@Dao
interface PredictionDao {
    @Query("SELECT * FROM prediction_table WHERE userId = :userId")
    fun getByUser(userId: String): Flow<List<PredictionEntity>>

    @Upsert
    suspend fun upsert(prediction: PredictionEntity)
}

@Dao
interface UserDao {
    @Query("SELECT * FROM user_table WHERE phone = :phone")
    suspend fun getByPhone(phone: String): UserEntity?

    @Query("SELECT * FROM user_table WHERE id = :id")
    suspend fun getById(id: String): UserEntity?

    @Upsert
    suspend fun upsert(user: UserEntity)

    @Query("UPDATE user_table SET nickname=:nickname, unit=:unit WHERE id=:id")
    suspend fun updateProfile(id: String, nickname: String, unit: String)

    @Query("UPDATE user_table SET avatarUrl=:url WHERE id=:id")
    suspend fun updateAvatar(id: String, url: String)
}

@Dao
interface VenueDao {
    @Query("SELECT * FROM venue_table")
    fun getAll(): Flow<List<VenueEntity>>

    @Upsert
    suspend fun upsertAll(venues: List<VenueEntity>)
}

@Dao
interface MatchSeatDao {
    @Query("SELECT * FROM match_seat_table WHERE matchId = :matchId")
    fun getByMatch(matchId: String): Flow<List<MatchSeatEntity>>

    @Query("SELECT COUNT(*) FROM match_seat_table WHERE matchId = :matchId AND isSold = 0")
    fun remainingCount(matchId: String): Flow<Int>

    @Query("UPDATE match_seat_table SET isSold = 1 WHERE matchId = :matchId AND seatNo IN (:seatNos)")
    suspend fun markSold(matchId: String, seatNos: List<String>)

    @Upsert
    suspend fun upsertAll(seats: List<MatchSeatEntity>)
}

@Dao
interface BannerDao {
    @Query("SELECT * FROM banner_table")
    fun observeAll(): Flow<List<BannerEntity>>

    @Upsert
    suspend fun upsertAll(banners: List<BannerEntity>)
}

@Dao
interface AnnouncementDao {
    @Query("SELECT * FROM announcement_table ORDER BY createdAt DESC LIMIT 5")
    fun observeLatest(): Flow<List<AnnouncementEntity>>

    @Upsert
    suspend fun upsertAll(items: List<AnnouncementEntity>)
}

@Dao
interface FanEventDao {
    @Query("SELECT * FROM fan_event_table ORDER BY startTime ASC")
    fun pagingSource(): PagingSource<Int, FanEventEntity>

    @Query("SELECT * FROM fan_event_table WHERE id = :id")
    suspend fun getById(id: String): FanEventEntity?

    @Query("SELECT EXISTS(SELECT 1 FROM fan_event_join_table WHERE eventId=:eventId AND userId=:userId)")
    suspend fun isJoined(eventId: String, userId: String): Boolean

    @Query("UPDATE fan_event_table SET participants = participants + 1 WHERE id = :eventId")
    suspend fun incrementParticipants(eventId: String)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertJoin(join: FanEventJoinEntity)

    @Upsert
    suspend fun upsertAll(events: List<FanEventEntity>)
}

@Dao
interface PostLikeDao {
    @Query("SELECT EXISTS(SELECT 1 FROM post_like_table WHERE postId=:postId AND userId=:userId)")
    suspend fun isLiked(postId: String, userId: String): Boolean

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(like: PostLikeEntity)

    @Query("DELETE FROM post_like_table WHERE postId=:postId AND userId=:userId")
    suspend fun delete(postId: String, userId: String)
}

@Dao
interface SessionDao {
    @Query("SELECT * FROM session_table WHERE `key` = 'current'")
    suspend fun getCurrent(): SessionEntity?

    @Upsert
    suspend fun save(session: SessionEntity)

    @Query("DELETE FROM session_table")
    suspend fun clear()
}
