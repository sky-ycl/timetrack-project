# 每日打卡小程序 — 后端架构设计文档

**文档版本**：v1.1  
**创建日期**：2026-06-24  
**更新日期**：2026-06-24  
**技术栈**：Spring Boot 3 + MyBatis-Plus + Redis + Sa-Token + MinIO + MySQL

---

## 1. 项目结构

```
timetrack/
├── pom.xml                    # 父 POM（模块管理）
├── timetrack-app/             # 小程序 API（Spring Boot 启动模块）
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/ycl/timetrack/app/
│       │   ├── TimetrackAppApplication.java
│       │   └── controller/
│       │       ├── AuthController.java
│       │       ├── UserController.java
│       │       ├── GoalController.java
│       │       ├── CheckinController.java
│       │       └── PostController.java
│       └── resources/
│           └── application.yml
├── timetrack-admin/           # 后台管理 API（预留）
│   ├── pom.xml
│   └── src/main/java/com/ycl/timetrack/admin/
└── timetrack-service/         # 公共服务层
    ├── pom.xml
    └── src/main/java/com/ycl/timetrack/service/
        ├── entity/            # 数据库实体
        ├── mapper/            # MyBatis-Plus Mapper
        ├── service/           # 业务 Service 接口
        │   └── impl/          # Service 实现
        ├── dto/               # 数据传输对象
        ├── config/            # 配置类
        │   ├── MybatisPlusConfig.java
        │   ├── RedisConfig.java
        │   ├── SaTokenConfig.java
        │   └── MinioConfig.java
        ├── common/            # 公共类
        │   ├── Result.java    # 统一响应
        │   ├── BaseEntity.java
        │   └── ErrorCode.java
        ├── exception/         # 异常类
        │   └── BusinessException.java
        └── utils/             # 工具类
            ├── MinioUtils.java
            └── EmailUtils.java
```

## 2. 模块依赖关系

```
timetrack-app ──依赖──> timetrack-service
timetrack-admin ──依赖──> timetrack-service（预留）
```

- `timetrack-service`：Entity、Mapper、Service、配置、工具类
- `timetrack-app`：Controller（API 入口）、application.yml
- `timetrack-admin`：预留，暂不实现

## 3. 技术栈

| 组件 | 选型 | 版本 | 用途 |
|------|------|------|------|
| 框架 | Spring Boot | 3.x | Web 框架 |
| ORM | MyBatis-Plus | 3.5.x | 数据库操作 |
| 认证 | Sa-Token | 1.38.x | 登录认证、会话管理 |
| 缓存 | Redis | 7.x | 验证码存储、会话缓存 |
| 对象存储 | MinIO | 最新 | 图片/视频存储 |
| 数据库 | MySQL | 8.x | 持久化存储 |
| Java | JDK | 21 | 运行环境 |

## 4. 数据库设计

### 4.1 公共字段（BaseEntity）

所有表继承以下字段：

| 字段 | 类型 | 说明 |
|------|------|------|
| deleted | TINYINT | 逻辑删除（0未删除 1已删除） |
| state | TINYINT | 状态（0禁用 1启用） |
| create_time | DATETIME | 创建时间 |
| create_account_id | BIGINT | 创建人ID |
| modify_time | DATETIME | 修改时间 |
| modify_account_id | BIGINT | 修改人ID |

### 4.2 user 表

```sql
CREATE TABLE `user` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `openid` VARCHAR(64) DEFAULT NULL COMMENT '微信openid',
  `email` VARCHAR(128) DEFAULT NULL COMMENT '邮箱',
  `nickname` VARCHAR(32) DEFAULT NULL COMMENT '昵称',
  `avatar` VARCHAR(256) DEFAULT NULL COMMENT '头像URL',
  `gender` TINYINT DEFAULT 0 COMMENT '0保密 1男 2女',
  `bio` VARCHAR(256) DEFAULT NULL COMMENT '个性签名',
  `birthday` DATE DEFAULT NULL COMMENT '生日',
  `city` VARCHAR(32) DEFAULT NULL COMMENT '城市',
  `streak` INT DEFAULT 0 COMMENT '当前连续打卡天数',
  `max_streak` INT DEFAULT 0 COMMENT '最长连续打卡天数',
  `deleted` TINYINT DEFAULT 0,
  `state` TINYINT DEFAULT 1,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `create_account_id` BIGINT DEFAULT NULL,
  `modify_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `modify_account_id` BIGINT DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_email` (`email`),
  UNIQUE KEY `uk_openid` (`openid`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';
```

### 4.3 goal 表

