package com.zjyc.cqs.core.di

import com.zjyc.cqs.data.repository.*
import com.zjyc.cqs.domain.repository.*
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds @Singleton abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository
    @Binds @Singleton abstract fun bindMatchRepository(impl: MatchRepositoryImpl): MatchRepository
    @Binds @Singleton abstract fun bindTeamRepository(impl: TeamRepositoryImpl): TeamRepository
    @Binds @Singleton abstract fun bindPlayerRepository(impl: PlayerRepositoryImpl): PlayerRepository
    @Binds @Singleton abstract fun bindVenueRepository(impl: VenueRepositoryImpl): VenueRepository
    @Binds @Singleton abstract fun bindNotificationRepository(impl: NotificationRepositoryImpl): NotificationRepository
    @Binds @Singleton abstract fun bindFavoriteRepository(impl: FavoriteRepositoryImpl): FavoriteRepository
    @Binds @Singleton abstract fun bindRankRepository(impl: RankRepositoryImpl): RankRepository
    @Binds @Singleton abstract fun bindCommunityRepository(impl: CommunityRepositoryImpl): CommunityRepository
    @Binds @Singleton abstract fun bindTicketRepository(impl: TicketRepositoryImpl): TicketRepository
    @Binds @Singleton abstract fun bindProfileRepository(impl: ProfileRepositoryImpl): ProfileRepository
    @Binds @Singleton abstract fun bindHomeRepository(impl: HomeRepositoryImpl): HomeRepository
}
