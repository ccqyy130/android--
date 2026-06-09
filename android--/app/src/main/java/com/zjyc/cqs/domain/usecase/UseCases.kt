package com.zjyc.cqs.domain.usecase

import com.zjyc.cqs.core.network.Result
import com.zjyc.cqs.domain.repository.*
import javax.inject.Inject

class LoginUseCase @Inject constructor(private val repo: AuthRepository) {
    suspend operator fun invoke(phone: String, code: String) = repo.login(phone, code)
}

class LoginWithPasswordUseCase @Inject constructor(private val repo: AuthRepository) {
    suspend operator fun invoke(account: String, password: String) = repo.loginWithPassword(account, password)
}

class SendSmsCodeUseCase @Inject constructor(private val repo: AuthRepository) {
    suspend operator fun invoke(phone: String) = repo.sendSmsCode(phone)
}

class RegisterUseCase @Inject constructor(private val repo: AuthRepository) {
    suspend operator fun invoke(phone: String, code: String, password: String, role: String) =
        repo.register(phone, code, password, role)
}

class GetMatchesUseCase @Inject constructor(private val repo: MatchRepository) {
    operator fun invoke(date: String? = null, project: String? = null, group: String? = null, q: String? = null) =
        repo.getMatches(date, project, group, q)
}

class GetMatchUseCase @Inject constructor(private val repo: MatchRepository) {
    suspend operator fun invoke(id: String) = repo.getMatch(id)
}

class GetVenuesUseCase @Inject constructor(private val repo: VenueRepository) {
    suspend operator fun invoke() = repo.getVenues()
}

class GetTeamRankUseCase @Inject constructor(private val repo: RankRepository) {
    suspend operator fun invoke(project: String? = null) = repo.getTeamRank(project)
}

class GetPlayerRankUseCase @Inject constructor(private val repo: RankRepository) {
    suspend operator fun invoke(project: String? = null) = repo.getPlayerRank(project)
}

class ToggleFavoriteUseCase @Inject constructor(private val repo: FavoriteRepository) {
    suspend operator fun invoke(matchId: String, userId: String) = repo.toggleFavorite(matchId, userId)
}

class GetProfileUseCase @Inject constructor(private val repo: ProfileRepository) {
    suspend operator fun invoke() = repo.getProfile()
}

class UpdateProfileUseCase @Inject constructor(private val repo: ProfileRepository) {
    suspend operator fun invoke(nickname: String, unit: String) = repo.updateProfile(nickname, unit)
}

class GetHomeDataUseCase @Inject constructor(private val repo: HomeRepository) {
    fun getBanners() = repo.getBanners()
    fun getAnnouncements() = repo.getAnnouncements()
}