```sql
CREATE TABLE `goal` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `name` VARCHAR(64) NOT NULL COMMENT '目标名称',
  `icon` VARCHAR(32) DEFAULT NULL COMMENT '图标标识',
  `color` VARCHAR(16) DEFAULT NULL COMMENT '颜色值',
  `status` TINYINT DEFAULT 0 COMMENT '0进行中 1已完成 2暂停',
  `frequency` TINYINT DEFAULT 0 COMMENT '0每天 1工作日 2自定义',
  `custom_days` VARCHAR(32) DEFAULT NULL COMMENT '自定义周几（JSON数组）',
  `streak` INT DEFAULT 0 COMMENT '当前连续天数',
  `total_count` INT DEFAULT 0 COMMENT '总打卡次数',
  `deleted` TINYINT DEFAULT 0,
  `state` TINYINT DEFAULT 1,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `create_account_id` BIGINT DEFAULT NULL,
  `modify_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `modify_account_id` BIGINT DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='目标表';
```

### 4.4 checkin_record 表

```sql
CREATE TABLE `checkin_record` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `goal_id` BIGINT DEFAULT NULL COMMENT '关联目标ID',
  `content` VARCHAR(1000) DEFAULT NULL COMMENT '打卡内容',
  `mood` TINYINT DEFAULT 2 COMMENT '0开心 1平静 2一般 3疲惫 4低落',
  `images` TEXT DEFAULT NULL COMMENT '图片URL列表（JSON）',
  `is_public` TINYINT DEFAULT 1 COMMENT '是否公开',
  `tags` VARCHAR(256) DEFAULT NULL COMMENT '标签（JSON）',
  `deleted` TINYINT DEFAULT 0,
  `state` TINYINT DEFAULT 1,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `create_account_id` BIGINT DEFAULT NULL,
  `modify_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `modify_account_id` BIGINT DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_goal_id` (`goal_id`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='打卡记录表';
```

### 4.5 post 表

```sql
CREATE TABLE `post` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL COMMENT '作者ID',
  `checkin_id` BIGINT DEFAULT NULL COMMENT '关联打卡记录ID',
  `content` VARCHAR(1000) DEFAULT NULL COMMENT '动态内容',
  `image` VARCHAR(256) DEFAULT NULL COMMENT '封面图',
  `tags` VARCHAR(256) DEFAULT NULL COMMENT '标签（JSON）',
  `likes_count` INT DEFAULT 0 COMMENT '点赞数',
  `comments_count` INT DEFAULT 0 COMMENT '评论数',
  `deleted` TINYINT DEFAULT 0,
  `state` TINYINT DEFAULT 1,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `create_account_id` BIGINT DEFAULT NULL,
  `modify_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `modify_account_id` BIGINT DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='广场动态表';
```

### 4.6 post_like 表

```sql
CREATE TABLE `post_like` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `post_id` BIGINT NOT NULL COMMENT '动态ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `deleted` TINYINT DEFAULT 0,
  `state` TINYINT DEFAULT 1,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `create_account_id` BIGINT DEFAULT NULL,
  `modify_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `modify_account_id` BIGINT DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_post_user` (`post_id`, `user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='点赞记录表';
```

### 4.7 verify_code 表

```sql
CREATE TABLE `verify_code` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `email` VARCHAR(128) NOT NULL COMMENT '邮箱',
  `code` VARCHAR(6) NOT NULL COMMENT '验证码',
  `used` TINYINT DEFAULT 0 COMMENT '是否已使用',
  `expire_at` DATETIME NOT NULL COMMENT '过期时间',
  `deleted` TINYINT DEFAULT 0,
  `state` TINYINT DEFAULT 1,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `create_account_id` BIGINT DEFAULT NULL,
  `modify_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `modify_account_id` BIGINT DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_email` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='验证码表';
```

## 5. 接口设计

### 5.1 统一响应格式

```json
{
  "code": 200,
  "message": "success",
  "data": {}
}
```

错误码：
- 200：成功
- 400：参数错误
- 401：未登录
- 403：无权限
- 500：服务器错误

### 5.2 用户认证模块

#### POST /api/auth/send-code
发送邮箱验证码

请求：
```json
{ "email": "1474492324@qq.com" }
```

响应：
```json
{ "code": 200, "message": "验证码已发送" }
```

#### POST /api/auth/login
邮箱验证码登录

请求：
```json
{ "email": "1474492324@qq.com", "code": "123456" }
```

响应：
```json
{
  "code": 200,
  "data": {
    "token": "xxx",
    "user": { "id": 1, "nickname": "用户1", "avatar": "..." }
  }
}
```

#### GET /api/user/profile
获取当前用户信息（需登录）

响应：
```json
{
  "code": 200,
  "data": {
    "id": 1,
    "nickname": "极简肝帝",
    "email": "1474492324@qq.com",
    "avatar": "...",
    "gender": "female",
    "bio": "保持呼吸",
    "birthday": "1998-05-20",
    "city": "杭州市",
    "streak": 46,
    "maxStreak": 52
  }
}
```

#### PUT /api/user/profile
更新用户信息

请求：
```json
{
  "nickname": "新昵称",
  "bio": "新签名",
  "gender": 1,
  "birthday": "1998-05-20",
  "city": "杭州市"
}
```

#### POST /api/user/avatar
上传头像（multipart/form-data）

请求：`file` 字段

响应：
```json
{ "code": 200, "data": { "url": "http://minio/..." } }
```

#### GET /api/user/stats
获取用户统计数据

响应：
```json
{
  "code": 200,
  "data": {
    "totalCheckins": 158,
    "monthlyRate": 92,
    "activeGoals": 4,
    "maxStreak": 52,
    "medals": 12,
    "totalLikes": 286
  }
}
```

### 5.3 目标管理模块

#### GET /api/goals?status=active
获取目标列表

响应：
```json
{
  "code": 200,
  "data": [
    {
      "id": 1,
      "name": "每日早起阅读",
      "icon": "menu_book",
      "color": "#66BB6A",
      "status": 0,
      "frequency": 0,
      "streak": 21,
      "totalCount": 42,
      "progress": 70
    }
  ]
}
```

#### POST /api/goals
创建目标

请求：
```json
{
  "name": "每日早起阅读",
  "icon": "menu_book",
  "color": "#66BB6A",
  "frequency": 0,
  "customDays": []
}
```

#### PUT /api/goals/{id}
更新目标

#### DELETE /api/goals/{id}
删除目标

#### POST /api/goals/{id}/checkin
对目标执行打卡

响应：
```json
{
  "code": 200,
  "data": { "streak": 22, "totalCount": 43, "progress": 72 }
}
```

### 5.4 打卡记录模块

#### POST /api/checkins
发布打卡

请求：
```json
{
  "goalId": 1,
  "content": "今天读完了第一章",
  "mood": 0,
  "images": ["url1", "url2"],
  "isPublic": true,
  "tags": ["#每日晨读"]
}
```

业务逻辑：
1. 创建 checkin_record
2. 如果 `isPublic=true`，自动创建 post（广场动态）
3. 如果关联 goalId，更新 goal 的 streak 和 total_count
4. 更新用户的 streak

#### GET /api/checkins?year=2026&month=6
获取月度打卡记录

响应：
```json
{
  "code": 200,
  "data": [
    { "id": 1, "date": "2026-06-01", "mood": 0, "content": "...", "tags": ["#日常"] },
    { "id": 2, "date": "2026-06-02", "mood": 2, "content": "...", "tags": [] }
  ]
}
```

#### POST /api/checkins/media
上传打卡媒体文件（multipart/form-data）

请求：`file` 字段

响应：
```json
{ "code": 200, "data": { "url": "http://minio/..." } }
```

### 5.5 广场模块

#### GET /api/posts?page=1&size=10&topic=#每日晨读
获取动态列表（分页）

响应：
```json
{
  "code": 200,
  "data": {
    "list": [
      {
        "id": 1,
        "author": { "nickname": "晨光读书人", "avatar": "..." },
        "content": "今天读完了...",
        "tags": ["#每日晨读"],
        "image": "...",
        "likesCount": 128,
        "hasLiked": false,
        "commentsCount": 34,
        "createTime": "2026-06-20T07:30:00"
      }
    ],
    "total": 100,
    "page": 1,
    "size": 10
  }
}
```

#### POST /api/posts/{id}/like
点赞/取消点赞（切换）

响应：
```json
{ "code": 200, "data": { "liked": true, "likesCount": 129 } }
```

## 6. 配置说明

### 6.1 application.yml 核心配置

```yaml
server:
  port: 8080

spring:
  datasource:
    url: jdbc:mysql://localhost:3306/timetrack?useSSL=false&serverTimezone=Asia/Shanghai
    username: root
    password: your_password
  data:
    redis:
      host: localhost
      port: 6379

# MyBatis-Plus
mybatis-plus:
  mapper-locations: classpath*:mapper/**/*.xml
  configuration:
    map-underscore-to-camel-case: true
  global-config:
    db-config:
      logic-delete-field: deleted
      logic-delete-value: 1
      logic-not-delete-value: 0

# Sa-Token
sa-token:
  token-name: Authorization
  timeout: 2592000  # 30天
  is-concurrent: true
  is-share: true
  token-style: uuid

# MinIO
minio:
  endpoint: http://localhost:9000
  access-key: minioadmin
  secret-key: minioadmin
  bucket-name: timetrack

# 邮件
spring.mail:
  host: smtp.qq.com
  port: 465
  username: 1474492324@qq.com
  password: your_smtp_password
  properties.mail.smtp.ssl.enable: true
```

## 7. 实施顺序

| 阶段 | 模块 | 内容 |
|------|------|------|
| 1 | 项目骨架 | POM 依赖、BaseEntity、统一响应、全局异常、MyBatis-Plus/Redis/Sa-Token 配置 |
| 2 | 用户认证 | 验证码发送/存储、邮箱登录、Sa-Token 会话、用户信息 CRUD |
| 3 | 目标管理 | 目标 CRUD、目标打卡、进度计算 |
| 4 | 打卡记录 | 发布打卡、月度查询、MinIO 媒体上传 |
| 5 | 广场 | 动态列表、点赞/取消、公开打卡同步 |
| 6 | 个人中心 | 用户统计数据、编辑资料 |
| 7 | 微信登录 | wx.login 接入（预留） |
