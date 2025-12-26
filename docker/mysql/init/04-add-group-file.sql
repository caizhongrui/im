-- 群组共享文件表
-- 用于存储群组中共享的文件信息

CREATE TABLE IF NOT EXISTS `im_group_file` (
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
