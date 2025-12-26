package com.im.core.dto.response;

import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * 初始化上传响应
 */
@Data
@Builder
public class InitUploadResponse {

    /**
     * 文件ID
     */
    private Long fileId;

    /**
     * 存储文件名
     */
    private String fileName;

    /**
     * 是否秒传成功
     */
    private Boolean uploaded;

    /**
     * 秒传成功时返回的文件URL
     */
    private String url;

    /**
     * 分片数量
     */
    private Integer totalChunks;

    /**
     * 已上传的分片索引列表（断点续传）
     */
    private List<Integer> uploadedChunks;

    /**
     * 分片上传的预签名URL列表
     */
    private List<String> uploadUrls;
}
