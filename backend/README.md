# 吴越杯后端服务

Node.js + Express + MySQL

## 快速启动

### 1. 安装依赖
```bash
cd backend
npm install
```

### 2. 初始化数据库
```bash
mysql -u root -p < db/init.sql
```

### 3. 配置环境变量
编辑 `.env`，修改数据库密码：
```
DB_PASSWORD=你的MySQL密码
```

### 4. 启动服务
```bash
npm run dev   # 开发模式（热重载）
npm start     # 生产模式
```

服务运行在 `http://localhost:3000`

---

## Android 端配置

在 `app/build.gradle` 的 debug buildType 中，BASE_URL 已设为 `https://dev-api.wuyuecup.com/`。

本地开发时，将 Android 模拟器的 BASE_URL 改为 `http://10.0.2.2:3000/`（模拟器访问宿主机），真机改为宿主机局域网 IP，例如 `http://192.168.1.x:3000/`。

---

## API 一览

| 模块 | 路径 |
|------|------|
| 认证 | POST /auth/login, /auth/login/password, /auth/register, /auth/sms, /auth/refresh |
| 首页 | GET /home/banners, /home/announcements |
| 赛程 | GET /matches, /matches/:id, /matches/:id/seats, /matches/:id/remaining |
| 球队 | GET /teams, /teams/:id |
| 球员 | GET /players, /players/:id |
| 场馆 | GET /venues |
| 通知 | GET /notifications, POST /notifications/read-all |
| 排行榜 | GET /rank/teams, /rank/players |
| 社区 | GET/POST /posts, POST /posts/:id/like, GET/POST /posts/:id/comments |
| 预测 | GET/POST /predictions |
| 球迷活动 | GET /fan-events, /fan-events/:id, POST /fan-events/:id/join |
| 订单 | GET/POST /orders |
| 个人中心 | GET/PUT /profile, POST /profile/avatar |
| WebSocket | ws://localhost:3000/ws/match/:matchId |
| 管理（比分） | POST /admin/:id/score |

## 开发说明

- **短信验证码**：开发模式下，验证码 `123456` 万能通过，真实验证码打印在控制台
- **JWT Token**：有效期 7 天，`Authorization: Bearer <token>` 请求头
- **文件上传**：头像上传到 `uploads/` 目录，通过 `/uploads/<filename>` 访问
- **WebSocket 比分推送**：调用 `POST /admin/:matchId/score` 触发广播
