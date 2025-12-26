-- IM 即时通信系统数据库初始化脚本

-- 设置字符集
SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- =============================================
-- 用户相关表
-- =============================================

-- 用户表
CREATE TABLE IF NOT EXISTS `im_user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    `username` VARCHAR(50) NOT NULL COMMENT '用户名',
    `password` VARCHAR(255) NOT NULL COMMENT '密码',
    `nickname` VARCHAR(50) NOT NULL COMMENT '昵称',
    `avatar` VARCHAR(512) DEFAULT NULL COMMENT '头像URL',
    `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
    `status` VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' COMMENT '状态: ACTIVE-正常, DISABLED-禁用',
    `role` VARCHAR(20) NOT NULL DEFAULT 'USER' COMMENT '角色: USER-普通用户, ADMIN-管理员',
    `last_login_time` DATETIME DEFAULT NULL COMMENT '最后登录时间',
    `last_login_ip` VARCHAR(50) DEFAULT NULL COMMENT '最后登录IP',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '是否删除',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`),
    UNIQUE KEY `uk_email` (`email`),
    UNIQUE KEY `uk_phone` (`phone`),
    KEY `idx_status` (`status`),
    KEY `idx_role` (`role`),
    KEY `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- 插入管理员账户 (密码: admin123)
INSERT INTO `im_user` (`username`, `password`, `nickname`, `status`, `role`) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '系统管理员', 'ACTIVE', 'ADMIN')
ON DUPLICATE KEY UPDATE `role` = 'ADMIN';

-- 用户设置表
CREATE TABLE IF NOT EXISTS `im_user_setting` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `notification_enabled` TINYINT NOT NULL DEFAULT 1 COMMENT '是否开启通知',
    `sound_enabled` TINYINT NOT NULL DEFAULT 1 COMMENT '是否开启声音',
    `desktop_notification` TINYINT NOT NULL DEFAULT 1 COMMENT '是否开启桌面通知',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户设置表';

-- =============================================
-- 好友相关表
-- =============================================

-- 好友关系表
CREATE TABLE IF NOT EXISTS `im_friendship` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `friend_id` BIGINT NOT NULL COMMENT '好友ID',
    `remark` VARCHAR(50) DEFAULT NULL COMMENT '好友备注',
    `status` VARCHAR(20) NOT NULL DEFAULT 'ACCEPTED' COMMENT '状态: PENDING-待确认, ACCEPTED-已接受, REJECTED-已拒绝, BLOCKED-已拉黑',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '是否删除',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_friend` (`user_id`, `friend_id`),
    KEY `idx_friend_id` (`friend_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='好友关系表';

-- 好友申请表
CREATE TABLE IF NOT EXISTS `im_friend_request` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `from_user_id` BIGINT NOT NULL COMMENT '申请人ID',
    `to_user_id` BIGINT NOT NULL COMMENT '被申请人ID',
    `message` VARCHAR(200) DEFAULT NULL COMMENT '申请消息',
    `status` VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT '状态: PENDING-待处理, ACCEPTED-已接受, REJECTED-已拒绝',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '是否删除',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_from_user` (`from_user_id`),
    KEY `idx_to_user` (`to_user_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='好友申请表';

-- =============================================
-- 会话与消息相关表
-- =============================================

-- 会话表
CREATE TABLE IF NOT EXISTS `im_conversation` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '会话ID',
    `type` VARCHAR(20) NOT NULL COMMENT '类型: PRIVATE-私聊, GROUP-群聊',
    `name` VARCHAR(100) DEFAULT NULL COMMENT '会话名称(群聊)',
    `avatar` VARCHAR(512) DEFAULT NULL COMMENT '会话头像',
    `owner_id` BIGINT DEFAULT NULL COMMENT '群主ID',
    `last_message_id` BIGINT DEFAULT NULL COMMENT '最后一条消息ID',
    `last_message_time` DATETIME DEFAULT NULL COMMENT '最后消息时间',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_type` (`type`),
    KEY `idx_owner_id` (`owner_id`),
    KEY `idx_last_message_time` (`last_message_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='会话表';

