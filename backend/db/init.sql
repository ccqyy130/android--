CREATE DATABASE IF NOT EXISTS wuyuecup CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE wuyuecup;

CREATE TABLE IF NOT EXISTS users (
  id VARCHAR(36) PRIMARY KEY,
  phone VARCHAR(20) UNIQUE NOT NULL,
  account VARCHAR(50) UNIQUE,
  password VARCHAR(100),
  nickname VARCHAR(50) DEFAULT '用户',
  avatar_url VARCHAR(255) DEFAULT '',
  unit VARCHAR(100) DEFAULT '',
  role ENUM('player','referee','audience') DEFAULT 'audience',
  points INT DEFAULT 0,
  created_at BIGINT NOT NULL
);

CREATE TABLE IF NOT EXISTS teams (
  id VARCHAR(36) PRIMARY KEY,
  name VARCHAR(100) NOT NULL,
  logo_url VARCHAR(255) DEFAULT '',
  group_name VARCHAR(50) DEFAULT '',
  points INT DEFAULT 0,
  found_year INT DEFAULT 0
);

CREATE TABLE IF NOT EXISTS players (
  id VARCHAR(36) PRIMARY KEY,
  name VARCHAR(50) NOT NULL,
  team_id VARCHAR(36),
  team_name VARCHAR(100) DEFAULT '',
  avatar_url VARCHAR(255) DEFAULT '',
  jersey_number INT DEFAULT 0,
  project VARCHAR(50) DEFAULT '',
  total_points INT DEFAULT 0
);

CREATE TABLE IF NOT EXISTS venues (
  id VARCHAR(36) PRIMARY KEY,
  name VARCHAR(100) NOT NULL,
  address VARCHAR(255) DEFAULT '',
  lat DOUBLE DEFAULT 0,
  lng DOUBLE DEFAULT 0,
  capacity INT DEFAULT 0
);

CREATE TABLE IF NOT EXISTS matches (
  id VARCHAR(36) PRIMARY KEY,
  home_team_id VARCHAR(36),
  away_team_id VARCHAR(36),
  home_team_name VARCHAR(100) DEFAULT '',
  away_team_name VARCHAR(100) DEFAULT '',
  home_team_logo VARCHAR(255) DEFAULT '',
  away_team_logo VARCHAR(255) DEFAULT '',
  venue_id VARCHAR(36),
  venue_name VARCHAR(100) DEFAULT '',
  start_time BIGINT NOT NULL,
  status ENUM('pending','ongoing','finished') DEFAULT 'pending',
  home_score INT DEFAULT 0,
  away_score INT DEFAULT 0,
  group_name VARCHAR(50) DEFAULT '',
  project_name VARCHAR(50) DEFAULT ''
);

CREATE TABLE IF NOT EXISTS match_seats (
  id VARCHAR(36) PRIMARY KEY,
  match_id VARCHAR(36) NOT NULL,
  seat_no VARCHAR(20) NOT NULL,
  is_sold TINYINT(1) DEFAULT 0,
  price DOUBLE DEFAULT 0,
  UNIQUE KEY uk_match_seat (match_id, seat_no)
);

CREATE TABLE IF NOT EXISTS notifications (
  id VARCHAR(36) PRIMARY KEY,
  user_id VARCHAR(36) NOT NULL,
  title VARCHAR(200) NOT NULL,
  content TEXT,
  is_read TINYINT(1) DEFAULT 0,
  created_at BIGINT NOT NULL,
  match_id VARCHAR(36)
);

CREATE TABLE IF NOT EXISTS favorite_matches (
  match_id VARCHAR(36) NOT NULL,
  user_id VARCHAR(36) NOT NULL,
  saved_at BIGINT NOT NULL,
  PRIMARY KEY (match_id, user_id)
);

CREATE TABLE IF NOT EXISTS ticket_orders (
  id VARCHAR(36) PRIMARY KEY,
  user_id VARCHAR(36) NOT NULL,
  match_id VARCHAR(36) NOT NULL,
  seat_no VARCHAR(50) NOT NULL,
  price DOUBLE DEFAULT 0,
  status ENUM('pending','paid','entered','finished') DEFAULT 'pending',
  created_at BIGINT NOT NULL,
  qr_code VARCHAR(255) DEFAULT ''
);

CREATE TABLE IF NOT EXISTS posts (
  id VARCHAR(36) PRIMARY KEY,
  user_id VARCHAR(36) NOT NULL,
  user_name VARCHAR(50) DEFAULT '',
  user_avatar VARCHAR(255) DEFAULT '',
  title VARCHAR(200) NOT NULL,
  content TEXT,
  images TEXT DEFAULT '',
  likes INT DEFAULT 0,
  comments INT DEFAULT 0,
  created_at BIGINT NOT NULL
);

CREATE TABLE IF NOT EXISTS post_likes (
  post_id VARCHAR(36) NOT NULL,
  user_id VARCHAR(36) NOT NULL,
  PRIMARY KEY (post_id, user_id)
);

