# 吴越杯赛事服务平台 — Vibe Coding 提示词

> 使用方式：将「主提示词」作为 System Prompt 粘贴给 AI 编码助手，再按需使用各「模块提示词」逐模块生成代码。

---

## 主提示词（每次对话开始时使用）

```
你是一名资深 Android 工程师，正在开发「吴越杯赛事服务平台」Android 应用。

技术栈（严格遵守，不得替换）：
- Kotlin 1.9，协程 + Flow，禁止使用 RxJava
- MVVM + Clean Architecture，单 Activity + Navigation Component
- Hilt 依赖注入
- Retrofit 2.9 + OkHttp 4.12 + Gson
- Room 2.6，EncryptedSharedPreferences
- Coil 2.5 加载图片
- Paging 3 分页
- 高德地图 SDK
- WorkManager 2.9
- ViewBinding + Material Design 3，支持深色模式

分包规范：
- feature/{模块名}/ui/、viewmodel/、di/
- data/remote/、data/local/、data/repository/
- domain/model/、domain/repository/、domain/usecase/
- core/network/、core/database/、core/datastore/、core/util/

代码规范：
1. ViewModel 只暴露 StateFlow<UiState>，不持有 View 引用
2. Repository 接口定义在 domain 层，实现在 data 层
3. 所有网络请求在 Repository 层捕获异常，返回 Result<T>
4. 布局命名：activity_*.xml / fragment_*.xml / item_*.xml
5. 主色深蓝 #0D1B4B，金色 #C9A84C
6. 只生成完成功能所必需的代码，不添加多余注释和 TODO

每次生成前先列出将要创建/修改的文件清单，再逐文件输出完整内容。
```

---

## M1 — 项目基础架构

```
基于主提示词，完成项目基础架构搭建，生成以下文件的完整代码：

1. app/build.gradle
   - 所有依赖（Hilt、Room、Retrofit、Coil、Navigation、Paging3、WorkManager、高德地图、ZXing、security-crypto）
   - BuildConfig.BASE_URL（debug="https://dev-api.wuyuecup.com/"，release="https://api.wuyuecup.com/"）
   - viewBinding true，buildConfig true

2. core/network/
   - ApiResponse<T>：data class，字段 code/message/data
   - Result<T>：sealed class，Success/Error/Loading
   - AppException：sealed class，子类 NetworkException/AuthException/BusinessException
   - AuthInterceptor：从 TokenDataStore 读 token，注入 Authorization Header
   - TokenAuthenticator：401 时刷新 token 并重试
   - NetworkModule（Hilt）：提供 OkHttpClient、Retrofit、ApiService

3. core/database/
   - 5个 Entity：MatchEntity、TeamEntity、PlayerEntity、NotificationEntity、FavoriteMatchEntity（字段参考需求文档）
   - 5个 DAO 接口（含 Flow 查询方法）
   - AppDatabase（version=1，含所有 DAO）
   - DatabaseModule（Hilt）

4. core/datastore/TokenDataStore
   - 基于 EncryptedSharedPreferences
   - saveToken(token)、getToken(): String?、clearToken()

5. MyApplication：@HiltAndroidApp，初始化高德地图 SDK（AMapLocationClient.updatePrivacyShow/updatePrivacyAgree）
```

---

## M2 — 主题化登录/注册

```
基于主提示词，实现 feature/auth/ 模块，生成完整代码：

SplashActivity（activity_splash.xml）：
- 全屏深蓝背景，金色矢量 Logo 居中
- Logo 执行 scaleX/scaleY 0.5→1.0 + alpha 0→1 动画，时长 800ms
- 动画结束后延迟 500ms，检查 TokenDataStore.getToken()：
  有效 → MainActivity，无效 → LoginActivity
  （token 有效性判断：非空即视为有效，实际项目可加 JWT 过期检查）

LoginActivity + nav_auth.xml（Navigation Graph）：
- 容器 Activity，FragmentContainerView，管理 LoginFragment 和 RegisterFragment

LoginFragment（fragment_login.xml）：
- 吴越杯 Logo（ImageView，顶部居中）+ 标题「吴越杯赛事平台」
- TabLayout：手机号登录 / 账号密码登录
- 手机号登录 Tab：
  - TextInputLayout 手机号输入框
  - TextInputLayout 验证码输入框 + 「获取验证码」Button（右侧）
  - 验证码倒计时：viewModelScope 中用 flow { repeat(60) { emit(60-it); delay(1000) } } 实现
- 账号密码 Tab：
  - TextInputLayout 账号输入框
  - TextInputLayout 密码输入框（endIconMode="password_toggle"）
- 「登录」MaterialButton（加载时显示 CircularProgressIndicator，禁用按钮）
- 底部「新用户注册 →」跳转 RegisterFragment

RegisterFragment（fragment_register.xml）：
- 手机号、验证码、密码、确认密码输入框
- RadioGroup 角色选择：选手 / 裁判 / 观众
- 「注册」按钮

LoginViewModel：
- uiState: StateFlow<LoginUiState>（isLoading, error, navigateTo: NavTarget?）
- fun login(phone, code) / fun loginWithPassword(account, password)
- fun sendSmsCode(phone)：启动倒计时 Flow，更新 countdownSeconds: StateFlow<Int>
- fun register(phone, code, password, role)

domain/usecase/：LoginUseCase、SendSmsCodeUseCase、RegisterUseCase
domain/repository/AuthRepository 接口
data/repository/AuthRepositoryImpl（网络请求 + Token 保存）
data/remote/AuthApiService（login、sendCode、register、refreshToken 接口）
```

