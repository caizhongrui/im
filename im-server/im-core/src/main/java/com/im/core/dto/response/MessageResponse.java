package com.im.core.dto.response;

import com.im.core.entity.Message;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 消息响应
 */
@Data
@Builder
public class MessageResponse {

    private Long id;
    private Long conversationId;
    private Long senderId;
    private String senderName;
    private String senderAvatar;
    private String type;
    private String content;
    private Long replyToId;
    private MessageResponse replyTo;
    private List<Long> atUserIds;
    private String status;
    private LocalDateTime sendTime;
    private LocalDateTime createdAt;

    /**
     * 从实体转换（不含回复消息）
     */
    public static MessageResponse fromEntity(Message message) {
        return fromEntity(message, null, null, null);
    }

    /**
     * 从实体转换（含发送者信息）
     */
    public static MessageResponse fromEntity(Message message, String senderName, String senderAvatar) {
        return fromEntity(message, senderName, senderAvatar, null);
    }

    /**
     * 从实体转换（完整版本）
     */
    public static MessageResponse fromEntity(Message message, String senderName, String senderAvatar, MessageResponse replyTo) {
        if (message == null) {
            return null;
        }
        return MessageResponse.builder()
                .id(message.getId())
                .conversationId(message.getConversationId())
                .senderId(message.getSenderId())
                .senderName(senderName)
                .senderAvatar(senderAvatar)
                .type(message.getType())
                .content(message.getContent())
                .replyToId(message.getReplyToId())
                .replyTo(replyTo)
                .atUserIds(message.getAtUserIds())
                .status(message.getStatus())
                .sendTime(message.getSendTime())
                .createdAt(message.getCreatedAt())
                .build();
    }
}
