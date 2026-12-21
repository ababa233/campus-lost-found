-- =====================================================================
-- 校园失物招领平台 - 数据库初始化脚本（MySQL 8.0）
-- 说明：项目使用 JPA 的 ddl-auto=update 自动建表，本脚本用于手动建库
--       或作为实验报告的数据库设计依据，两者表结构保持一致。
-- =====================================================================

CREATE DATABASE IF NOT EXISTS `campus_lost_found`
    DEFAULT CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE `campus_lost_found`;

-- ------------------------- 物品分类 -------------------------
DROP TABLE IF EXISTS `item_event`;
DROP TABLE IF EXISTS `item`;
DROP TABLE IF EXISTS `category`;
DROP TABLE IF EXISTS `app_user`;

CREATE TABLE `category`
(
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `name`        VARCHAR(20)  NOT NULL COMMENT '分类名称',
    `icon`        VARCHAR(8)   DEFAULT '📦' COMMENT '分类图标',
    `description` VARCHAR(100) DEFAULT NULL COMMENT '分类说明',
    `sort_order`  INT          NOT NULL DEFAULT 0 COMMENT '显示排序',
    `created_at`  DATETIME(6)  NOT NULL COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_category_name` (`name`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT '物品分类';

-- ------------------------- 失物招领信息 -------------------------
CREATE TABLE `item`
(
    `id`            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `title`         VARCHAR(60)  NOT NULL COMMENT '物品名称',
    `type`          ENUM('FOUND', 'LOST')                  NOT NULL COMMENT '类型：LOST 寻物 / FOUND 招领',
    `status`        ENUM('CLAIMED', 'OPEN', 'RETURNED')     NOT NULL COMMENT '状态：OPEN/CLAIMED/RETURNED',
    `category_id`   BIGINT       NOT NULL COMMENT '所属分类',
    `location`      VARCHAR(80)  NOT NULL COMMENT '丢失/拾得地点',
    `event_date`    DATETIME(6)  NOT NULL COMMENT '丢失/拾得时间',
    `description`   VARCHAR(500) DEFAULT NULL COMMENT '详细描述',
    `contact_name`  VARCHAR(30)  NOT NULL COMMENT '联系人',
    `contact_phone` VARCHAR(20)  NOT NULL COMMENT '联系电话',
    `verify_question` VARCHAR(60) DEFAULT NULL COMMENT '认领验证问题',
    `verify_answer`   VARCHAR(60) DEFAULT NULL COMMENT '认领验证答案',
    `image_url`     VARCHAR(200) DEFAULT NULL COMMENT '实物照片地址',
    `view_count`    INT          NOT NULL DEFAULT 0 COMMENT '浏览次数',
    `created_at`    DATETIME(6)  NOT NULL COMMENT '创建时间',
    `updated_at`    DATETIME(6)  NOT NULL COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_item_category` (`category_id`),
    KEY `idx_item_status` (`status`),
    KEY `idx_item_created` (`created_at`),
    CONSTRAINT `fk_item_category` FOREIGN KEY (`category_id`) REFERENCES `category` (`id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT '失物招领信息';

-- ------------------------- 处理轨迹（v1.1 新增） -------------------------
CREATE TABLE `item_event`
(
    `id`         BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `item_id`    BIGINT       NOT NULL COMMENT '关联信息',
    `type`       ENUM('CLAIM', 'CREATED', 'STATUS', 'UPDATED') NOT NULL COMMENT '事件类型',
    `note`       VARCHAR(200) DEFAULT NULL COMMENT '事件说明',
    `created_at` DATETIME(6)  NOT NULL COMMENT '事件时间',
    PRIMARY KEY (`id`),
    KEY `idx_event_item` (`item_id`),
    CONSTRAINT `fk_event_item` FOREIGN KEY (`item_id`) REFERENCES `item` (`id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT '物品流转事件';

-- ------------------------- 账号（v1.5 新增） -------------------------
CREATE TABLE `app_user`
(
    `id`                BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `username`          VARCHAR(30)  NOT NULL COMMENT '登录用户名',
    `password`          VARCHAR(100) NOT NULL COMMENT 'BCrypt 密码哈希',
    `display_name`      VARCHAR(30)  DEFAULT NULL COMMENT '显示名称',
    `email`             VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    `role`              ENUM('ADMIN', 'USER') NOT NULL DEFAULT 'USER' COMMENT '角色',
    `enabled`           TINYINT(1)   NOT NULL DEFAULT 1 COMMENT '是否启用',
    `security_question` VARCHAR(255) DEFAULT NULL COMMENT '找回密码安全问题',
    `security_answer`   VARCHAR(100) DEFAULT NULL COMMENT 'BCrypt 安全问题答案哈希',
    `created_at`        DATETIME(6)  NOT NULL COMMENT '注册时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_app_user_username` (`username`),
    UNIQUE KEY `uk_app_user_email` (`email`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT '平台账号';

-- ------------------------- 演示数据 -------------------------
INSERT INTO `category` (`name`, `icon`, `description`, `sort_order`, `created_at`)
VALUES ('图书资料', '📚', '教材、笔记本、复习资料', 1, NOW()),
       ('数码产品', '💻', '手机、耳机、U 盘、充电器', 2, NOW()),
       ('钥匙门禁', '🔑', '宿舍钥匙、校园卡、门禁卡', 3, NOW()),
       ('包袋物品', '🎒', '背包、手提袋、雨伞、水杯', 4, NOW()),
       ('证件卡片', '🪪', '学生证、身份证、银行卡', 5, NOW()),
       ('衣物配饰', '👕', '外套、围巾、眼镜、手表', 6, NOW());