---

## M3 — 主框架 & 首页

```
基于主提示词，实现 MainActivity 和 feature/home/ 模块：

MainActivity（activity_main.xml）：
- BottomNavigationView（5 Tab：首页/赛程/地图/排行榜/我的，图标用 Material Icons）
- FragmentContainerView（Navigation Component）
- 观察 MessageViewModel.unreadCount: StateFlow<Int>，更新消息 Tab 角标
  （通过 navigationView.getOrCreateBadge(R.id.nav_message).number = count）

nav_main.xml：5个 Fragment 的 Navigation Graph

HomeFragment（fragment_home.xml，NestedScrollView 包裹）：
- ViewPager2 Banner（高度 180dp，圆角 12dp）
  - BannerAdapter：加载网络图片（Coil），点击回调
  - DotsIndicator（第三方库 com.tbuonomo:dotsindicator:5.0）
  - Handler 每 3s 自动切换页面，onPause 停止，onResume 恢复
- 倒计时卡片（CardView，深蓝背景）：
  - 4个 TextView 分别显示天/时/分/秒
  - viewModelScope 中每秒计算 targetTime - System.currentTimeMillis() 并更新
- 「最新公告」标题 + RecyclerView（LinearLayoutManager，5条，禁止滚动）
  - item_announcement.xml：标题 + 时间 + 右箭头
- GridLayout 2×2 快捷入口（赛程/地图/报名/排行榜，图标+文字，点击导航）

HomeViewModel：
- uiState: StateFlow<HomeUiState>（banners, announcements, countdownMillis）
- init 中启动倒计时（目标时间写死为赛事开幕时间，可配置）
- 加载 Banner 和公告（网络请求，失败静默处理）
```

---

## M4 — 赛程列表 & 赛事详情

```
基于主提示词，实现 feature/schedule/ 模块：

ScheduleFragment（fragment_schedule.xml）：
- 顶部 SearchView（圆角背景，hint="搜索队伍或选手"）
- HorizontalScrollView 包裹 ChipGroup（日期/项目/组别 FilterChip）
- SwipeRefreshLayout 包裹 RecyclerView
- MatchAdapter（ListAdapter<Match, MatchViewHolder>，DiffUtil）
- item_match.xml：
  - 左：主队队徽（Coil 圆角加载）+ 队名
  - 中：比分或时间（进行中显示比分，其他显示开始时间）+ 状态 Chip
  - 右：客队队名 + 队徽
  - 状态颜色：未开始=灰，进行中=绿（带 alpha 呼吸动画），已结束=蓝

ScheduleViewModel：
- uiState: StateFlow<ScheduleUiState>
- searchQuery: MutableStateFlow<String>，debounce(300ms) 后触发搜索
- selectedDate/Project/Group: MutableStateFlow，combine 后触发筛选
- pagingData: Flow<PagingData<Match>>（Paging3，MatchPagingSource）

MatchDetailActivity（activity_match_detail.xml）：
- CollapsingToolbarLayout（背景渐变，主队色调）
- 比分区：主队队徽(80dp) + 大号比分(48sp，Tabular Nums) + 客队队徽
- 状态 TextView（进行中/已结束/未开始）
- 纵向时间线 RecyclerView（item_timeline.xml：事件图标+描述+时间）
- 两个 CardView：裁判信息、场馆信息
- FAB 收藏（已收藏用金色实心星，未收藏用描边星，切换时 ScaleAnimation）

MatchDetailViewModel：
- uiState: StateFlow<MatchDetailUiState>
- WebSocket 管理：
  - connectWebSocket(matchId)：OkHttp WebSocket，onMessage 解析比分更新 uiState
  - 断线重连：onFailure 中延迟 3s 重试，最多5次
  - onCleared() 中关闭 WebSocket
- toggleFavorite()：写入 Room + 调度 WorkManager 提醒
```

---

## M5 — 赛场地图

