package com.im.admin.dto.request;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 消息查询请求
 */
@Data
public class MessageQueryRequest {

    /**
     * 会话ID
     */
    private Long conversationId;

    /**
     * 发送者ID
     */
    private Long senderId;

    /**
     * 消息类型
     */
    private String type;

    /**
     * 关键词（内容搜索）
     */
    private String keyword;

    /**
     * 开始时间
     */
    private LocalDateTime startTime;

    /**
     * 结束时间
     */
    private LocalDateTime endTime;

    /**
     * 页码
     */
    private Integer page = 1;

    /**
     * 每页大小
     */
    private Integer size = 20;
}
