package com.zjyc.cqs.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.zjyc.cqs.core.database.dao.*
import com.zjyc.cqs.core.database.entity.*

@Database(
    entities = [
        MatchEntity::class, TeamEntity::class, PlayerEntity::class,
        NotificationEntity::class, FavoriteMatchEntity::class,
        TicketOrderEntity::class, PostEntity::class, CommentEntity::class,
        PredictionEntity::class, UserEntity::class, VenueEntity::class,
        MatchSeatEntity::class, BannerEntity::class, AnnouncementEntity::class,
        FanEventEntity::class, FanEventJoinEntity::class,
        PostLikeEntity::class, SessionEntity::class
    ],
    version = 5,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun matchDao(): MatchDao
    abstract fun teamDao(): TeamDao
    abstract fun playerDao(): PlayerDao
    abstract fun notificationDao(): NotificationDao
    abstract fun favoriteMatchDao(): FavoriteMatchDao
    abstract fun ticketOrderDao(): TicketOrderDao
    abstract fun postDao(): PostDao
    abstract fun commentDao(): CommentDao
    abstract fun predictionDao(): PredictionDao
    abstract fun userDao(): UserDao
    abstract fun venueDao(): VenueDao
    abstract fun matchSeatDao(): MatchSeatDao
    abstract fun bannerDao(): BannerDao
    abstract fun announcementDao(): AnnouncementDao
    abstract fun fanEventDao(): FanEventDao
    abstract fun postLikeDao(): PostLikeDao
    abstract fun sessionDao(): SessionDao
}
