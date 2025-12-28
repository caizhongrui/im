package com.im.core.dto.response;

import com.im.core.search.MessageDocument;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 消息响应
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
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

    // 已读状态（可选）
    private Integer readCount;
    private Boolean isRead;

    // 接收方信息（管理后台使用）
    private String receiverName;
    private String conversationType;

    /**
     * 从 ES 文档转换（不含回复消息）
     */
    public static MessageResponse fromDocument(MessageDocument doc) {
        return fromDocument(doc, null);
    }

    /**
     * 从 ES 文档转换（含回复消息）
     */
    public static MessageResponse fromDocument(MessageDocument doc, MessageResponse replyTo) {
        if (doc == null) {
            return null;
        }
        return MessageResponse.builder()
                .id(doc.getId())
                .conversationId(doc.getConversationId())
                .senderId(doc.getSenderId())
                .senderName(doc.getSenderName())
                .senderAvatar(doc.getSenderAvatar())
                .type(doc.getType())
                .content(doc.getContent())
                .replyToId(doc.getReplyToId())
                .replyTo(replyTo)
                .atUserIds(doc.getAtUserIds())
                .status(doc.getStatus())
                .sendTime(parseDateTime(doc.getSendTime()))
                .createdAt(parseDateTime(doc.getCreatedAt()))
                .readCount(doc.getReadCount())
                .isRead(doc.getReadCount() > 0)
                .build();
    }

    private static LocalDateTime parseDateTime(String dateTime) {
        if (dateTime == null) return null;
        try {
            return LocalDateTime.parse(dateTime, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        } catch (Exception e) {
            return null;
        }
    }
}
