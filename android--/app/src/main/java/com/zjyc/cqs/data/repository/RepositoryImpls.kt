package com.zjyc.cqs.data.repository

import androidx.paging.*
import com.zjyc.cqs.core.database.dao.*
import com.zjyc.cqs.core.database.entity.*
import com.zjyc.cqs.core.network.*
import com.zjyc.cqs.domain.model.*
import com.zjyc.cqs.domain.repository.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.withContext
import java.util.UUID
import javax.inject.Inject

// ── Mappers ──────────────────────────────────────────────────────────────────
fun MatchEntity.toModel()       = Match(id, homeTeamId, awayTeamId, homeTeamName, awayTeamName, homeTeamLogo, awayTeamLogo, venueId, venueName, startTime, status, homeScore, awayScore, groupName, projectName)
fun TeamEntity.toModel() = Team(id, name, logoUrl, groupName, points, foundYear, played, wins, draws, losses, goalsFor, goalsAgainst)
fun PlayerEntity.toModel()      = Player(id, name, teamId, teamName, avatarUrl, jerseyNumber, project, totalPoints)
fun VenueEntity.toModel()       = Venue(id, name, address, lat, lng, capacity)
fun NotificationEntity.toModel()= Notification(id, title, content, isRead, createdAt, matchId)
fun PostEntity.toModel()        = Post(id, userId, userName, userAvatar, title, content, images.split(",").filter { it.isNotEmpty() }, likes, comments, createdAt)
fun CommentEntity.toModel()     = Comment(id, postId, userId, userName, userAvatar, content, createdAt)
fun PredictionEntity.toModel()  = Prediction(id, matchId, userId, homeScore, awayScore, isCorrect, points)
fun FanEventEntity.toModel()    = FanEvent(id, title, description, location, startTime, participants, coverUrl)
fun MatchSeatEntity.toModel()   = TicketSeat(seatNo, isSold, price)
fun TicketOrderEntity.toModel() = Order(id, matchId, seatNo, price, status, createdAt, qrCode)
fun BannerEntity.toModel()      = Banner(id, imageUrl, link)
fun AnnouncementEntity.toModel()= Announcement(id, title, content, createdAt)
fun UserEntity.toProfile()      = UserProfile(id, nickname, phone, avatarUrl, unit, points)

// ── Auth ──────────────────────────────────────────────────────────────────────
class AuthRepositoryImpl @Inject constructor(
    private val userDao: UserDao,
    private val sessionDao: SessionDao
) : AuthRepository {
    override suspend fun login(phone: String, code: String): Result<String> = withContext(Dispatchers.IO) {
        // 开发模式：验证码 123456 万能通过
        if (code != "123456") return@withContext Result.Error(BusinessException(400, "验证码错误（请输入 123456）"))
        var user = userDao.getByPhone(phone)
        if (user == null) {
            user = UserEntity(UUID.randomUUID().toString(), phone, nickname = "用户${phone.takeLast(4)}")
            userDao.upsert(user)
        }
        sessionDao.save(SessionEntity(userId = user.id))
        Result.Success(user.id)
    }

    override suspend fun loginWithPassword(account: String, password: String): Result<String> = withContext(Dispatchers.IO) {
        val user = userDao.getByPhone(account) ?: return@withContext Result.Error(AuthException("账号不存在"))
        if (user.password.isNotEmpty() && user.password != password)
            return@withContext Result.Error(AuthException("密码错误"))
        sessionDao.save(SessionEntity(userId = user.id))
        Result.Success(user.id)
    }

    override suspend fun register(phone: String, code: String, password: String, role: String): Result<String> = withContext(Dispatchers.IO) {
        if (code != "123456") return@withContext Result.Error(BusinessException(400, "验证码错误（请输入 123456）"))
        val existing = userDao.getByPhone(phone)
        if (existing != null) return@withContext Result.Error(BusinessException(409, "手机号已注册"))
        val user = UserEntity(UUID.randomUUID().toString(), phone, password, "用户${phone.takeLast(4)}", role = role)
        userDao.upsert(user)
        sessionDao.save(SessionEntity(userId = user.id))
        Result.Success(user.id)
    }

    override suspend fun sendSmsCode(phone: String): Result<Unit> = Result.Success(Unit) // 本地模式无需真实短信
    override suspend fun refreshToken(): Result<String> = withContext(Dispatchers.IO) {
        val session = sessionDao.getCurrent()
        if (session != null) Result.Success(session.userId) else Result.Error(AuthException("未登录"))
    }
}

