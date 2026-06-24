-- 用户表
CREATE TABLE IF NOT EXISTS `user` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `openid` VARCHAR(64) DEFAULT NULL,
  `email` VARCHAR(128) DEFAULT NULL,
  `nickname` VARCHAR(32) DEFAULT NULL,
  `avatar` VARCHAR(256) DEFAULT NULL,
  `gender` TINYINT DEFAULT 0,
  `bio` VARCHAR(256) DEFAULT NULL,
  `birthday` DATE DEFAULT NULL,
  `city` VARCHAR(32) DEFAULT NULL,
  `streak` INT DEFAULT 0,
  `max_streak` INT DEFAULT 0,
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

-- 目标表
CREATE TABLE IF NOT EXISTS `goal` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL,
  `name` VARCHAR(64) NOT NULL,
  `icon` VARCHAR(32) DEFAULT NULL,
  `color` VARCHAR(16) DEFAULT NULL,
  `status` TINYINT DEFAULT 0,
  `frequency` TINYINT DEFAULT 0,
  `custom_days` VARCHAR(32) DEFAULT NULL,
  `streak` INT DEFAULT 0,
  `total_count` INT DEFAULT 0,
  `deleted` TINYINT DEFAULT 0,
  `state` TINYINT DEFAULT 1,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `create_account_id` BIGINT DEFAULT NULL,
  `modify_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `modify_account_id` BIGINT DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='目标表';

-- 打卡记录表
CREATE TABLE IF NOT EXISTS `checkin_record` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL,
  `goal_id` BIGINT DEFAULT NULL,
  `content` VARCHAR(1000) DEFAULT NULL,
  `mood` TINYINT DEFAULT 2,
  `images` TEXT DEFAULT NULL,
  `is_public` TINYINT DEFAULT 1,
  `tags` VARCHAR(256) DEFAULT NULL,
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

-- 广场动态表
CREATE TABLE IF NOT EXISTS `post` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL,
  `checkin_id` BIGINT DEFAULT NULL,
  `content` VARCHAR(1000) DEFAULT NULL,
  `image` VARCHAR(256) DEFAULT NULL,
  `tags` VARCHAR(256) DEFAULT NULL,
  `likes_count` INT DEFAULT 0,
  `comments_count` INT DEFAULT 0,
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

-- 点赞记录表
CREATE TABLE IF NOT EXISTS `post_like` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `post_id` BIGINT NOT NULL,
  `user_id` BIGINT NOT NULL,
  `deleted` TINYINT DEFAULT 0,
  `state` TINYINT DEFAULT 1,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `create_account_id` BIGINT DEFAULT NULL,
  `modify_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `modify_account_id` BIGINT DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_post_user` (`post_id`, `user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='点赞记录表';

-- 验证码表
CREATE TABLE IF NOT EXISTS `verify_code` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `email` VARCHAR(128) NOT NULL,
  `code` VARCHAR(6) NOT NULL,
  `used` TINYINT DEFAULT 0,
  `expire_at` DATETIME NOT NULL,
  `deleted` TINYINT DEFAULT 0,
  `state` TINYINT DEFAULT 1,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `create_account_id` BIGINT DEFAULT NULL,
  `modify_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `modify_account_id` BIGINT DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_email` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='验证码表';
