package com.im.core.search;

import com.im.core.entity.Message;
import lombok.Data;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 消息索引文档
 */
@Data
public class MessageDocument {

    /**
     * 消息ID
     */
    private Long id;

    /**
     * 会话ID
     */
    private Long conversationId;

    /**
     * 发送者ID
     */
    private Long senderId;

    /**
     * 发送者名称
     */
    private String senderName;

    /**
     * 消息类型
     */
    private String type;

    /**
     * 消息内容
     */
    private String content;

    /**
     * 发送时间
     */
    private String sendTime;

    /**
     * 创建时间
     */
    private String createdAt;

    /**
     * 从消息实体创建文档
     */
    public static MessageDocument fromMessage(Message message, String senderName) {
        MessageDocument doc = new MessageDocument();
        doc.setId(message.getId());
        doc.setConversationId(message.getConversationId());
        doc.setSenderId(message.getSenderId());
        doc.setSenderName(senderName);
        doc.setType(message.getType());
        doc.setContent(message.getContent());
        doc.setSendTime(formatDateTime(message.getSendTime()));
        doc.setCreatedAt(formatDateTime(message.getCreatedAt()));
        return doc;
    }

    private static String formatDateTime(LocalDateTime dateTime) {
        if (dateTime == null) return null;
        return dateTime.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
    }
}
