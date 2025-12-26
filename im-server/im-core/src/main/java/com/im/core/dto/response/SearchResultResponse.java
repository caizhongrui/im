package com.im.core.dto.response;

import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * 搜索结果响应
 */
@Data
@Builder
public class SearchResultResponse {

    /**
     * 总记录数
     */
    private long total;

    /**
     * 当前页码
     */
    private int page;

    /**
     * 每页大小
     */
    private int size;

    /**
     * 总页数
     */
    private int totalPages;

    /**
     * 搜索结果列表
     */
    private List<MessageSearchResult> results;

    /**
     * 消息搜索结果
     */
    @Data
    @Builder
    public static class MessageSearchResult {
        private Long messageId;
        private Long conversationId;
        private String conversationName;
        private Long senderId;
        private String senderName;
        private String senderAvatar;
        private String type;
        private String content;
        private String highlightContent; // 高亮内容
        private String sendTime;
    }
}
