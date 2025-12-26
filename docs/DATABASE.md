# 数据库设计文档

## 概述

本系统使用 MySQL 8.0+ 作为主数据库，采用 InnoDB 引擎，字符集 utf8mb4。

## ER 图

```
┌──────────────┐     ┌──────────────────┐     ┌──────────────┐
│   im_user    │     │  im_conversation │     │   im_group   │
├──────────────┤     ├──────────────────┤     ├──────────────┤
│ id           │     │ id               │     │ id           │
│ username     │     │ type             │◀────│ conversation │
│ password     │     │ name             │     │ _id          │
│ nickname     │     │ avatar           │     │ name         │
│ avatar       │     │ owner_id         │     │ avatar       │
│ email        │     │ last_message_id  │     │ owner_id     │
│ phone        │     │ last_message_time│     │ project_id   │
│ status       │     └────────┬─────────┘     └──────────────┘
└──────┬───────┘              │
       │                      │
       │         ┌────────────┴───────────┐
       │         │                        │
       │    ┌────▼─────────────┐    ┌─────▼──────────┐
       │    │ im_conversation  │    │   im_message   │
       │    │     _member      │    ├────────────────┤
       │    ├──────────────────┤    │ id             │
       └────▶ user_id          │    │ conversation_id│
            │ conversation_id  │    │ sender_id      │
            │ role             │    │ type           │
            │ unread_count     │    │ content        │
            │ is_pinned        │    │ reply_to_id    │
            │ is_muted         │    │ at_user_ids    │
            └──────────────────┘    │ status         │
                                    │ send_time      │
                                    └────────────────┘
```

## 表结构详解

### 1. 用户表 (im_user)

```sql
CREATE TABLE `im_user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `username` VARCHAR(50) NOT NULL COMMENT '用户名',
    `password` VARCHAR(100) NOT NULL COMMENT '密码（BCrypt加密）',
    `nickname` VARCHAR(50) COMMENT '昵称',
    `avatar` VARCHAR(255) COMMENT '头像URL',
    `email` VARCHAR(100) COMMENT '邮箱',
    `phone` VARCHAR(20) COMMENT '手机号',
    `status` VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' COMMENT '状态：ACTIVE-正常,DISABLED-禁用',
    `last_login_time` DATETIME COMMENT '最后登录时间',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '是否删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`),
    KEY `idx_phone` (`phone`),
    KEY `idx_email` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';
```

**字段说明**
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 用户ID，自增主键 |
| username | VARCHAR(50) | 登录用户名，唯一 |
| password | VARCHAR(100) | BCrypt 加密密码 |
| nickname | VARCHAR(50) | 显示昵称 |
| avatar | VARCHAR(255) | 头像 URL |
| status | VARCHAR(20) | ACTIVE/DISABLED |

### 2. 用户设置表 (im_user_setting)

```sql
CREATE TABLE `im_user_setting` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `notification_enabled` TINYINT NOT NULL DEFAULT 1 COMMENT '是否开启通知',
    `sound_enabled` TINYINT NOT NULL DEFAULT 1 COMMENT '是否开启声音',
    `desktop_notification` TINYINT NOT NULL DEFAULT 1 COMMENT '是否开启桌面通知',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户设置表';
