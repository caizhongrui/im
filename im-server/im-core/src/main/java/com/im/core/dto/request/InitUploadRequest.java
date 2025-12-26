package com.im.core.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 初始化上传请求
 */
@Data
public class InitUploadRequest {

    /**
     * 原始文件名
     */
    @NotBlank(message = "文件名不能为空")
    private String fileName;

    /**
     * 文件大小（字节）
     */
    @NotNull(message = "文件大小不能为空")
    private Long fileSize;

    /**
     * 文件MD5（用于秒传和校验）
     */
    private String md5;

    /**
     * 文件MIME类型
     */
    private String contentType;

    /**
     * 分片大小（字节，默认5MB）
     */
    private Long chunkSize;
}
