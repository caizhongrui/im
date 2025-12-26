package com.im.core.search;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * 消息索引文档 - ES 完整消息存储
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class MessageDocument {

    /**
     * 消息ID（雪花算法生成）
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
     * 发送者头像
     */
    private String senderAvatar;

    /**
     * 消息类型：TEXT/IMAGE/FILE/CODE/SYSTEM/REVOKED
     */
    private String type;

    /**
     * 消息内容
     */
    private String content;

    /**
     * 消息状态：SENDING/SENT/DELIVERED/READ/REVOKED/FAILED
     */
    private String status;

    /**
     * 回复的消息ID
     */
    private Long replyToId;

    /**
     * @的用户ID列表
     */
    private List<Long> atUserIds;

    /**
     * 已读用户列表
     */
    private List<ReadRecord> readBy;

    /**
     * 发送时间
     */
    private String sendTime;

    /**
     * 创建时间
     */
    private String createdAt;

    /**
     * 更新时间
     */
    private String updatedAt;

    /**
     * 已读记录
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ReadRecord {
        private Long userId;
        private String nickname;
        private String avatar;
        private String readTime;

        public static ReadRecord of(Long userId, String nickname, String avatar) {
            return ReadRecord.builder()
                    .userId(userId)
                    .nickname(nickname)
                    .avatar(avatar)
                    .readTime(formatDateTime(LocalDateTime.now()))
                    .build();
        }
    }

    /**
     * 创建新消息文档
     */
    public static MessageDocument create(Long id, Long conversationId, Long senderId,
                                          String senderName, String senderAvatar,
                                          String type, String content, Long replyToId,
                                          List<Long> atUserIds) {
        return MessageDocument.builder()
                .id(id)
                .conversationId(conversationId)
                .senderId(senderId)
                .senderName(senderName)
                .senderAvatar(senderAvatar)
                .type(type)
                .content(content)
                .status("SENT")
                .replyToId(replyToId)
                .atUserIds(atUserIds != null ? atUserIds : new ArrayList<>())
                .readBy(new ArrayList<>())
                .sendTime(formatDateTime(LocalDateTime.now()))
                .createdAt(formatDateTime(LocalDateTime.now()))
                .updatedAt(formatDateTime(LocalDateTime.now()))
                .build();
    }

    /**
     * 添加已读记录
     */
    public void addReadRecord(Long userId, String nickname, String avatar) {
        if (this.readBy == null) {
            this.readBy = new ArrayList<>();
        }
        // 检查是否已存在
        boolean exists = this.readBy.stream()
                .anyMatch(r -> r.getUserId().equals(userId));
        if (!exists) {
            this.readBy.add(ReadRecord.of(userId, nickname, avatar));
            this.updatedAt = formatDateTime(LocalDateTime.now());
        }
    }

    /**
     * 获取已读人数
     */
    public int getReadCount() {
        return this.readBy != null ? this.readBy.size() : 0;
    }

    /**
     * 检查用户是否已读
     */
    public boolean isReadBy(Long userId) {
        if (this.readBy == null) return false;
        return this.readBy.stream().anyMatch(r -> r.getUserId().equals(userId));
    }

    private static String formatDateTime(LocalDateTime dateTime) {
        if (dateTime == null) return null;
        return dateTime.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
    }
}
