package com.im.core.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * AI 聊天请求
 */
@Data
public class AiChatRequest {

    /**
     * 会话ID（用于上下文关联）
     */
    private Long conversationId;

    /**
     * 用户消息
     */
    @NotBlank(message = "消息内容不能为空")
    private String message;

    /**
     * AI 模型（可选，默认使用系统配置）
     */
    private String model;

    /**
     * 系统提示词（可选）
     */
    private String systemPrompt;

    /**
     * 历史消息（可选，用于多轮对话）
     */
    private List<ChatMessage> history;

    /**
     * 附加参数（可选）
     */
    private Map<String, Object> parameters;

    /**
     * 是否流式响应
     */
    private Boolean stream;

    /**
     * 聊天消息
     */
    @Data
    public static class ChatMessage {
        private String role; // user, assistant, system
        private String content;
    }
}
