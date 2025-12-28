-- IM 即时通信系统数据库初始化脚本
-- 数据库: MySQL 8.0+
-- 字符集: utf8mb4

-- 创建数据库
CREATE DATABASE IF NOT EXISTS im_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE im_db;

-- ============================================
-- 用户相关表
-- ============================================

-- 用户表
CREATE TABLE IF NOT EXISTS im_user (
    id BIGINT PRIMARY KEY COMMENT '用户ID',
    username VARCHAR(50) NOT NULL COMMENT '用户名',
    password VARCHAR(100) NOT NULL COMMENT '密码',
    nickname VARCHAR(50) NOT NULL COMMENT '昵称',
    avatar VARCHAR(255) DEFAULT '' COMMENT '头像URL',
    email VARCHAR(100) DEFAULT '' COMMENT '邮箱',
    phone VARCHAR(20) DEFAULT '' COMMENT '手机号',
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' COMMENT '状态: ACTIVE-正常, DISABLED-禁用',
    last_login_time DATETIME COMMENT '最后登录时间',
    last_login_ip VARCHAR(50) DEFAULT '' COMMENT '最后登录IP',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT(1) NOT NULL DEFAULT 0 COMMENT '删除标记',
    UNIQUE KEY uk_username (username),
    KEY idx_email (email),
    KEY idx_phone (phone),
    KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- 用户设置表
CREATE TABLE IF NOT EXISTS im_user_setting (
    id BIGINT PRIMARY KEY COMMENT 'ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    notification_enabled TINYINT(1) DEFAULT 1 COMMENT '通知开关',
    sound_enabled TINYINT(1) DEFAULT 1 COMMENT '声音开关',
    desktop_notification TINYINT(1) DEFAULT 1 COMMENT '桌面通知',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户设置表';

-- ============================================
-- 会话相关表
-- ============================================

-- 会话表
CREATE TABLE IF NOT EXISTS im_conversation (
    id BIGINT PRIMARY KEY COMMENT '会话ID',
    type VARCHAR(20) NOT NULL COMMENT '类型: PRIVATE-私聊, GROUP-群聊, PROJECT-项目群',
    name VARCHAR(100) DEFAULT '' COMMENT '会话名称',
    avatar VARCHAR(255) DEFAULT '' COMMENT '头像',
    owner_id BIGINT COMMENT '创建者ID',
    last_message_id BIGINT COMMENT '最后消息ID',
    last_message_time DATETIME COMMENT '最后消息时间',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT(1) NOT NULL DEFAULT 0 COMMENT '删除标记',
    KEY idx_type (type),
    KEY idx_owner (owner_id),
    KEY idx_last_message_time (last_message_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='会话表';

-- 会话成员表
CREATE TABLE IF NOT EXISTS im_conversation_member (
    id BIGINT PRIMARY KEY COMMENT 'ID',
    conversation_id BIGINT NOT NULL COMMENT '会话ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    role VARCHAR(20) DEFAULT 'MEMBER' COMMENT '角色: OWNER-群主, ADMIN-管理员, MEMBER-成员',
    nickname VARCHAR(50) DEFAULT '' COMMENT '群内昵称',
    join_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '加入时间',
    is_muted TINYINT(1) DEFAULT 0 COMMENT '是否免打扰',
    is_pinned TINYINT(1) DEFAULT 0 COMMENT '是否置顶',
    unread_count INT DEFAULT 0 COMMENT '未读消息数',
    last_read_message_id BIGINT DEFAULT 0 COMMENT '最后已读消息ID',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    deleted TINYINT(1) NOT NULL DEFAULT 0 COMMENT '删除标记',
    UNIQUE KEY uk_conversation_user (conversation_id, user_id),
    KEY idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='会话成员表';

-- ============================================
-- 消息相关表
-- ============================================

-- 消息表
CREATE TABLE IF NOT EXISTS im_message (
    id BIGINT PRIMARY KEY COMMENT '消息ID',
    conversation_id BIGINT NOT NULL COMMENT '会话ID',
    sender_id BIGINT NOT NULL COMMENT '发送者ID',
    type VARCHAR(20) NOT NULL COMMENT '类型: TEXT-文本, IMAGE-图片, FILE-文件, CODE-代码, SYSTEM-系统',
    content TEXT COMMENT '消息内容',
    reply_to_id BIGINT COMMENT '回复消息ID',
    at_user_ids JSON COMMENT '@用户ID列表',
    status VARCHAR(20) DEFAULT 'SENT' COMMENT '状态: SENDING-发送中, SENT-已发送, DELIVERED-已送达, READ-已读, REVOKED-已撤回',
    send_time DATETIME NOT NULL COMMENT '发送时间',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT(1) NOT NULL DEFAULT 0 COMMENT '删除标记',
    KEY idx_conversation (conversation_id),
    KEY idx_sender (sender_id),
    KEY idx_send_time (send_time),
    KEY idx_conversation_time (conversation_id, send_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='消息表';

-- 消息已读状态表
CREATE TABLE IF NOT EXISTS im_message_read (
    id BIGINT PRIMARY KEY COMMENT 'ID',
    message_id BIGINT NOT NULL COMMENT '消息ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    read_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '已读时间',
    UNIQUE KEY uk_message_user (message_id, user_id),
    KEY idx_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='消息已读状态表';

-- ============================================
-- 群组相关表
-- ============================================

-- 群组表
CREATE TABLE IF NOT EXISTS im_group (
    id BIGINT PRIMARY KEY COMMENT '群组ID',
    name VARCHAR(100) NOT NULL COMMENT '群名称',
    avatar VARCHAR(255) DEFAULT '' COMMENT '群头像',
    description VARCHAR(500) DEFAULT '' COMMENT '群描述',
    owner_id BIGINT NOT NULL COMMENT '群主ID',
    type VARCHAR(20) DEFAULT 'NORMAL' COMMENT '类型: NORMAL-普通群, PROJECT-项目群',
    max_members INT DEFAULT 500 COMMENT '最大成员数',
    member_count INT DEFAULT 0 COMMENT '当前成员数',
    project_id BIGINT COMMENT '关联项目ID',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT(1) NOT NULL DEFAULT 0 COMMENT '删除标记',
    KEY idx_owner (owner_id),
    KEY idx_project (project_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='群组表';

-- 群公告表
CREATE TABLE IF NOT EXISTS im_group_announcement (
    id BIGINT PRIMARY KEY COMMENT 'ID',
    group_id BIGINT NOT NULL COMMENT '群组ID',
    content TEXT NOT NULL COMMENT '公告内容',
    publisher_id BIGINT NOT NULL COMMENT '发布者ID',
    is_pinned TINYINT(1) DEFAULT 0 COMMENT '是否置顶',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    KEY idx_group (group_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='群公告表';

-- 群组共享文件表
CREATE TABLE IF NOT EXISTS im_group_file (
    id BIGINT PRIMARY KEY COMMENT 'ID',
    group_id BIGINT NOT NULL COMMENT '群组ID',
    file_id BIGINT NOT NULL COMMENT '文件ID（关联im_file表）',
    uploader_id BIGINT NOT NULL COMMENT '上传者ID',
    description VARCHAR(255) DEFAULT NULL COMMENT '文件描述',
    download_count INT NOT NULL DEFAULT 0 COMMENT '下载次数',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT(1) NOT NULL DEFAULT 0 COMMENT '删除标记',
    KEY idx_group_id (group_id),
    KEY idx_uploader_id (uploader_id),
    KEY idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='群组共享文件表';

-- ============================================
-- 项目相关表
-- ============================================

-- 项目表
CREATE TABLE IF NOT EXISTS im_project (
    id BIGINT PRIMARY KEY COMMENT '项目ID',
    name VARCHAR(100) NOT NULL COMMENT '项目名称',
    description VARCHAR(500) DEFAULT '' COMMENT '项目描述',
    status VARCHAR(20) DEFAULT 'ACTIVE' COMMENT '状态: ACTIVE-进行中, ARCHIVED-已归档',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT(1) NOT NULL DEFAULT 0 COMMENT '删除标记'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='项目表';

-- 项目成员表
CREATE TABLE IF NOT EXISTS im_project_member (
    id BIGINT PRIMARY KEY COMMENT 'ID',
    project_id BIGINT NOT NULL COMMENT '项目ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    role VARCHAR(20) DEFAULT 'MEMBER' COMMENT '角色: OWNER-负责人, ADMIN-管理员, MEMBER-成员',
    joined_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '加入时间',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_project_user (project_id, user_id),
    KEY idx_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='项目成员表';

-- ============================================
-- 文件相关表
-- ============================================

-- 文件表
CREATE TABLE IF NOT EXISTS im_file (
    id BIGINT PRIMARY KEY COMMENT '文件ID',
    name VARCHAR(255) NOT NULL COMMENT '存储文件名',
    original_name VARCHAR(255) NOT NULL COMMENT '原始文件名',
    size BIGINT NOT NULL COMMENT '文件大小(字节)',
    type VARCHAR(100) COMMENT '文件MIME类型',
    path VARCHAR(500) NOT NULL COMMENT '存储路径',
    bucket VARCHAR(100) DEFAULT 'im-files' COMMENT '存储桶',
    uploader_id BIGINT NOT NULL COMMENT '上传者ID',
    status VARCHAR(20) DEFAULT 'UPLOADED' COMMENT '状态: UPLOADING-上传中, UPLOADED-已上传, FAILED-失败',
    md5 VARCHAR(64) COMMENT '文件MD5',
    total_chunks INT DEFAULT 1 COMMENT '分片总数',
    uploaded_chunks INT DEFAULT 0 COMMENT '已上传分片数',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT(1) NOT NULL DEFAULT 0 COMMENT '删除标记',
    KEY idx_uploader (uploader_id),
    KEY idx_md5 (md5)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='文件表';

-- 代码片段表
CREATE TABLE IF NOT EXISTS im_code_snippet (
    id BIGINT PRIMARY KEY COMMENT 'ID',
    message_id BIGINT NOT NULL COMMENT '消息ID',
    language VARCHAR(50) NOT NULL COMMENT '编程语言',
    code TEXT NOT NULL COMMENT '代码内容',
    title VARCHAR(100) DEFAULT '' COMMENT '标题',
    file_name VARCHAR(255) DEFAULT '' COMMENT '文件名',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT(1) NOT NULL DEFAULT 0 COMMENT '删除标记',
    KEY idx_message (message_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='代码片段表';

-- @提醒记录表
CREATE TABLE IF NOT EXISTS im_mention_record (
    id BIGINT PRIMARY KEY COMMENT 'ID',
    conversation_id BIGINT NOT NULL COMMENT '会话ID',
    message_id BIGINT NOT NULL COMMENT '消息ID',
    mentioned_user_id BIGINT NOT NULL COMMENT '被@的用户ID',
    sender_id BIGINT NOT NULL COMMENT '发送者ID',
    is_read TINYINT(1) DEFAULT 0 COMMENT '是否已读',
    read_time DATETIME COMMENT '阅读时间',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT(1) NOT NULL DEFAULT 0 COMMENT '删除标记',
    KEY idx_mentioned_user (mentioned_user_id),
    KEY idx_message (message_id),
    KEY idx_conversation (conversation_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='@提醒记录表';

-- ============================================
-- 设备会话表（多端同步）
-- ============================================

-- 设备会话表
CREATE TABLE IF NOT EXISTS im_device_session (
    id BIGINT PRIMARY KEY COMMENT 'ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    device_id VARCHAR(100) NOT NULL COMMENT '设备ID',
    device_type VARCHAR(20) DEFAULT 'WEB' COMMENT '设备类型: WEB-网页, DESKTOP-桌面, MOBILE-移动, API-接口',
    device_name VARCHAR(100) DEFAULT '' COMMENT '设备名称',
    last_sync_message_id BIGINT DEFAULT 0 COMMENT '最后同步的消息ID',
    last_sync_time DATETIME COMMENT '最后同步时间',
    last_active_time DATETIME COMMENT '最后活跃时间',
    is_online TINYINT(1) DEFAULT 0 COMMENT '是否在线',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_user_device (user_id, device_id),
    KEY idx_user_id (user_id),
    KEY idx_is_online (is_online)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='设备会话表';

-- ============================================
-- 系统相关表
-- ============================================

-- 系统通知表
CREATE TABLE IF NOT EXISTS im_system_notification (
    id BIGINT PRIMARY KEY COMMENT 'ID',
    type VARCHAR(50) NOT NULL COMMENT '类型',
    title VARCHAR(200) NOT NULL COMMENT '标题',
    content TEXT COMMENT '内容',
    target_type VARCHAR(20) DEFAULT 'ALL' COMMENT '目标类型: ALL-全体, USER-指定用户, GROUP-指定群',
    target_id BIGINT COMMENT '目标ID',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    KEY idx_type (type),
    KEY idx_created (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统通知表';

-- 表情包表
CREATE TABLE IF NOT EXISTS im_emoji (
    id BIGINT PRIMARY KEY COMMENT 'ID',
    name VARCHAR(50) NOT NULL COMMENT '表情名称',
    url VARCHAR(255) NOT NULL COMMENT '表情URL',
    category VARCHAR(50) DEFAULT 'default' COMMENT '分类',
    sort_order INT DEFAULT 0 COMMENT '排序',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    KEY idx_category (category)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='表情包表';

-- 快捷回复表
CREATE TABLE IF NOT EXISTS im_quick_reply (
    id BIGINT PRIMARY KEY COMMENT 'ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    content VARCHAR(500) NOT NULL COMMENT '回复内容',
    sort_order INT DEFAULT 0 COMMENT '排序',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    KEY idx_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='快捷回复表';

-- ============================================
-- 开放平台相关表
-- ============================================

-- 接入方应用表
CREATE TABLE IF NOT EXISTS im_oauth_client (
    id BIGINT PRIMARY KEY COMMENT 'ID',
    client_id VARCHAR(64) NOT NULL COMMENT '应用ID',
    client_secret VARCHAR(128) NOT NULL COMMENT '应用密钥',
    name VARCHAR(100) NOT NULL COMMENT '应用名称',
    description VARCHAR(500) DEFAULT '' COMMENT '应用描述',
    logo VARCHAR(255) DEFAULT '' COMMENT 'Logo URL',
    homepage_url VARCHAR(255) DEFAULT '' COMMENT '主页URL',
    callback_urls JSON COMMENT '回调URL列表',
    owner_id BIGINT NOT NULL COMMENT '所有者ID',
    status VARCHAR(20) DEFAULT 'PENDING' COMMENT '状态: PENDING-待审核, APPROVED-已通过, REJECTED-已拒绝, DISABLED-已禁用',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_client_id (client_id),
    KEY idx_owner (owner_id),
    KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='OAuth应用表';

-- 接入方权限表
CREATE TABLE IF NOT EXISTS im_oauth_client_scope (
    id BIGINT PRIMARY KEY COMMENT 'ID',
    client_id VARCHAR(64) NOT NULL COMMENT '应用ID',
    scope VARCHAR(50) NOT NULL COMMENT '权限范围',
    description VARCHAR(200) DEFAULT '' COMMENT '描述',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_client_scope (client_id, scope)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='OAuth权限表';

-- OAuth授权码表
CREATE TABLE IF NOT EXISTS im_oauth_authorization_code (
    id BIGINT PRIMARY KEY COMMENT 'ID',
    code VARCHAR(64) NOT NULL COMMENT '授权码',
    client_id VARCHAR(64) NOT NULL COMMENT '应用ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    scope VARCHAR(500) COMMENT '权限范围',
    redirect_uri VARCHAR(255) NOT NULL COMMENT '回调地址',
    expires_at DATETIME NOT NULL COMMENT '过期时间',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_code (code),
    KEY idx_client (client_id),
    KEY idx_expires (expires_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='OAuth授权码表';

-- OAuth访问令牌表
CREATE TABLE IF NOT EXISTS im_oauth_access_token (
    id BIGINT PRIMARY KEY COMMENT 'ID',
    access_token VARCHAR(256) NOT NULL COMMENT '访问令牌',
    refresh_token VARCHAR(256) COMMENT '刷新令牌',
    client_id VARCHAR(64) NOT NULL COMMENT '应用ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    scope VARCHAR(500) COMMENT '权限范围',
    expires_at DATETIME NOT NULL COMMENT '过期时间',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_access_token (access_token),
    KEY idx_refresh_token (refresh_token),
    KEY idx_client (client_id),
    KEY idx_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='OAuth令牌表';

-- API调用日志表
CREATE TABLE IF NOT EXISTS im_api_call_log (
    id BIGINT PRIMARY KEY COMMENT 'ID',
    client_id VARCHAR(64) NOT NULL COMMENT '应用ID',
    user_id BIGINT COMMENT '用户ID',
    api_path VARCHAR(255) NOT NULL COMMENT 'API路径',
    method VARCHAR(10) NOT NULL COMMENT '请求方法',
    request_params TEXT COMMENT '请求参数',
    response_code INT COMMENT '响应码',
    response_time INT COMMENT '响应时间(ms)',
    ip_address VARCHAR(50) COMMENT 'IP地址',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    KEY idx_client (client_id),
    KEY idx_created (created_at),
    KEY idx_api_path (api_path)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='API调用日志表';

-- API调用配额表
CREATE TABLE IF NOT EXISTS im_api_quota (
    id BIGINT PRIMARY KEY COMMENT 'ID',
    client_id VARCHAR(64) NOT NULL COMMENT '应用ID',
    quota_type VARCHAR(20) NOT NULL COMMENT '配额类型: DAILY-每日, MONTHLY-每月',
    max_calls BIGINT NOT NULL COMMENT '最大调用次数',
    current_calls BIGINT DEFAULT 0 COMMENT '当前调用次数',
    reset_time DATETIME NOT NULL COMMENT '重置时间',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_client_type (client_id, quota_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='API配额表';

-- Webhook配置表
CREATE TABLE IF NOT EXISTS im_webhook_config (
    id BIGINT PRIMARY KEY COMMENT 'ID',
    client_id VARCHAR(64) NOT NULL COMMENT '应用ID',
    url VARCHAR(500) NOT NULL COMMENT 'Webhook URL',
    secret VARCHAR(128) NOT NULL COMMENT '签名密钥',
    events JSON COMMENT '订阅的事件类型列表',
    enabled TINYINT(1) DEFAULT 1 COMMENT '是否启用',
    retry_count INT DEFAULT 3 COMMENT '重试次数',
    timeout INT DEFAULT 10 COMMENT '超时时间(秒)',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    KEY idx_client_id (client_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Webhook配置表';

-- ============================================
-- 系统配置相关表
-- ============================================

-- 系统配置表
CREATE TABLE IF NOT EXISTS im_system_config (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    config_key VARCHAR(100) NOT NULL COMMENT '配置键',
    config_value TEXT COMMENT '配置值',
    value_type VARCHAR(20) DEFAULT 'string' COMMENT '值类型: string, number, boolean, json',
    config_group VARCHAR(50) DEFAULT 'general' COMMENT '配置分组',
    description VARCHAR(500) DEFAULT '' COMMENT '描述',
    is_system TINYINT(1) DEFAULT 0 COMMENT '是否系统配置（不可删除）',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_config_key (config_key),
    KEY idx_config_group (config_group)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统配置表';

-- 敏感词表
CREATE TABLE IF NOT EXISTS im_sensitive_word (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    word VARCHAR(100) NOT NULL COMMENT '敏感词',
    category VARCHAR(20) DEFAULT 'other' COMMENT '分类: politics, porn, ads, abuse, other',
    handle_type VARCHAR(20) DEFAULT 'replace' COMMENT '处理方式: replace-替换, block-阻止, warn-警告',
    replacement VARCHAR(100) DEFAULT '***' COMMENT '替换内容',
    enabled TINYINT(1) DEFAULT 1 COMMENT '是否启用',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    deleted TINYINT(1) NOT NULL DEFAULT 0 COMMENT '删除标记',
    UNIQUE KEY uk_word (word),
    KEY idx_category (category),
    KEY idx_enabled (enabled)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='敏感词表';

-- ============================================
-- 初始数据
-- ============================================

-- 插入管理员用户 (密码: admin123)
INSERT INTO im_user (id, username, password, nickname, status) VALUES
(1, 'admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iKHKQn4ER9FFzFz9LxTc0.wvQHK.', '系统管理员', 'ACTIVE');

-- 插入默认系统配置
INSERT INTO im_system_config (config_key, config_value, value_type, config_group, description, is_system) VALUES
('site.name', 'IM即时通信', 'string', 'site', '站点名称', 1),
('site.description', '企业级即时通信系统', 'string', 'site', '站点描述', 1),
('message.max_length', '10000', 'number', 'message', '消息最大长度', 1),
('message.revoke_timeout', '120', 'number', 'message', '消息撤回超时(秒)', 1),
('file.max_size', '104857600', 'number', 'file', '文件最大大小(字节)', 1),
('file.allowed_types', 'image/*,video/*,audio/*,application/pdf,application/msword,application/vnd.ms-excel,application/zip', 'string', 'file', '允许的文件类型', 1),
('group.max_members', '500', 'number', 'group', '群组最大成员数', 1),
('sensitive.enabled', 'true', 'boolean', 'sensitive', '是否启用敏感词过滤', 1),
('notification.enabled', 'true', 'boolean', 'notification', '是否启用系统通知', 1);