// ── Match ──────────────────────────────────────────────────────────────────────
class MatchRepositoryImpl @Inject constructor(private val matchDao: MatchDao) : MatchRepository {
    override fun getMatches(date: String?, project: String?, group: String?, q: String?) =
        Pager(PagingConfig(pageSize = 20)) { LocalMatchPagingSource(matchDao, project, group, q) }.flow

    override suspend fun getMatch(id: String) = withContext(Dispatchers.IO) {
        val e = matchDao.getById(id)
        if (e != null) Result.Success(e.toModel()) else Result.Error(NetworkException("比赛不存在"))
    }

    override fun observeMatches() = matchDao.getAll().map { it.map { e -> e.toModel() } }
}

class LocalMatchPagingSource(
    private val matchDao: MatchDao,
    private val project: String?,
    private val group: String?,
    private val q: String?
) : PagingSource<Int, Match>() {
    override fun getRefreshKey(state: PagingState<Int, Match>) = null
    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Match> {
        return try {
            // 一次性从 Room 加载，本地不分页
            val all = matchDao.getAll().first()
            var filtered = all
            if (!project.isNullOrBlank()) filtered = filtered.filter { it.projectName == project }
            if (!group.isNullOrBlank()) filtered = filtered.filter { it.groupName == group }
            if (!q.isNullOrBlank()) filtered = filtered.filter { it.homeTeamName.contains(q) || it.awayTeamName.contains(q) }
            LoadResult.Page(filtered.map { it.toModel() }, null, null)
        } catch (e: Exception) { LoadResult.Error(e) }
    }
}

// ── Team ──────────────────────────────────────────────────────────────────────
class TeamRepositoryImpl @Inject constructor(private val teamDao: TeamDao) : TeamRepository {
    override fun getTeams() = teamDao.getAll().map { it.map { e -> e.toModel() } }
    override suspend fun getTeam(id: String) = withContext(Dispatchers.IO) {
        val e = teamDao.getById(id)
        if (e != null) Result.Success(e.toModel()) else Result.Error(NetworkException("球队不存在"))
    }
}

// ── Player ────────────────────────────────────────────────────────────────────
class PlayerRepositoryImpl @Inject constructor(private val playerDao: PlayerDao) : PlayerRepository {
    override fun getPlayers(teamId: String?) =
        if (teamId != null) playerDao.getByTeam(teamId).map { it.map { e -> e.toModel() } }
        else playerDao.getAll().map { it.map { e -> e.toModel() } }

    override suspend fun getPlayer(id: String) = withContext(Dispatchers.IO) {
        val all = playerDao.getAll().first()
        val e = all.firstOrNull { it.id == id }
        if (e != null) Result.Success(e.toModel()) else Result.Error(NetworkException("球员不存在"))
    }
}

// ── Venue ─────────────────────────────────────────────────────────────────────
class VenueRepositoryImpl @Inject constructor(private val venueDao: VenueDao) : VenueRepository {
    override suspend fun getVenues() = withContext(Dispatchers.IO) {
        Result.Success(venueDao.getAll().first().map { it.toModel() })
    }
}

// ── Notification ──────────────────────────────────────────────────────────────
class NotificationRepositoryImpl @Inject constructor(
    private val notificationDao: NotificationDao
) : NotificationRepository {
    override fun getNotifications() = Pager(PagingConfig(pageSize = 20)) {
        notificationDao.pagingSource()
    }.flow.map { it.map { e -> e.toModel() } }

    override fun unreadCount() = notificationDao.unreadCount()
    override suspend fun markAllRead(): Result<Unit> { notificationDao.markAllRead(); return Result.Success(Unit) }
    override suspend fun deleteNotification(id: String) = notificationDao.delete(id)
    override suspend fun addNotification(title: String, content: String, matchId: String?) {
        notificationDao.upsertAll(
            listOf(
                NotificationEntity(
                    id = UUID.randomUUID().toString(),
                    title = title,
                    content = content,
                    createdAt = System.currentTimeMillis(),
                    matchId = matchId
                )
            )
        )
    }
}

