package com.im.core.dto.request;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 搜索消息请求
 */
@Data
public class SearchMessageRequest {

    /**
     * 搜索关键词
     */
    private String keyword;

    /**
     * 会话ID（可选，限定搜索范围）
     */
    private Long conversationId;

    /**
     * 发送者ID（可选）
     */
    private Long senderId;

    /**
     * 消息类型（可选）
     */
    private String messageType;

    /**
     * 开始时间（可选）
     */
    private LocalDateTime startTime;

    /**
     * 结束时间（可选）
     */
    private LocalDateTime endTime;

    /**
     * 页码（从0开始）
     */
    private int page = 0;

    /**
     * 每页大小
     */
    private int size = 20;
}
