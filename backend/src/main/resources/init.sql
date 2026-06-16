CREATE DATABASE IF NOT EXISTS blog DEFAULT CHARACTER SET utf8mb4;
USE blog;

-- 用户表
CREATE TABLE `user` (
  `id`           BIGINT       NOT NULL AUTO_INCREMENT,
  `username`     VARCHAR(50)  NOT NULL UNIQUE COMMENT '用户名',
  `password`     VARCHAR(100) NOT NULL COMMENT 'BCrypt 加密密码',
  `email`        VARCHAR(100) NOT NULL COMMENT '邮箱',
  `role`         TINYINT      NOT NULL DEFAULT 0 COMMENT '0=普通用户 1=管理员',
  `created_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 文章表
CREATE TABLE `article` (
  `id`            BIGINT        NOT NULL AUTO_INCREMENT,
  `title`         VARCHAR(200)  NOT NULL COMMENT '标题',
  `content`       TEXT          NOT NULL COMMENT '正文',
  `author_id`     BIGINT        NOT NULL COMMENT '作者ID',
  `category`      VARCHAR(50)   NOT NULL DEFAULT '' COMMENT '分类',
  `status`        TINYINT       NOT NULL DEFAULT 0 COMMENT '0=草稿 1=已发布',
  `view_count`    INT           NOT NULL DEFAULT 0 COMMENT '阅读数',
  `like_count`    INT           NOT NULL DEFAULT 0 COMMENT '点赞数',
  `comment_count` INT           NOT NULL DEFAULT 0 COMMENT '评论数',
  `created_time`  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  INDEX `idx_author_id` (`author_id`),
  INDEX `idx_status_created` (`status`, `created_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 评论表
CREATE TABLE `comment` (
  `id`           BIGINT   NOT NULL AUTO_INCREMENT,
  `article_id`   BIGINT   NOT NULL COMMENT '文章ID',
  `user_id`      BIGINT   NOT NULL COMMENT '评论者ID',
  `content`      TEXT     NOT NULL COMMENT '评论内容',
  `created_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  INDEX `idx_article_id` (`article_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 点赞表
CREATE TABLE `article_like` (
  `id`           BIGINT   NOT NULL AUTO_INCREMENT,
  `article_id`   BIGINT   NOT NULL COMMENT '文章ID',
  `user_id`      BIGINT   NOT NULL COMMENT '点赞者ID',
  `created_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_article_user` (`article_id`, `user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 通知表
CREATE TABLE `notification` (
  `id`           BIGINT       NOT NULL AUTO_INCREMENT,
  `user_id`      BIGINT       NOT NULL COMMENT '接收者ID',
  `content`      VARCHAR(500) NOT NULL COMMENT '通知内容',
  `is_read`      TINYINT      NOT NULL DEFAULT 0 COMMENT '0=未读 1=已读',
  `created_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  INDEX `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