// ── Favorite ──────────────────────────────────────────────────────────────────
class FavoriteRepositoryImpl @Inject constructor(
    private val favoriteMatchDao: FavoriteMatchDao,
    private val sessionDao: SessionDao
) : FavoriteRepository {
    private suspend fun userId() = sessionDao.getCurrent()?.userId ?: "guest"

    override fun getFavorites(userId: String) = favoriteMatchDao.getByUser(userId).map { it.map { e -> e.matchId } }
    override fun isFavorite(matchId: String, userId: String) = favoriteMatchDao.isFavorite(matchId, userId)
    override suspend fun toggleFavorite(matchId: String, userId: String) = withContext(Dispatchers.IO) {
        val uid = userId.ifBlank { this@FavoriteRepositoryImpl.userId() }
        val exists = favoriteMatchDao.isFavorite(matchId, uid).first()
        if (exists) favoriteMatchDao.delete(matchId, uid)
        else favoriteMatchDao.insert(FavoriteMatchEntity(matchId, uid))
    }
}

// ── Rank ──────────────────────────────────────────────────────────────────────
class RankRepositoryImpl @Inject constructor(
    private val teamDao: TeamDao,
    private val playerDao: PlayerDao
) : RankRepository {
    override suspend fun getTeamRank(project: String?) = withContext(Dispatchers.IO) {
        Result.Success(teamDao.getAll().first().mapIndexed { i, t ->
            val diff = t.goalsFor - t.goalsAgainst
            RankItem(i + 1, t.id, t.name, t.logoUrl, t.points,
                subtitle = "${t.wins}胜${t.draws}平${t.losses}负 ${t.goalsFor}进${t.goalsAgainst}失 净${if (diff >= 0) "+$diff" else "$diff"}")
        })
    }
    override suspend fun getPlayerRank(project: String?) = withContext(Dispatchers.IO) {
        var list = playerDao.getAll().first()
        if (!project.isNullOrBlank()) list = list.filter { it.project == project }
        Result.Success(list.mapIndexed { i, p ->
            RankItem(i + 1, p.id, p.name, p.avatarUrl, p.totalPoints, subtitle = p.teamName)
        })
    }
}

// ── Community ─────────────────────────────────────────────────────────────────
class CommunityRepositoryImpl @Inject constructor(
    private val postDao: PostDao,
    private val commentDao: CommentDao,
    private val predictionDao: PredictionDao,
    private val fanEventDao: FanEventDao,
    private val postLikeDao: PostLikeDao,
    private val sessionDao: SessionDao
) : CommunityRepository {
    private suspend fun userId() = sessionDao.getCurrent()?.userId ?: "guest"

    override fun getPosts() = Pager(PagingConfig(pageSize = 20)) { postDao.pagingSource() }.flow.map { it.map { e -> e.toModel() } }
    override suspend fun getPost(id: String) = withContext(Dispatchers.IO) {
        Result.Error(NetworkException("not supported")) as Result<Post>
    }
    override suspend fun createPost(title: String, content: String, images: String) = withContext(Dispatchers.IO) {
        val uid = userId()
        val post = PostEntity(UUID.randomUUID().toString(), uid, "我", "", title, content, images, 0, 0, System.currentTimeMillis())
        postDao.upsertAll(listOf(post))
        Result.Success(post.toModel())
    }
    override suspend fun likePost(id: String): Result<Unit> = withContext(Dispatchers.IO) {
        val uid = userId()
        if (postLikeDao.isLiked(id, uid)) postLikeDao.delete(id, uid)
        else postLikeDao.insert(PostLikeEntity(id, uid))
        Result.Success(Unit)
    }
    override fun getComments(postId: String) = commentDao.getByPost(postId).map { it.map { e -> e.toModel() } }
    override suspend fun addComment(postId: String, content: String) = withContext(Dispatchers.IO) {
        val uid = userId()
        val c = CommentEntity(UUID.randomUUID().toString(), postId, uid, "我", "", content, System.currentTimeMillis())
        commentDao.upsertAll(listOf(c))
        Result.Success(c.toModel())
    }
    override fun getPredictions() = predictionDao.getByUser("guest").map { it.map { e -> e.toModel() } }
    override suspend fun submitPrediction(matchId: String, homeScore: Int, awayScore: Int) = withContext(Dispatchers.IO) {
        val uid = userId()
        val p = PredictionEntity(UUID.randomUUID().toString(), matchId, uid, homeScore, awayScore)
        predictionDao.upsert(p)
        Result.Success(p.toModel())
    }
    override fun getFanEvents() = Pager(PagingConfig(pageSize = 20)) { fanEventDao.pagingSource() }.flow.map { it.map { e -> e.toModel() } }
    override suspend fun getFanEvent(id: String) = withContext(Dispatchers.IO) {
        val e = fanEventDao.getById(id)
        if (e != null) Result.Success(e.toModel()) else Result.Error(NetworkException("活动不存在"))
    }
    override suspend fun joinEvent(id: String): Result<Unit> = withContext(Dispatchers.IO) {
        val uid = userId()
        if (!fanEventDao.isJoined(id, uid)) {
            fanEventDao.insertJoin(FanEventJoinEntity(id, uid))
            fanEventDao.incrementParticipants(id)
        }
        Result.Success(Unit)
    }
}

