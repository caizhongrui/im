package com.im.core.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 同步消息响应
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SyncMessagesResponse {

    /**
     * 最新同步的消息ID
     */
    private Long lastSyncMessageId;

    /**
     * 同步时间
     */
    private LocalDateTime syncTime;

    /**
     * 是否还有更多消息需要同步
     */
    private Boolean hasMore;

    /**
     * 会话列表（包含未读数等信息）
     */
    private List<ConversationResponse> conversations;

    /**
     * 会话ID -> 消息列表映射
     */
    private Map<Long, List<MessageResponse>> messagesByConversation;

    /**
     * 同步的总消息数
     */
    private Integer totalMessageCount;
}
