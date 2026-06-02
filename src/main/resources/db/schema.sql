-- Jovis IM 数据库建表 DDL
-- 字符集: utf8mb4
-- 存储引擎: InnoDB

CREATE DATABASE IF NOT EXISTS jovis_im DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE jovis_im;

-- ----------------------------
-- 账号表
-- ----------------------------
CREATE TABLE IF NOT EXISTS `im_account` (
    `user_id`     VARCHAR(64)  NOT NULL COMMENT '用户ID',
    `nickname`    VARCHAR(64)  NOT NULL DEFAULT '' COMMENT '昵称',
    `status`      TINYINT      NOT NULL DEFAULT 0 COMMENT '状态: 0正常 1禁用',
    `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`user_id`),
    KEY `idx_status` (`status`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '账号表';

-- ----------------------------
-- 用户资料表
-- ----------------------------
CREATE TABLE IF NOT EXISTS `im_profile` (
    `user_id`     VARCHAR(64)  NOT NULL COMMENT '用户ID',
    `nickname`    VARCHAR(64)  NOT NULL DEFAULT '' COMMENT '昵称',
    `avatar`      VARCHAR(256) NOT NULL DEFAULT '' COMMENT '头像URL',
    `gender`      TINYINT      NOT NULL DEFAULT 0 COMMENT '性别: 0未知 1男 2女',
    `signature`   VARCHAR(256) NOT NULL DEFAULT '' COMMENT '个性签名',
    `email`       VARCHAR(128) NOT NULL DEFAULT '' COMMENT '邮箱',
    `phone`       VARCHAR(20)  NOT NULL DEFAULT '' COMMENT '手机号',
    `birthday`    DATE                  DEFAULT NULL COMMENT '生日',
    `update_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`user_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '用户资料表';

-- ----------------------------
-- 好友关系表
-- ----------------------------
CREATE TABLE IF NOT EXISTS `im_friend` (
    `id`        BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    `user_id`   VARCHAR(64) NOT NULL COMMENT '用户ID',
    `friend_id` VARCHAR(64) NOT NULL COMMENT '好友ID',
    `remark`    VARCHAR(64) NOT NULL DEFAULT '' COMMENT '备注名',
    `add_time`  DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '添加时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_friend` (`user_id`, `friend_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_friend_id` (`friend_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '好友关系表';

-- ----------------------------
-- 黑名单表
-- ----------------------------
CREATE TABLE IF NOT EXISTS `im_blacklist` (
    `id`       BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    `user_id`  VARCHAR(64) NOT NULL COMMENT '用户ID',
    `block_id` VARCHAR(64) NOT NULL COMMENT '被拉黑用户ID',
    `add_time` DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '添加时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_block` (`user_id`, `block_id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '黑名单表';

-- ----------------------------
-- 最近联系人表
-- ----------------------------
CREATE TABLE IF NOT EXISTS `im_recent_contact` (
    `id`               BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `user_id`          VARCHAR(64)  NOT NULL COMMENT '用户ID',
    `contact_id`       VARCHAR(64)  NOT NULL COMMENT '联系人ID（用户ID或群ID）',
    `contact_type`     TINYINT      NOT NULL DEFAULT 1 COMMENT '联系人类型: 1私聊 2群聊',
    `last_msg_time`    DATETIME              DEFAULT NULL COMMENT '最近消息时间',
    `last_msg_content` VARCHAR(512) NOT NULL DEFAULT '' COMMENT '最近消息内容',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_contact` (`user_id`, `contact_id`, `contact_type`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_last_msg_time` (`user_id`, `last_msg_time`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '最近联系人表';

-- ----------------------------
-- 私聊消息表
-- ----------------------------
CREATE TABLE IF NOT EXISTS `im_private_message` (
    `msg_id`    BIGINT       NOT NULL COMMENT '消息ID（雪花算法）',
    `from_id`   VARCHAR(64)  NOT NULL COMMENT '发送者ID',
    `to_id`     VARCHAR(64)  NOT NULL COMMENT '接收者ID',
    `content`  TEXT         NOT NULL COMMENT '消息内容',
    `extra`    TEXT         DEFAULT NULL COMMENT '消息附加信息(JSON)',
    `msg_type` TINYINT      NOT NULL DEFAULT 1 COMMENT '消息类型: 1文本 2图片 3文件 4语音 5视频 6定位 7分享',
    `status`   TINYINT      NOT NULL DEFAULT 0 COMMENT '状态: 0正常 1已撤回 2已删除',
    `send_time` DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发送时间',
    PRIMARY KEY (`msg_id`),
    KEY `idx_from_to` (`from_id`, `to_id`, `send_time`),
    KEY `idx_to_from` (`to_id`, `from_id`, `send_time`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '私聊消息表';

-- ----------------------------
-- 群组表
-- ----------------------------
CREATE TABLE IF NOT EXISTS `im_group` (
    `group_id`     VARCHAR(64)  NOT NULL COMMENT '群组ID',
    `name`         VARCHAR(64)  NOT NULL DEFAULT '' COMMENT '群名称',
    `owner_id`     VARCHAR(64)  NOT NULL COMMENT '群主ID',
    `announcement` VARCHAR(512) NOT NULL DEFAULT '' COMMENT '群公告',
    `max_member`   INT          NOT NULL DEFAULT 200 COMMENT '最大成员数',
    `create_time`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`group_id`),
    KEY `idx_owner_id` (`owner_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '群组表';

-- ----------------------------
-- 群成员表
-- ----------------------------
CREATE TABLE IF NOT EXISTS `im_group_member` (
    `id`         BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    `group_id`   VARCHAR(64) NOT NULL COMMENT '群组ID',
    `user_id`    VARCHAR(64) NOT NULL COMMENT '用户ID',
    `role`       TINYINT     NOT NULL DEFAULT 3 COMMENT '角色: 1群主 2管理员 3普通成员',
    `nickname`   VARCHAR(64) NOT NULL DEFAULT '' COMMENT '群内昵称',
    `join_time`  DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '入群时间',
    `mute_until` DATETIME             DEFAULT NULL COMMENT '禁言截止时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_group_user` (`group_id`, `user_id`),
    KEY `idx_group_id` (`group_id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '群成员表';

-- ----------------------------
-- 群消息表
-- ----------------------------
CREATE TABLE IF NOT EXISTS `im_group_message` (
    `msg_id`    BIGINT      NOT NULL COMMENT '消息ID（雪花算法）',
    `group_id`  VARCHAR(64) NOT NULL COMMENT '群组ID',
    `from_id`   VARCHAR(64) NOT NULL COMMENT '发送者ID',
    `content`  TEXT        NOT NULL COMMENT '消息内容',
    `extra`    TEXT        DEFAULT NULL COMMENT '消息附加信息(JSON)',
    `msg_type` TINYINT     NOT NULL DEFAULT 1 COMMENT '消息类型: 1文本 2图片 3文件 4语音 5视频 6定位 7分享',
    `status`   TINYINT     NOT NULL DEFAULT 0 COMMENT '状态: 0正常 1已撤回 2已删除',
    `send_time` DATETIME   NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发送时间',
    PRIMARY KEY (`msg_id`),
    KEY `idx_group_time` (`group_id`, `send_time`),
    KEY `idx_from_id` (`from_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '群消息表';

-- 1. 私聊消息：按状态过滤（撤回/删除消息）+ 时间排序
ALTER TABLE `im_private_message`
ADD INDEX `idx_status` (`status`);

-- 2. 群消息：按状态过滤
ALTER TABLE `im_group_message`
ADD INDEX `idx_status` (`status`);

-- 3. 最近联系人：按联系人类型筛选（如只看群聊/只看私聊）
ALTER TABLE `im_recent_contact`
ADD INDEX `idx_contact_type` (`user_id`, `contact_type`, `last_msg_time`);

-- 4. 黑名单：反向查询（查某用户被谁拉黑，判断是否被对方拉黑）
ALTER TABLE `im_blacklist`
ADD INDEX `idx_block_id` (`block_id`);

-- 5. 群消息：按群+发送者查询（如查看某人在群里的发言记录）
ALTER TABLE `im_group_message`
ADD INDEX `idx_group_from` (`group_id`, `from_id`, `send_time`);