```

### 3. 会话表 (im_conversation)

```sql
CREATE TABLE `im_conversation` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `type` VARCHAR(20) NOT NULL COMMENT '类型：PRIVATE-私聊,GROUP-群聊,PROJECT-项目群',
    `name` VARCHAR(100) COMMENT '会话名称（群聊时使用）',
    `avatar` VARCHAR(255) COMMENT '会话头像',
    `owner_id` BIGINT COMMENT '群主ID',
    `last_message_id` BIGINT COMMENT '最后一条消息ID',
    `last_message_time` DATETIME COMMENT '最后消息时间',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted` TINYINT NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_type` (`type`),
    KEY `idx_last_message_time` (`last_message_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会话表';
```

**会话类型说明**
| 类型 | 说明 |
|------|------|
| PRIVATE | 私聊会话，两人 |
| GROUP | 普通群聊 |
| PROJECT | 项目关联群组 |

### 4. 会话成员表 (im_conversation_member)

```sql
CREATE TABLE `im_conversation_member` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `conversation_id` BIGINT NOT NULL COMMENT '会话ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `role` VARCHAR(20) NOT NULL DEFAULT 'MEMBER' COMMENT '角色：OWNER-群主,ADMIN-管理员,MEMBER-成员',
    `nickname` VARCHAR(50) COMMENT '群内昵称',
    `join_time` DATETIME NOT NULL COMMENT '加入时间',
    `is_muted` TINYINT NOT NULL DEFAULT 0 COMMENT '是否静音',
    `is_pinned` TINYINT NOT NULL DEFAULT 0 COMMENT '是否置顶',
    `unread_count` INT NOT NULL DEFAULT 0 COMMENT '未读消息数',
    `last_read_message_id` BIGINT COMMENT '最后已读消息ID',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted` TINYINT NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_conversation_user` (`conversation_id`, `user_id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会话成员表';
```

**角色说明**
| 角色 | 权限 |
|------|------|
| OWNER | 群主，所有权限 |
| ADMIN | 管理员，管理成员/公告 |
| MEMBER | 普通成员 |

### 5. 消息表 (im_message)

```sql
CREATE TABLE `im_message` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `conversation_id` BIGINT NOT NULL COMMENT '会话ID',
    `sender_id` BIGINT NOT NULL COMMENT '发送者ID',
    `type` VARCHAR(20) NOT NULL COMMENT '消息类型',
    `content` TEXT NOT NULL COMMENT '消息内容',
    `reply_to_id` BIGINT COMMENT '回复消息ID',
    `at_user_ids` JSON COMMENT '@用户ID列表',
    `status` VARCHAR(20) NOT NULL DEFAULT 'SENT' COMMENT '消息状态',
    `send_time` DATETIME NOT NULL COMMENT '发送时间',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted` TINYINT NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_conversation_id` (`conversation_id`),
    KEY `idx_sender_id` (`sender_id`),
    KEY `idx_send_time` (`send_time`),
    KEY `idx_conversation_send_time` (`conversation_id`, `send_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='消息表';
```

**消息类型**
| 类型 | 说明 | content 格式 |
|------|------|--------------|
| TEXT | 文本 | 纯文本 |
| IMAGE | 图片 | `{"url":"...", "width":100, "height":100}` |
| FILE | 文件 | `{"url":"...", "name":"...", "size":1024}` |
| CODE | 代码 | `{"language":"java", "code":"..."}` |
| SYSTEM | 系统消息 | 纯文本 |

**消息状态**
| 状态 | 说明 |
|------|------|
| SENDING | 发送中 |
| SENT | 已发送 |
| DELIVERED | 已送达 |
| READ | 已读 |
| REVOKED | 已撤回 |
| FAILED | 发送失败 |

### 6. 消息已读状态表 (im_message_read)

```sql
CREATE TABLE `im_message_read` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `message_id` BIGINT NOT NULL COMMENT '消息ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `read_time` DATETIME NOT NULL COMMENT '阅读时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_message_user` (`message_id`, `user_id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='消息已读状态表';
```

### 7. 群组表 (im_group)

```sql
CREATE TABLE `im_group` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `name` VARCHAR(100) NOT NULL COMMENT '群名称',
    `avatar` VARCHAR(255) COMMENT '群头像',
    `description` VARCHAR(500) COMMENT '群描述',
    `owner_id` BIGINT NOT NULL COMMENT '群主ID',
    `type` VARCHAR(20) NOT NULL DEFAULT 'NORMAL' COMMENT '类型：NORMAL-普通群,PROJECT-项目群',
    `max_members` INT NOT NULL DEFAULT 500 COMMENT '最大成员数',
    `project_id` BIGINT COMMENT '关联项目ID',
    `conversation_id` BIGINT NOT NULL COMMENT '关联会话ID',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted` TINYINT NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_owner_id` (`owner_id`),
    KEY `idx_conversation_id` (`conversation_id`),
    KEY `idx_project_id` (`project_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='群组表';
```

### 8. 群公告表 (im_group_announcement)

```sql
CREATE TABLE `im_group_announcement` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `group_id` BIGINT NOT NULL COMMENT '群组ID',
    `content` TEXT NOT NULL COMMENT '公告内容',
    `publisher_id` BIGINT NOT NULL COMMENT '发布者ID',
    `is_pinned` TINYINT NOT NULL DEFAULT 0 COMMENT '是否置顶',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted` TINYINT NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_group_id` (`group_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='群公告表';
```

### 9. 项目表 (im_project)

```sql
CREATE TABLE `im_project` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `name` VARCHAR(100) NOT NULL COMMENT '项目名称',
    `description` TEXT COMMENT '项目描述',
    `status` VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' COMMENT '状态',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted` TINYINT NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='项目表';
```

### 10. 项目成员表 (im_project_member)

```sql
CREATE TABLE `im_project_member` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `project_id` BIGINT NOT NULL COMMENT '项目ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `role` VARCHAR(20) NOT NULL DEFAULT 'MEMBER' COMMENT '角色',
    `joined_at` DATETIME NOT NULL COMMENT '加入时间',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_project_user` (`project_id`, `user_id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='项目成员表';
```

### 11. 文件表 (im_file)

```sql
CREATE TABLE `im_file` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `name` VARCHAR(255) NOT NULL COMMENT '存储文件名',
    `original_name` VARCHAR(255) NOT NULL COMMENT '原始文件名',
    `size` BIGINT NOT NULL COMMENT '文件大小（字节）',
    `type` VARCHAR(100) COMMENT '文件MIME类型',
    `path` VARCHAR(500) NOT NULL COMMENT '存储路径',
    `bucket` VARCHAR(100) NOT NULL COMMENT 'MinIO桶名',
    `uploader_id` BIGINT NOT NULL COMMENT '上传者ID',
    `status` VARCHAR(20) NOT NULL DEFAULT 'UPLOADED' COMMENT '状态',
    `md5` VARCHAR(32) COMMENT '文件MD5',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_uploader_id` (`uploader_id`),
    KEY `idx_md5` (`md5`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文件表';
```

### 12. 代码片段表 (im_code_snippet)

```sql
CREATE TABLE `im_code_snippet` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `message_id` BIGINT NOT NULL COMMENT '消息ID',
    `language` VARCHAR(50) NOT NULL COMMENT '编程语言',
    `code` TEXT NOT NULL COMMENT '代码内容',
    `title` VARCHAR(200) COMMENT '标题',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_message_id` (`message_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='代码片段表';
```

### 13. 系统通知表 (im_system_notification)

```sql
CREATE TABLE `im_system_notification` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `type` VARCHAR(50) NOT NULL COMMENT '通知类型',
    `title` VARCHAR(200) NOT NULL COMMENT '标题',
    `content` TEXT NOT NULL COMMENT '内容',
    `target_type` VARCHAR(20) NOT NULL COMMENT '目标类型：ALL-全部,USER-指定用户',
    `target_id` BIGINT COMMENT '目标ID',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_type` (`type`),
    KEY `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统通知表';
```

### 14. OAuth 接入方表 (im_oauth_client)

```sql
CREATE TABLE `im_oauth_client` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `client_id` VARCHAR(100) NOT NULL COMMENT '客户端ID',
    `client_secret` VARCHAR(200) NOT NULL COMMENT '客户端密钥',
    `name` VARCHAR(100) NOT NULL COMMENT '应用名称',
    `description` TEXT COMMENT '应用描述',
    `logo` VARCHAR(255) COMMENT 'Logo URL',
    `homepage_url` VARCHAR(255) COMMENT '主页URL',
    `callback_urls` JSON COMMENT '回调URL列表',
    `owner_id` BIGINT NOT NULL COMMENT '所有者ID',
    `status` VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT '状态',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_client_id` (`client_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='OAuth接入方表';
```

### 15. OAuth 访问令牌表 (im_oauth_access_token)

```sql
CREATE TABLE `im_oauth_access_token` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `access_token` VARCHAR(500) NOT NULL COMMENT '访问令牌',
    `refresh_token` VARCHAR(500) COMMENT '刷新令牌',
    `client_id` VARCHAR(100) NOT NULL COMMENT '客户端ID',
    `user_id` BIGINT COMMENT '用户ID',
    `scope` VARCHAR(500) COMMENT '权限范围',
    `expires_at` DATETIME NOT NULL COMMENT '过期时间',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_access_token` (`access_token`(100)),
    KEY `idx_client_id` (`client_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='OAuth访问令牌表';
```

### 16. API 调用日志表 (im_api_call_log)

```sql
CREATE TABLE `im_api_call_log` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `client_id` VARCHAR(100) NOT NULL COMMENT '客户端ID',
    `user_id` BIGINT COMMENT '用户ID',
    `api_path` VARCHAR(255) NOT NULL COMMENT 'API路径',
    `method` VARCHAR(10) NOT NULL COMMENT '请求方法',
    `request_params` TEXT COMMENT '请求参数',
    `response_code` INT NOT NULL COMMENT '响应码',
    `response_time` INT NOT NULL COMMENT '响应时间(ms)',
    `ip_address` VARCHAR(50) COMMENT 'IP地址',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_client_id` (`client_id`),
    KEY `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='API调用日志表';
```

## 索引优化建议

### 高频查询索引

1. **会话列表查询**
```sql
-- 用户会话列表（按置顶、最后消息时间排序）
ALTER TABLE im_conversation_member
ADD INDEX idx_user_pinned_time (user_id, is_pinned, conversation_id);
```

2. **消息列表查询**
```sql
-- 会话消息列表（分页）
ALTER TABLE im_message
ADD INDEX idx_conv_id_deleted (conversation_id, deleted, id DESC);
```

3. **群组成员查询**
```sql
-- 按角色排序的成员列表
ALTER TABLE im_conversation_member
ADD INDEX idx_conv_role (conversation_id, role, user_id);
```

## 分表策略

### 消息表分表

当消息量达到千万级别时，建议按时间分表：

```sql
-- 按月分表
im_message_202401
im_message_202402
...
```

或按会话ID取模分表：

```sql
-- 按会话ID分表（4表）
im_message_0  -- conversation_id % 4 = 0
im_message_1  -- conversation_id % 4 = 1
im_message_2  -- conversation_id % 4 = 2
im_message_3  -- conversation_id % 4 = 3
```
