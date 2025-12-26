package com.im.core.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 消息已读状态响应
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MessageReadStatusResponse {

    /**
     * 消息ID
     */
    private Long messageId;

    /**
     * 已读人数
     */
    private Integer readCount;

    /**
     * 总人数（会话成员数，不包括发送者）
     */
    private Integer totalCount;

    /**
     * 是否全部已读
     */
    private Boolean allRead;

    /**
     * 已读用户列表
     */
    private List<ReadUser> readUsers;

    /**
     * 未读用户列表
     */
    private List<UnreadUser> unreadUsers;

    /**
     * 已读用户信息
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ReadUser {
        private Long userId;
        private String nickname;
        private String avatar;
        private LocalDateTime readTime;
    }

    /**
     * 未读用户信息
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UnreadUser {
        private Long userId;
        private String nickname;
        private String avatar;
    }
}