```
基于主提示词，实现 feature/map/ 模块：

MapFragment（fragment_map.xml）：
- 全屏 TextureMapView（高德地图）
- 右下角定位 FAB（FloatingActionButton）
- 底部 BottomSheetBehavior（默认 COLLAPSED，peek 高度 120dp）
  - 场馆列表 RecyclerView（item_venue_list.xml：场馆名+距离+今日赛程数）

MapViewModel：
- venues: StateFlow<List<Venue>>（从 Room + 网络加载）
- currentLocation: StateFlow<LatLng?>
- venuesSortedByDistance: StateFlow<List<VenueWithDistance>>（combine venues + currentLocation）
- startLocation()：AMapLocationClient 单次定位，成功后更新 currentLocation
- Haversine 距离计算（扩展函数）

地图交互（在 Fragment 中实现）：
- 遍历 venues 添加自定义 Marker（BitmapDescriptorFactory 从 VectorDrawable 生成）
- setOnMarkerClickListener：弹出 VenueBottomSheetDialog
  - 内容：场馆名、地址、容纳人数、今日赛程数、「导航到此」Button
  - 导航：先尝试调起高德地图 App（Intent），失败则调起百度地图，再失败用 geo: URI

权限：在 onViewCreated 中用 ActivityResultContracts.RequestPermission 申请 ACCESS_FINE_LOCATION
```

---

## M6 — 排行榜

```
基于主提示词，实现 feature/rank/ 模块：

RankFragment（fragment_rank.xml）：
- 顶部 Spinner（项目筛选，数据从 ViewModel 加载）
- TabLayout（团体榜 / 个人榜）+ ViewPager2
- TeamRankFragment 和 PlayerRankFragment 共用同一布局逻辑

RankListFragment（fragment_rank_list.xml）：
- 前三名独立布局（layout_rank_top3.xml）：
  - 三个 CardView 高度递减（第1名最高），金/银/铜渐变背景
  - 奖杯 ImageView（gold_cup/silver_cup/bronze_cup drawable）
  - 队徽/头像 + 名称 + 积分
- 第4名起 RecyclerView（item_rank.xml：排名数字+头像+名称+积分+变化箭头）
- 积分变化动画：DiffUtil 检测变化，ValueAnimator(oldScore, newScore, 500ms) 更新 TextView

RankViewModel：
- uiState: StateFlow<RankUiState>（teamRanks, playerRanks, selectedProject, isLoading）
- 每10s 轮询刷新（viewModelScope + flow + delay(10_000)）
- 切换项目时列表 alpha 动画在 Fragment 中处理（animate().alpha(0).withEndAction{ load; animate().alpha(1) }）
```

---

## M7 — 消息通知

```
基于主提示词，实现 feature/message/ 模块和 WorkManager 通知：

MatchReminderWorker：
- 输入参数：matchId(String)、matchTitle(String)、startTimeMillis(Long)
- doWork()：构建 NotificationCompat，点击 PendingIntent 跳转 MatchDetailActivity
- 通知渠道 ID：MATCH_REMINDER_CHANNEL，在 MyApplication 中创建

调度（在 MatchDetailViewModel.toggleFavorite() 中）：
val delay = startTimeMillis - 30 * 60 * 1000 - System.currentTimeMillis()
if (delay > 0) {
    val request = OneTimeWorkRequestBuilder<MatchReminderWorker>()
        .setInitialDelay(delay, TimeUnit.MILLISECONDS)
        .setInputData(workDataOf("matchId" to id, "matchTitle" to title, "startTimeMillis" to startTimeMillis))
        .addTag("reminder_$matchId")
        .build()
    WorkManager.getInstance(context).enqueueUniqueWork("reminder_$matchId", ExistingWorkPolicy.REPLACE, request)
}

MessageActivity（activity_message.xml）：
- Toolbar（标题「消息」+ 右侧「全部已读」TextButton）
- RecyclerView + MessageAdapter（ListAdapter）
- item_message.xml：左侧未读红点（View，isVisible = !isRead）+ 标题+摘要+时间 + 右箭头
- ItemTouchHelper 左滑删除（红色背景 + 垃圾桶图标，onSwiped 调用 ViewModel.delete）
- 进入时调用 viewModel.markAllRead()

MessageViewModel：
- messages: Flow<PagingData<Notification>>（Paging3 from Room）
- unreadCount: StateFlow<Int>（Room Flow 实时查询 count where isRead=false）
- markAllRead()、deleteMessage(id)
```

---

## M8 — 个人中心 & 观赛预约/票务

