package com.zjyc.cqs.core.di

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.zjyc.cqs.core.database.AppDatabase
import com.zjyc.cqs.core.database.entity.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase {
        var db: AppDatabase? = null
        return Room.databaseBuilder(context, AppDatabase::class.java, "wuyuecup.db")
            .fallbackToDestructiveMigration()
            .addCallback(object : RoomDatabase.Callback() {
                override fun onCreate(database: SupportSQLiteDatabase) {
                    super.onCreate(database)
                    CoroutineScope(Dispatchers.IO).launch { seedDatabase(db!!) }
                }
            })
            .build()
            .also { db = it }
    }

    private suspend fun seedDatabase(db: AppDatabase) {
        // ── 场馆 ──────────────────────────────────────────────────────────────
        db.venueDao().upsertAll(listOf(
            VenueEntity("v_nb",  "奉化体育中心体育场",   "宁波市奉化区",       29.8826, 121.4088, 20000),
            VenueEntity("v_hz",  "浙江省黄龙体育中心",   "杭州市西湖区曙光路", 30.2597, 120.1306, 55000),
            VenueEntity("v_jh",  "金华市体育中心",       "金华市婺城区",       29.0886, 119.6478, 15000),
            VenueEntity("v_wz",  "温州奥体中心",         "温州市龙湾区",       27.9386, 120.6720, 30000),
            VenueEntity("v_huz", "湖州体育中心",         "湖州市吴兴区",       30.8720, 120.0933, 10000),
            VenueEntity("v_jx",  "嘉兴体育中心",         "嘉兴市南湖区",       30.7490, 120.7555, 12000),
            VenueEntity("v_tz",  "台州市体育中心",       "台州市椒江区",       28.6564, 121.4208, 18000),
            VenueEntity("v_zs",  "舟山体育中心",         "舟山市定海区",       30.0016, 122.1066,  8000),
            VenueEntity("v_qz",  "衢州体育场",           "衢州市柯城区",       28.9335, 118.8735,  8000),
            VenueEntity("v_sx",  "绍兴体育中心",         "绍兴市越城区",       30.0000, 120.5833, 15000),
            VenueEntity("v_ls",  "丽水体育中心",         "丽水市莲都区",       28.4550, 119.9228,  8000)
        ))

        // ── 球队（含完整积分赛数据）──────────────────────────────────────
        db.teamDao().upsertAll(listOf(
            TeamEntity("t_nb",  "宁波队", "", "积分赛", 26, 2020, 10, 8, 2, 0, 22,  7),
            TeamEntity("t_hz",  "杭州队", "", "积分赛", 22, 2020, 10, 7, 1, 2, 18, 10),
            TeamEntity("t_jh",  "金华队", "", "积分赛", 20, 2020, 10, 6, 2, 2, 23,  6),
            TeamEntity("t_wz",  "温州队", "", "积分赛", 18, 2020, 10, 5, 3, 2, 15,  8),
            TeamEntity("t_huz", "湖州队", "", "积分赛", 15, 2020, 10, 4, 3, 3, 11, 10),
            TeamEntity("t_jx",  "嘉兴队", "", "积分赛", 15, 2020, 10, 4, 3, 3, 10, 11),
            TeamEntity("t_tz",  "台州队", "", "积分赛", 14, 2020, 10, 4, 2, 4, 14, 13),
            TeamEntity("t_zs",  "舟山队", "", "积分赛",  8, 2020, 10, 2, 2, 6,  8, 20),
            TeamEntity("t_qz",  "衢州队", "", "积分赛",  7, 2020, 10, 2, 1, 7,  9, 18),
            TeamEntity("t_sx",  "绍兴队", "", "积分赛",  4, 2020, 10, 1, 1, 8,  9, 22),
            TeamEntity("t_ls",  "丽水队", "", "积分赛",  3, 2020, 10, 1, 0, 9,  7, 21)
        ))

        // ── 射手榜 ────────────────────────────────────────────────────────────
        db.playerDao().upsertAll(listOf(
            PlayerEntity("p1", "郑泽龙", "t_jh", "金华队", "", 9,  "足球", 6),
            PlayerEntity("p2", "金忆杭", "t_hz", "杭州队", "", 10, "足球", 5),
            PlayerEntity("p3", "吴昊一", "t_hz", "杭州队", "", 7,  "足球", 5),
            PlayerEntity("p4", "王琦",   "t_nb", "宁波队", "", 11, "足球", 4),
            PlayerEntity("p5", "潘昊",   "t_nb", "宁波队", "", 8,  "足球", 3)
        ))

        // ── 赛程：积分赛第一轮 + 收官战 + 完整淘汰赛 ─────────────────────────
        // 时间戳辅助 (ms)
        fun ts(month: Int, day: Int, hour: Int, min: Int): Long {
            val cal = java.util.Calendar.getInstance().apply {
                set(2026, month - 1, day, hour, min, 0); set(java.util.Calendar.MILLISECOND, 0)
            }
            return cal.timeInMillis
        }

        db.matchDao().upsertAll(listOf(
            // ── 积分赛第一轮（4月6日）─────────────────────────────────────────
            MatchEntity("m_r1_1","t_jx","t_qz","嘉兴队","衢州队","","","v_jx","嘉兴体育中心",
                ts(4,6,15,0),"finished",1,0,"积分赛","足球"),
            MatchEntity("m_r1_2","t_huz","t_hz","湖州队","杭州队","","","v_huz","湖州体育中心",
                ts(4,6,19,30),"finished",0,2,"积分赛","足球"),
            MatchEntity("m_r1_3","t_sx","t_nb","绍兴队","宁波队","","","v_sx","绍兴体育中心",
                ts(4,6,19,30),"finished",0,3,"积分赛","足球"),
            MatchEntity("m_r1_4","t_ls","t_wz","丽水队","温州队","","","v_ls","丽水体育中心",
                ts(4,6,19,30),"finished",0,1,"积分赛","足球"),
            MatchEntity("m_r1_5","t_jh","t_zs","金华队","舟山队","","","v_jh","金华市体育中心",
                ts(4,6,19,30),"finished",3,0,"积分赛","足球"),

            // ── 积分赛收官战（5月24日）─────────────────────────────────────────
            MatchEntity("m_r11_1","t_jh","t_ls","金华队","丽水队","","","v_jh","金华市体育中心",
                ts(5,24,19,30),"finished",2,1,"积分赛","足球"),
            MatchEntity("m_r11_2","t_nb","t_qz","宁波队","衢州队","","","v_nb","奉化体育中心体育场",
                ts(5,24,19,30),"finished",1,1,"积分赛","足球"),
            MatchEntity("m_r11_3","t_tz","t_sx","台州队","绍兴队","","","v_tz","台州市体育中心",
                ts(5,24,19,30),"finished",2,3,"积分赛","足球"),
            MatchEntity("m_r11_4","t_wz","t_jx","温州队","嘉兴队","","","v_wz","温州奥体中心",
                ts(5,24,19,30),"finished",1,0,"积分赛","足球"),
            MatchEntity("m_r11_5","t_zs","t_huz","舟山队","湖州队","","","v_zs","舟山体育中心",
                ts(5,24,19,30),"finished",1,1,"积分赛","足球"),

            // ── 四分之一决赛（5月30-31日）────────────────────────────────────
            MatchEntity("m_qf1","t_nb","t_zs","宁波队","舟山队","","","v_nb","奉化体育中心体育场",
                ts(5,30,19,30),"finished",6,0,"淘汰赛·四分之一决赛","足球"),
            MatchEntity("m_qf2","t_wz","t_huz","温州队","湖州队","","","v_wz","温州奥体中心",
                ts(5,30,19,30),"finished",3,0,"淘汰赛·四分之一决赛","足球"),
            MatchEntity("m_qf3","t_hz","t_tz","杭州队","台州队","","","v_hz","浙江省黄龙体育中心",
                ts(5,31,19,30),"finished",0,1,"淘汰赛·四分之一决赛","足球"),
            MatchEntity("m_qf4","t_jh","t_jx","金华队","嘉兴队","","","v_jh","金华市体育中心",
                ts(5,31,19,30),"finished",2,1,"淘汰赛·四分之一决赛","足球"),

            // ── 半决赛（6月4-5日）────────────────────────────────────────────
            MatchEntity("m_sf1","t_nb","t_wz","宁波队","温州队","","","v_nb","奉化体育中心体育场",
                ts(6,4,19,30),"ongoing",0,0,"淘汰赛·半决赛","足球"),
            MatchEntity("m_sf2","t_jh","t_tz","金华队","台州队","","","v_jh","金华市体育中心",
                ts(6,5,19,30),"pending",0,0,"淘汰赛·半决赛","足球"),

            // ── 决赛（6月11日）──────────────────────────────────────────────
            MatchEntity("m_f1","","","半决赛胜者1","半决赛胜者2","","","v_hz","浙江省黄龙体育中心",
                ts(6,11,19,30),"pending",0,0,"淘汰赛·决赛","足球")
        ))

        // ── 座位（仅未开始场次可购票）────────────────────────────────────────
        val seatRows = listOf("A","B","C","D")
        val seatNums = (1..10).map { it.toString() }
        val sfSeats = seatRows.flatMap { row -> seatNums.map { num ->
            MatchSeatEntity("m_sf2", "$row$num", false, if (row <= "B") 80.0 else 120.0)
        }}
        val fSeats = seatRows.flatMap { row -> seatNums.map { num ->
            MatchSeatEntity("m_f1", "$row$num", false, if (row <= "B") 150.0 else 200.0)
        }}
        db.matchSeatDao().upsertAll(sfSeats + fSeats)

        // ── Banner & 公告 ─────────────────────────────────────────────────────
        val now = System.currentTimeMillis()
        db.bannerDao().upsertAll(listOf(
            BannerEntity("b1","android.resource://com.zjyc.cqs/drawable/banner_1",""),
            BannerEntity("b2","android.resource://com.zjyc.cqs/drawable/banner_2",""),
            BannerEntity("b3","android.resource://com.zjyc.cqs/drawable/banner_3","")
        ))
        db.announcementDao().upsertAll(listOf(
            AnnouncementEntity("a1","今晚半决赛：宁波 vs 温州",
                "6月4日19:30 奉化体育中心体育场，宁波队主场迎战温州队。", now),
            AnnouncementEntity("a2","明晚半决赛：金华 vs 台州",
                "6月5日19:30 金华市体育中心，金华队主场迎战台州队。", now - 3_600_000),
            AnnouncementEntity("a3","决赛将于6月11日在黄龙体育中心举行",
                "冠军归属届时揭晓，欢迎球迷届时前往观赛。", now - 7_200_000)
        ))
        db.fanEventDao().upsertAll(listOf(
            FanEventEntity("fe1","宁波半决赛助威团","一起为宁波队加油！","奉化体育中心体育场",
                System.currentTimeMillis() + 3_600_000, 0, "https://picsum.photos/400/200?random=10"),
            FanEventEntity("fe2","决赛球迷见面会","与球员面对面交流","浙江省黄龙体育中心",
                System.currentTimeMillis() + 7 * 86_400_000L, 0, "https://picsum.photos/400/200?random=11")
        ))
    }

    @Provides fun provideMatchDao(db: AppDatabase)        = db.matchDao()
    @Provides fun provideTeamDao(db: AppDatabase)         = db.teamDao()
    @Provides fun providePlayerDao(db: AppDatabase)       = db.playerDao()
    @Provides fun provideNotificationDao(db: AppDatabase) = db.notificationDao()
    @Provides fun provideFavoriteMatchDao(db: AppDatabase)= db.favoriteMatchDao()
    @Provides fun provideTicketOrderDao(db: AppDatabase)  = db.ticketOrderDao()
    @Provides fun providePostDao(db: AppDatabase)         = db.postDao()
    @Provides fun provideCommentDao(db: AppDatabase)      = db.commentDao()
    @Provides fun providePredictionDao(db: AppDatabase)   = db.predictionDao()
    @Provides fun provideUserDao(db: AppDatabase)         = db.userDao()
    @Provides fun provideVenueDao(db: AppDatabase)        = db.venueDao()
    @Provides fun provideMatchSeatDao(db: AppDatabase)    = db.matchSeatDao()
    @Provides fun provideBannerDao(db: AppDatabase)       = db.bannerDao()
    @Provides fun provideAnnouncementDao(db: AppDatabase) = db.announcementDao()
    @Provides fun provideFanEventDao(db: AppDatabase)     = db.fanEventDao()
    @Provides fun providePostLikeDao(db: AppDatabase)     = db.postLikeDao()
    @Provides fun provideSessionDao(db: AppDatabase)      = db.sessionDao()
}
