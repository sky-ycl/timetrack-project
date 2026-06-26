-- ============================================================
-- 每日打卡小程序 — 数据库初始化脚本
-- 创建数据库：CREATE DATABASE timetrack DEFAULT CHARACTER SET utf8mb4;
-- 执行：mysql -u root -p timetrack < scripts/sql/schema.sql
-- ============================================================

-- ----------------------------
-- 用户表
-- ----------------------------
CREATE TABLE IF NOT EXISTS `user` (
  `user_id` BIGINT NOT NULL COMMENT '用户主键ID',
  `openid` VARCHAR(64) DEFAULT NULL COMMENT '微信小程序 openid',
  `email` VARCHAR(128) DEFAULT NULL COMMENT '邮箱地址（用于邮箱登录）',
  `nickname` VARCHAR(32) DEFAULT NULL COMMENT '用户昵称',
  `avatar` VARCHAR(256) DEFAULT NULL COMMENT '头像URL（MinIO地址）',
  `gender` TINYINT DEFAULT 0 COMMENT '性别：0保密 1男 2女',
  `bio` VARCHAR(256) DEFAULT NULL COMMENT '个性签名',
  `birthday` DATE DEFAULT NULL COMMENT '生日',
  `city` VARCHAR(32) DEFAULT NULL COMMENT '常驻城市',
  `streak` INT DEFAULT 0 COMMENT '当前连续打卡天数',
  `max_streak` INT DEFAULT 0 COMMENT '历史最长连续打卡天数',
  `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除：0未删除 1已删除',
  `state` TINYINT DEFAULT 1 COMMENT '状态：0禁用 1启用',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `create_account_id` BIGINT DEFAULT NULL COMMENT '创建人ID',
  `modify_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
  `modify_account_id` BIGINT DEFAULT NULL COMMENT '修改人ID',
  PRIMARY KEY (`user_id`),
  UNIQUE KEY `uk_email` (`email`),
  UNIQUE KEY `uk_openid` (`openid`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ----------------------------
-- 目标表
-- ----------------------------
CREATE TABLE IF NOT EXISTS `goal` (
  `goal_id` BIGINT NOT NULL COMMENT '目标主键ID',
  `user_id` BIGINT NOT NULL COMMENT '所属用户ID',
  `name` VARCHAR(64) NOT NULL COMMENT '目标名称',
  `icon` VARCHAR(32) DEFAULT NULL COMMENT '图标标识',
  `color` VARCHAR(16) DEFAULT NULL COMMENT '主题颜色',
  `status` TINYINT DEFAULT 0 COMMENT '目标状态：0进行中 1已完成 2暂停',
  `frequency` TINYINT DEFAULT 0 COMMENT '打卡频率：0每天 1工作日 2自定义',
  `custom_days` VARCHAR(32) DEFAULT NULL COMMENT '自定义打卡日（JSON数组）',
  `streak` INT DEFAULT 0 COMMENT '当前目标连续打卡天数',
  `total_count` INT DEFAULT 0 COMMENT '该目标累计打卡次数',
  `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除：0未删除 1已删除',
  `state` TINYINT DEFAULT 1 COMMENT '状态：0禁用 1启用',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `create_account_id` BIGINT DEFAULT NULL COMMENT '创建人ID',
  `modify_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
  `modify_account_id` BIGINT DEFAULT NULL COMMENT '修改人ID',
  PRIMARY KEY (`goal_id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='目标表';

-- ----------------------------
-- 打卡记录表
-- ----------------------------
CREATE TABLE IF NOT EXISTS `checkin_record` (
  `checkin_record_id` BIGINT NOT NULL COMMENT '打卡记录主键ID',
  `user_id` BIGINT NOT NULL COMMENT '打卡用户ID',
  `goal_id` BIGINT DEFAULT NULL COMMENT '关联目标ID（可为空）',
  `content` VARCHAR(1000) DEFAULT NULL COMMENT '打卡文字内容',
  `mood` TINYINT DEFAULT 2 COMMENT '今日心情：0开心 1平静 2一般 3疲惫 4低落',
  `images` TEXT DEFAULT NULL COMMENT '图片URL列表（JSON数组）',
  `is_public` TINYINT DEFAULT 1 COMMENT '是否公开到广场：0不公开 1公开',
  `tags` VARCHAR(256) DEFAULT NULL COMMENT '话题标签（JSON数组）',
  `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除：0未删除 1已删除',
  `state` TINYINT DEFAULT 1 COMMENT '状态：0禁用 1启用',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '打卡时间',
  `create_account_id` BIGINT DEFAULT NULL COMMENT '创建人ID',
  `modify_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
  `modify_account_id` BIGINT DEFAULT NULL COMMENT '修改人ID',
  PRIMARY KEY (`checkin_record_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_goal_id` (`goal_id`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='打卡记录表';

-- ----------------------------
-- 广场动态表
-- ----------------------------
CREATE TABLE IF NOT EXISTS `post` (
  `post_id` BIGINT NOT NULL COMMENT '动态主键ID',
  `user_id` BIGINT NOT NULL COMMENT '作者用户ID',
  `checkin_id` BIGINT DEFAULT NULL COMMENT '关联打卡记录ID',
  `content` VARCHAR(1000) DEFAULT NULL COMMENT '动态文字内容',
  `image` VARCHAR(256) DEFAULT NULL COMMENT '封面图URL',
  `tags` VARCHAR(256) DEFAULT NULL COMMENT '话题标签（JSON数组）',
  `likes_count` INT DEFAULT 0 COMMENT '点赞数',
  `comments_count` INT DEFAULT 0 COMMENT '评论数',
  `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除：0未删除 1已删除',
  `state` TINYINT DEFAULT 1 COMMENT '状态：0禁用 1启用',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
  `create_account_id` BIGINT DEFAULT NULL COMMENT '创建人ID',
  `modify_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
  `modify_account_id` BIGINT DEFAULT NULL COMMENT '修改人ID',
  PRIMARY KEY (`post_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='广场动态表';

-- ----------------------------
-- 点赞记录表
-- ----------------------------
CREATE TABLE IF NOT EXISTS `post_like` (
  `post_like_id` BIGINT NOT NULL COMMENT '点赞主键ID',
  `post_id` BIGINT NOT NULL COMMENT '动态ID',
  `user_id` BIGINT NOT NULL COMMENT '点赞用户ID',
  `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除：0未删除 1已删除',
  `state` TINYINT DEFAULT 1 COMMENT '状态：0禁用 1启用',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '点赞时间',
  `create_account_id` BIGINT DEFAULT NULL COMMENT '创建人ID',
  `modify_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
  `modify_account_id` BIGINT DEFAULT NULL COMMENT '修改人ID',
  PRIMARY KEY (`post_like_id`),
  UNIQUE KEY `uk_post_user` (`post_id`, `user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='点赞记录表';

-- ----------------------------
-- 验证码表
-- ----------------------------
CREATE TABLE IF NOT EXISTS `verify_code` (
  `verify_code_id` BIGINT NOT NULL COMMENT '验证码主键ID',
  `email` VARCHAR(128) NOT NULL COMMENT '接收验证码的邮箱',
  `code` VARCHAR(6) NOT NULL COMMENT '6位数字验证码',
  `used` TINYINT DEFAULT 0 COMMENT '是否已使用：0未使用 1已使用',
  `expire_time` DATETIME NOT NULL COMMENT '验证码过期时间',
  `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除：0未删除 1已删除',
  `state` TINYINT DEFAULT 1 COMMENT '状态：0禁用 1启用',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `create_account_id` BIGINT DEFAULT NULL COMMENT '创建人ID',
  `modify_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
  `modify_account_id` BIGINT DEFAULT NULL COMMENT '修改人ID',
  PRIMARY KEY (`verify_code_id`),
  KEY `idx_email` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='验证码表';
