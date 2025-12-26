package com.im.core.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * AI 聊天响应
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AiChatResponse {

    /**
     * 响应ID
     */
    private String responseId;

    /**
     * AI 回复内容
     */
    private String content;

    /**
     * 使用的模型
     */
    private String model;

    /**
     * Token 使用统计
     */
    private TokenUsage tokenUsage;

    /**
     * 完成原因
     */
    private String finishReason;

    /**
     * 响应时间
     */
    private LocalDateTime responseTime;

    /**
     * 额外信息
     */
    private Map<String, Object> metadata;

    /**
     * Token 使用统计
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TokenUsage {
        private Integer promptTokens;
        private Integer completionTokens;
        private Integer totalTokens;
    }
}