CREATE TABLE IF NOT EXISTS comments (
  id VARCHAR(36) PRIMARY KEY,
  post_id VARCHAR(36) NOT NULL,
  user_id VARCHAR(36) NOT NULL,
  user_name VARCHAR(50) DEFAULT '',
  user_avatar VARCHAR(255) DEFAULT '',
  content TEXT NOT NULL,
  created_at BIGINT NOT NULL
);

CREATE TABLE IF NOT EXISTS predictions (
  id VARCHAR(36) PRIMARY KEY,
  match_id VARCHAR(36) NOT NULL,
  user_id VARCHAR(36) NOT NULL,
  home_score INT DEFAULT 0,
  away_score INT DEFAULT 0,
  is_correct TINYINT(1) DEFAULT 0,
  points INT DEFAULT 0,
  UNIQUE KEY uk_prediction (match_id, user_id)
);

CREATE TABLE IF NOT EXISTS fan_events (
  id VARCHAR(36) PRIMARY KEY,
  title VARCHAR(200) NOT NULL,
  description TEXT,
  location VARCHAR(255) DEFAULT '',
  start_time BIGINT NOT NULL,
  participants INT DEFAULT 0,
  cover_url VARCHAR(255) DEFAULT ''
);

CREATE TABLE IF NOT EXISTS fan_event_joins (
  event_id VARCHAR(36) NOT NULL,
  user_id VARCHAR(36) NOT NULL,
  PRIMARY KEY (event_id, user_id)
);

CREATE TABLE IF NOT EXISTS banners (
  id VARCHAR(36) PRIMARY KEY,
  image_url VARCHAR(255) NOT NULL,
  link VARCHAR(255) DEFAULT ''
);

CREATE TABLE IF NOT EXISTS announcements (
  id VARCHAR(36) PRIMARY KEY,
  title VARCHAR(200) NOT NULL,
  content TEXT,
  created_at BIGINT NOT NULL
);

-- 种子数据
INSERT IGNORE INTO teams VALUES
  ('t1','浙大队','',  '甲组',10,2020),
  ('t2','杭师大队','','甲组',8, 2019),
  ('t3','浙工大队','','乙组',6, 2021),
  ('t4','宁大队','',  '乙组',4, 2022);

INSERT IGNORE INTO venues VALUES
  ('v1','紫金港体育场','杭州市西湖区余杭塘路866号',30.308888,120.086944,5000),
  ('v2','黄龙体育中心','杭州市西湖区曙光路122号',30.259722,120.130556,55000),
  ('v3','滨江体育场','杭州市滨江区滨盛路1号',30.208333,120.211111,3000);

INSERT IGNORE INTO players VALUES
  ('p1','张三','t1','浙大队','',10,'足球',50),
  ('p2','李四','t1','浙大队','',7,'足球',40),
  ('p3','王五','t2','杭师大队','',9,'足球',35);

INSERT IGNORE INTO matches VALUES
  ('m1','t1','t2','浙大队','杭师大队','','','v1','紫金港体育场',
   UNIX_TIMESTAMP(DATE_ADD(NOW(), INTERVAL 1 DAY))*1000,'pending',0,0,'甲组','足球'),
  ('m2','t3','t4','浙工大队','宁大队','','','v2','黄龙体育中心',
   UNIX_TIMESTAMP(DATE_ADD(NOW(), INTERVAL 2 DAY))*1000,'pending',0,0,'乙组','足球'),
  ('m3','t1','t3','浙大队','浙工大队','','','v3','滨江体育场',
   UNIX_TIMESTAMP(DATE_ADD(NOW(), INTERVAL -1 DAY))*1000,'finished',2,1,'甲组','足球');

INSERT IGNORE INTO match_seats (id,match_id,seat_no,is_sold,price) VALUES
  ('s1','m1','A1',0,50),('s2','m1','A2',0,50),('s3','m1','A3',1,50),
  ('s4','m1','B1',0,80),('s5','m1','B2',0,80),('s6','m1','B3',1,80),
  ('s7','m2','A1',0,50),('s8','m2','A2',0,50),('s9','m2','B1',1,80);

INSERT IGNORE INTO banners VALUES
  ('b1','https://picsum.photos/800/300?random=1',''),
  ('b2','https://picsum.photos/800/300?random=2',''),
  ('b3','https://picsum.photos/800/300?random=3','');

INSERT IGNORE INTO announcements VALUES
  ('a1','吴越杯开幕式通知','欢迎参加2026年吴越杯赛事！',UNIX_TIMESTAMP(NOW())*1000),
  ('a2','赛程安排公告','本届赛事共设足球、篮球等多个项目。',UNIX_TIMESTAMP(NOW())*1000),
  ('a3','观赛须知','请提前30分钟入场，保持秩序。',UNIX_TIMESTAMP(NOW())*1000);

INSERT IGNORE INTO fan_events VALUES
  ('fe1','球迷见面会','与球员面对面交流','杭州市西湖区',
   UNIX_TIMESTAMP(DATE_ADD(NOW(), INTERVAL 3 DAY))*1000,0,'https://picsum.photos/400/200?random=10'),
  ('fe2','赛后庆功宴','共同庆祝胜利','杭州市滨江区',
   UNIX_TIMESTAMP(DATE_ADD(NOW(), INTERVAL 5 DAY))*1000,0,'https://picsum.photos/400/200?random=11');
