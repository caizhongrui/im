package com.im.admin.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 文件详情响应
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FileDetailResponse {

    /**
     * ID
     */
    private Long id;

    /**
     * 存储文件名
     */
    private String name;

    /**
     * 原始文件名
     */
    private String originalName;

    /**
     * 文件大小（字节）
     */
    private Long size;

    /**
     * 文件MIME类型
     */
    private String type;

    /**
     * 存储路径
     */
    private String path;

    /**
     * MinIO桶名
     */
    private String bucket;

    /**
     * 上传者ID
     */
    private Long uploaderId;

    /**
     * 上传者用户名
     */
    private String uploaderName;

    /**
     * 文件状态
     */
    private String status;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 预览URL
     */
    private String previewUrl;
}
