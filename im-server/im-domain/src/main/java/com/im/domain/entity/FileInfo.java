package com.im.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.im.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 文件信息实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("im_file")
public class FileInfo extends BaseEntity {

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
     * 文件状态
     */
    private String status;

    /**
     * 文件MD5
     */
    private String md5;

    /**
     * 分片总数（大文件分片上传时使用）
     */
    private Integer totalChunks;

    /**
     * 已上传分片数
     */
    private Integer uploadedChunks;

    // 文件状态常量
    public static final String STATUS_UPLOADING = "UPLOADING";   // 上传中
    public static final String STATUS_UPLOADED = "UPLOADED";     // 已上传
    public static final String STATUS_FAILED = "FAILED";         // 上传失败
}