-- 会话成员表
CREATE TABLE IF NOT EXISTS `im_conversation_member` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `conversation_id` BIGINT NOT NULL COMMENT '会话ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `role` VARCHAR(20) NOT NULL DEFAULT 'MEMBER' COMMENT '角色: OWNER-群主, ADMIN-管理员, MEMBER-成员',
    `nickname` VARCHAR(50) DEFAULT NULL COMMENT '群内昵称',
    `join_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '加入时间',
    `is_muted` TINYINT NOT NULL DEFAULT 0 COMMENT '是否免打扰',
    `is_pinned` TINYINT NOT NULL DEFAULT 0 COMMENT '是否置顶',
    `unread_count` INT NOT NULL DEFAULT 0 COMMENT '未读消息数',
    `last_read_message_id` BIGINT DEFAULT NULL COMMENT '最后已读消息ID',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '是否删除',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_conversation_user` (`conversation_id`, `user_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_is_pinned` (`is_pinned`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='会话成员表';

-- 消息表
CREATE TABLE IF NOT EXISTS `im_message` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '消息ID',
    `conversation_id` BIGINT NOT NULL COMMENT '会话ID',
    `sender_id` BIGINT NOT NULL COMMENT '发送者ID',
    `type` VARCHAR(20) NOT NULL COMMENT '类型: TEXT, IMAGE, FILE, CODE, SYSTEM, RECALL',
    `content` TEXT COMMENT '消息内容',
    `reply_to_id` BIGINT DEFAULT NULL COMMENT '回复的消息ID',
    `at_user_ids` JSON DEFAULT NULL COMMENT '@的用户ID列表',
    `status` VARCHAR(20) NOT NULL DEFAULT 'SENT' COMMENT '状态: SENDING, SENT, DELIVERED, READ, RECALL',
    `send_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发送时间',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_conversation_id` (`conversation_id`),
    KEY `idx_sender_id` (`sender_id`),
    KEY `idx_send_time` (`send_time`),
    KEY `idx_type` (`type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='消息表';

-- 消息已读状态表
CREATE TABLE IF NOT EXISTS `im_message_read` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `message_id` BIGINT NOT NULL COMMENT '消息ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `read_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '已读时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_message_user` (`message_id`, `user_id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='消息已读状态表';

-- =============================================
-- 群组与项目相关表
-- =============================================

-- 群组表
CREATE TABLE IF NOT EXISTS `im_group` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '群组ID',
    `name` VARCHAR(100) NOT NULL COMMENT '群名称',
    `avatar` VARCHAR(512) DEFAULT NULL COMMENT '群头像',
    `description` VARCHAR(500) DEFAULT NULL COMMENT '群描述',
    `owner_id` BIGINT NOT NULL COMMENT '群主ID',
    `type` VARCHAR(20) NOT NULL DEFAULT 'NORMAL' COMMENT '类型: NORMAL-普通群, PROJECT-项目群',
    `max_members` INT NOT NULL DEFAULT 500 COMMENT '最大成员数',
    `project_id` BIGINT DEFAULT NULL COMMENT '关联项目ID',
    `conversation_id` BIGINT DEFAULT NULL COMMENT '关联会话ID',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '是否删除',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_owner_id` (`owner_id`),
    KEY `idx_type` (`type`),
    KEY `idx_project_id` (`project_id`),
    KEY `idx_conversation_id` (`conversation_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='群组表';

-- 群公告表
CREATE TABLE IF NOT EXISTS `im_group_announcement` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `group_id` BIGINT NOT NULL COMMENT '群组ID',
    `content` TEXT NOT NULL COMMENT '公告内容',
    `publisher_id` BIGINT NOT NULL COMMENT '发布者ID',
    `is_pinned` TINYINT NOT NULL DEFAULT 0 COMMENT '是否置顶',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '是否删除',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_group_id` (`group_id`),
    KEY `idx_is_pinned` (`is_pinned`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='群公告表';

-- 项目表
CREATE TABLE IF NOT EXISTS `im_project` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '项目ID',
    `name` VARCHAR(100) NOT NULL COMMENT '项目名称',
    `description` VARCHAR(500) DEFAULT NULL COMMENT '项目描述',
    `status` VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' COMMENT '状态: ACTIVE, ARCHIVED',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='项目表';

-- 项目成员表
CREATE TABLE IF NOT EXISTS `im_project_member` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `project_id` BIGINT NOT NULL COMMENT '项目ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `role` VARCHAR(20) NOT NULL DEFAULT 'MEMBER' COMMENT '角色: OWNER, ADMIN, MEMBER',
    `joined_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '是否删除',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_project_user` (`project_id`, `user_id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='项目成员表';

-- =============================================
-- 文件与附件相关表
-- =============================================

-- 文件表
CREATE TABLE IF NOT EXISTS `im_file` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '文件ID',
    `name` VARCHAR(255) NOT NULL COMMENT '存储文件名',
    `original_name` VARCHAR(255) NOT NULL COMMENT '原始文件名',
    `size` BIGINT NOT NULL COMMENT '文件大小(字节)',
    `type` VARCHAR(100) NOT NULL COMMENT 'MIME类型',
    `path` VARCHAR(500) NOT NULL COMMENT '存储路径',
    `bucket` VARCHAR(100) NOT NULL COMMENT '存储桶',
    `uploader_id` BIGINT NOT NULL COMMENT '上传者ID',
    `status` VARCHAR(20) NOT NULL DEFAULT 'NORMAL' COMMENT '状态: NORMAL, DELETED',
    `md5` VARCHAR(32) DEFAULT NULL COMMENT '文件MD5',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '是否删除',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_uploader_id` (`uploader_id`),
    KEY `idx_md5` (`md5`),
    KEY `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='文件表';

-- 代码片段表
CREATE TABLE IF NOT EXISTS `im_code_snippet` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `message_id` BIGINT NOT NULL COMMENT '消息ID',
    `language` VARCHAR(50) NOT NULL COMMENT '编程语言',
    `code` TEXT NOT NULL COMMENT '代码内容',
    `title` VARCHAR(200) DEFAULT NULL COMMENT '标题',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '是否删除',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_message_id` (`message_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='代码片段表';

-- =============================================
-- 系统与通知相关表
-- =============================================

-- 系统通知表
CREATE TABLE IF NOT EXISTS `im_system_notification` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `type` VARCHAR(50) NOT NULL COMMENT '通知类型',
    `title` VARCHAR(200) NOT NULL COMMENT '标题',
    `content` TEXT NOT NULL COMMENT '内容',
    `target_type` VARCHAR(20) NOT NULL DEFAULT 'ALL' COMMENT '目标类型: ALL, USER, GROUP',
    `target_id` BIGINT DEFAULT NULL COMMENT '目标ID',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_type` (`type`),
    KEY `idx_target` (`target_type`, `target_id`),
    KEY `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统通知表';

-- 表情包表
CREATE TABLE IF NOT EXISTS `im_emoji` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `name` VARCHAR(50) NOT NULL COMMENT '表情名称',
    `url` VARCHAR(255) NOT NULL COMMENT '表情URL',
    `category` VARCHAR(50) DEFAULT 'DEFAULT' COMMENT '分类',
    `sort_order` INT NOT NULL DEFAULT 0 COMMENT '排序',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_category` (`category`),
    KEY `idx_sort_order` (`sort_order`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='表情包表';

-- 快捷回复表
CREATE TABLE IF NOT EXISTS `im_quick_reply` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `content` VARCHAR(500) NOT NULL COMMENT '回复内容',
    `sort_order` INT NOT NULL DEFAULT 0 COMMENT '排序',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_sort_order` (`sort_order`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='快捷回复表';

-- =============================================
-- 开放平台相关表
-- =============================================

-- 接入方应用表
CREATE TABLE IF NOT EXISTS `im_oauth_client` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `client_id` VARCHAR(64) NOT NULL COMMENT '客户端ID',
    `client_secret` VARCHAR(128) NOT NULL COMMENT '客户端密钥',
    `name` VARCHAR(100) NOT NULL COMMENT '应用名称',
    `description` VARCHAR(500) DEFAULT NULL COMMENT '应用描述',
    `logo` VARCHAR(255) DEFAULT NULL COMMENT '应用Logo',
    `homepage_url` VARCHAR(255) DEFAULT NULL COMMENT '官网地址',
    `callback_urls` JSON NOT NULL COMMENT '回调地址列表',
    `owner_id` BIGINT NOT NULL COMMENT '所有者ID',
    `status` VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT '状态: PENDING, APPROVED, REJECTED, DISABLED',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_client_id` (`client_id`),
    KEY `idx_owner_id` (`owner_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='OAuth接入方应用表';

-- 接入方权限表
CREATE TABLE IF NOT EXISTS `im_oauth_client_scope` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `client_id` VARCHAR(64) NOT NULL COMMENT '客户端ID',
    `scope` VARCHAR(50) NOT NULL COMMENT '权限范围',
    `description` VARCHAR(200) DEFAULT NULL COMMENT '权限描述',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_client_scope` (`client_id`, `scope`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='接入方权限表';

-- OAuth 授权码表
CREATE TABLE IF NOT EXISTS `im_oauth_authorization_code` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `code` VARCHAR(64) NOT NULL COMMENT '授权码',
    `client_id` VARCHAR(64) NOT NULL COMMENT '客户端ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `scope` VARCHAR(500) NOT NULL COMMENT '权限范围',
    `redirect_uri` VARCHAR(255) NOT NULL COMMENT '回调地址',
    `expires_at` DATETIME NOT NULL COMMENT '过期时间',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_code` (`code`),
    KEY `idx_client_id` (`client_id`),
    KEY `idx_expires_at` (`expires_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='OAuth授权码表';

-- OAuth 访问令牌表
CREATE TABLE IF NOT EXISTS `im_oauth_access_token` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `access_token` VARCHAR(128) NOT NULL COMMENT '访问令牌',
    `refresh_token` VARCHAR(128) DEFAULT NULL COMMENT '刷新令牌',
    `client_id` VARCHAR(64) NOT NULL COMMENT '客户端ID',
    `user_id` BIGINT DEFAULT NULL COMMENT '用户ID',
    `scope` VARCHAR(500) NOT NULL COMMENT '权限范围',
    `expires_at` DATETIME NOT NULL COMMENT '过期时间',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_access_token` (`access_token`),
    UNIQUE KEY `uk_refresh_token` (`refresh_token`),
    KEY `idx_client_id` (`client_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_expires_at` (`expires_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='OAuth访问令牌表';

-- API 调用日志表
CREATE TABLE IF NOT EXISTS `im_api_call_log` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `client_id` VARCHAR(64) NOT NULL COMMENT '客户端ID',
    `user_id` BIGINT DEFAULT NULL COMMENT '用户ID',
    `api_path` VARCHAR(255) NOT NULL COMMENT 'API路径',
    `method` VARCHAR(10) NOT NULL COMMENT 'HTTP方法',
    `request_params` TEXT COMMENT '请求参数',
    `response_code` INT NOT NULL COMMENT '响应状态码',
    `response_time` INT NOT NULL COMMENT '响应时间(ms)',
    `ip_address` VARCHAR(50) DEFAULT NULL COMMENT 'IP地址',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_client_id` (`client_id`),
    KEY `idx_api_path` (`api_path`),
    KEY `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='API调用日志表';

-- API 调用配额表
CREATE TABLE IF NOT EXISTS `im_api_quota` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `client_id` VARCHAR(64) NOT NULL COMMENT '客户端ID',
    `quota_type` VARCHAR(20) NOT NULL COMMENT '配额类型: DAILY, MONTHLY',
    `max_calls` BIGINT NOT NULL COMMENT '最大调用次数',
    `current_calls` BIGINT NOT NULL DEFAULT 0 COMMENT '当前调用次数',
    `reset_time` DATETIME NOT NULL COMMENT '重置时间',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_client_quota` (`client_id`, `quota_type`),
    KEY `idx_reset_time` (`reset_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='API调用配额表';

-- =============================================
-- 系统配置表
-- =============================================

-- 系统配置表
CREATE TABLE IF NOT EXISTS `im_system_config` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `config_key` VARCHAR(100) NOT NULL COMMENT '配置键',
    `config_value` TEXT NOT NULL COMMENT '配置值',
    `description` VARCHAR(500) DEFAULT NULL COMMENT '配置描述',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_config_key` (`config_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统配置表';

-- 敏感词表
CREATE TABLE IF NOT EXISTS `im_sensitive_word` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `word` VARCHAR(100) NOT NULL COMMENT '敏感词',
    `category` VARCHAR(50) NOT NULL DEFAULT 'DEFAULT' COMMENT '分类',
    `level` TINYINT NOT NULL DEFAULT 1 COMMENT '级别: 1-轻度, 2-中度, 3-重度',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 0-禁用, 1-启用',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_word` (`word`),
    KEY `idx_category` (`category`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='敏感词表';

-- =============================================
-- 初始数据
-- =============================================

-- 默认系统配置
INSERT INTO `im_system_config` (`config_key`, `config_value`, `description`) VALUES
('max_file_size', '104857600', '最大文件上传大小(字节), 默认100MB'),
('max_group_members', '500', '群组最大成员数'),
('message_recall_time', '120', '消息撤回时限(秒)'),
('allow_register', 'true', '是否允许注册'),
('require_email_verify', 'false', '是否需要邮箱验证'),
('sensitive_word_filter', 'true', '是否启用敏感词过滤');

-- 默认管理员账号 (密码: admin123)
INSERT INTO `im_user` (`username`, `password`, `nickname`, `email`, `status`) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6ZVhm', '系统管理员', 'admin@im.local', 1);

SET FOREIGN_KEY_CHECKS = 1;