```
基于主提示词，实现 feature/profile/ 和 feature/ticket/ 模块：

ProfileFragment（fragment_profile.xml）：
- 顶部用户卡片（深蓝渐变背景）：圆形头像 + 昵称 + 积分
- 头像点击：BottomSheetDialog 选「拍照」/「从相册选择」
  - 拍照：ActivityResultContracts.TakePicture
  - 相册：ActivityResultContracts.PickVisualMedia
  - 裁剪：UCrop.of(source, dest).withAspectRatio(1f,1f).start(requireActivity())
  - 裁剪结果：Multipart 上传，成功后 Coil 刷新头像
- 菜单列表（RecyclerView 或 LinearLayout）：
  我的收藏 / 观赛预约 / 消息通知 / 设置 / 退出登录
- 退出登录：AlertDialog 确认 → TokenDataStore.clearToken() + AppDatabase.clearAllTables() → LoginActivity（清除返回栈）

TicketActivity（activity_ticket.xml）：
- 步骤指示器（自定义 View 或 LinearLayout 模拟：3个圆点+连线，当前步骤高亮）
- ViewPager2（禁止手动滑动，由按钮控制）管理3个步骤 Fragment：

Step1Fragment（fragment_ticket_step1.xml）：
- 赛程列表 RecyclerView（可预约场次）
- 选择场次后进入下一步

Step2Fragment（fragment_ticket_step2.xml）：
- 3D座位图（GridLayout 模拟，已售座位灰显）
- 点击选择座位，最多选4个
- 剩余票数 TextView（红色，票数=0时显示「已售罄」）
- 票数轮询：viewModelScope 中 flow { while(true) { emit(fetchRemaining()); delay(10_000) } }

Step3Fragment（fragment_ticket_step3.xml）：
- 订单确认卡片：场次信息、座位号、票价、合计金额
- 支付方式选择：微信/支付宝
- 「确认支付」Button（支付成功后生成电子票）

Step4Fragment（fragment_ticket_step4.xml）：
- 成功图标（绿色对勾动画）
- 订单编号 TextView
- ZXing 生成二维码：BarcodeEncoder().encodeBitmap(orderId, BarcodeFormat.QR_CODE, 400, 400)
- ImageView 显示二维码（入场凭证）
- 「保存到相册」Button（MediaStore 写入）

TicketViewModel：
- uiState: StateFlow<TicketUiState>（currentStep, selectedMatch, selectedSeats, orderId, isLoading）
- submitOrder()：提交订单，调用支付接口，成功后生成二维码
```

---

## M9 — 社区互动

```
基于主提示词，实现 feature/community/ 模块：

CommunityFragment（fragment_community.xml）：
- TabLayout + ViewPager2：讨论区 / 赛事预测 / 球迷圈子

ForumFragment（fragment_forum.xml）：
- RecyclerView + PostAdapter（ListAdapter）
- item_post.xml：用户头像+昵称+时间 + 标题+内容预览 + 图片缩略图 + 点赞数+评论数
- 下拉刷新，Paging3 分页
- 右上角「发帖」FAB 跳转 PostCreateActivity

PostDetailActivity（activity_post_detail.xml）：
- 帖子详情：标题 + 内容 + 图片 + 作者信息 + 发布时间
- 评论列表 RecyclerView（嵌套滚动）
- 底部评论输入框 + 发送按钮
- 点赞按钮（带动画效果）

PredictionFragment（fragment_prediction.xml）：
- 即将开始的比赛列表
- item_prediction.xml：双方队徽+队名 + 比分输入框（两个EditText） + 「提交预测」Button
- 已预测比赛显示预测结果和是否正确
- 预测成功获得积分奖励

FanCircleFragment（fragment_fan_circle.xml）：
- 球迷活动列表 RecyclerView
- item_event.xml：活动封面图 + 标题 + 时间+地点 + 参与人数
- 点击进入 EventDetailActivity

EventDetailActivity（activity_event_detail.xml）：
- 活动封面图（大图）
- 活动标题、时间、地点、描述
- 参与按钮（显示已参与人数）
- 参与名单列表

CommunityViewModel：
- posts: Flow<PagingData<Post>>（讨论区帖子）
- predictions: StateFlow<List<Prediction>>（用户预测记录）
- events: Flow<PagingData<FanEvent>>（球迷活动）
- createPost(title, content, images)：发布帖子
- submitPrediction(matchId, homeScore, awayScore)：提交预测
- joinEvent(eventId)：报名参与活动
```

---

## 通用附加规范（每次生成时追加）

```
额外要求：
- 所有 suspend 调用在 viewModelScope.launch { } 中执行
- 错误处理：catch 块将 exception.message 写入 uiState.error，UI 用 Snackbar 展示
- 网络请求统一在 withContext(Dispatchers.IO) 中执行
- Fragment 中用 viewLifecycleOwner.lifecycleScope.launch { repeatOnLifecycle(STARTED) { collect } } 消费 Flow
- 所有 RecyclerView 必须使用 ListAdapter + DiffUtil.ItemCallback
- 图片加载统一用 imageView.load(url) { crossfade(true); placeholder(R.drawable.placeholder) }
- 不要生成 TODO、FIXME 注释，不要生成示例数据的 hardcode（用参数传入）
```