// ── Ticket ────────────────────────────────────────────────────────────────────
class TicketRepositoryImpl @Inject constructor(
    private val matchSeatDao: MatchSeatDao,
    private val ticketOrderDao: TicketOrderDao,
    private val sessionDao: SessionDao
) : TicketRepository {
    override suspend fun getSeats(matchId: String) = withContext(Dispatchers.IO) {
        Result.Success(matchSeatDao.getByMatch(matchId).first().map { it.toModel() })
    }
    override suspend fun getRemainingTickets(matchId: String) = withContext(Dispatchers.IO) {
        Result.Success(matchSeatDao.remainingCount(matchId).first())
    }
    override suspend fun createOrder(matchId: String, seatNos: List<String>, payMethod: String) = withContext(Dispatchers.IO) {
        val uid = sessionDao.getCurrent()?.userId ?: "guest"
        val seats = matchSeatDao.getByMatch(matchId).first().filter { it.seatNo in seatNos }
        val total = seats.sumOf { it.price }
        matchSeatDao.markSold(matchId, seatNos)
        val order = TicketOrderEntity(UUID.randomUUID().toString(), matchId, seatNos.joinToString(","), total, "paid", System.currentTimeMillis())
        ticketOrderDao.upsert(order)
        Result.Success(order.toModel())
    }
    override fun getOrders() = ticketOrderDao.getAll().map { it.map { e -> e.toModel() } }
}

// ── Profile ───────────────────────────────────────────────────────────────────
class ProfileRepositoryImpl @Inject constructor(
    private val userDao: UserDao,
    private val sessionDao: SessionDao
) : ProfileRepository {
    private suspend fun uid() = sessionDao.getCurrent()?.userId ?: "guest"

    override suspend fun getProfile() = withContext(Dispatchers.IO) {
        val user = userDao.getById(uid())
        if (user != null) Result.Success(user.toProfile()) else Result.Error(AuthException("未登录"))
    }
    override suspend fun updateProfile(nickname: String, unit: String) = withContext(Dispatchers.IO) {
        val uid = uid()
        userDao.updateProfile(uid, nickname, unit)
        val user = userDao.getById(uid)!!
        Result.Success(user.toProfile())
    }
    override suspend fun uploadAvatar(part: okhttp3.MultipartBody.Part): Result<String> {
        // 本地模式：直接保存文件路径（UCrop 已裁剪到本地，直接存路径）
        return Result.Error(NetworkException("use local file path"))
    }
}

// ── Home ──────────────────────────────────────────────────────────────────────
class HomeRepositoryImpl @Inject constructor(
    private val bannerDao: BannerDao,
    private val announcementDao: AnnouncementDao
) : HomeRepository {
    override fun getBanners() = bannerDao.observeAll().map { it.map { e -> e.toModel() } }
    override fun getAnnouncements() = announcementDao.observeLatest().map { it.map { e -> e.toModel() } }
}
