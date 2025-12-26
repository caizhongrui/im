package com.im.core.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 消息已读状态响应
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MessageReadResponse {

    /**
     * 消息ID
     */
    private Long messageId;

    /**
     * 已读人数
     */
    private int readCount;

    /**
     * 总人数（群聊用，私聊为1）
     */
    private int totalCount;

    /**
     * 是否已读（私聊用）
     */
    private boolean isRead;

    /**
     * 已读成员列表
     */
    private List<Reader> readUsers;

    /**
     * 未读成员列表
     */
    private List<Unreader> unreadUsers;

    /**
     * 已读成员信息
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Reader {
        private Long userId;
        private String nickname;
        private String avatar;
        private String readTime;
    }

    /**
     * 未读成员信息
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Unreader {
        private Long userId;
        private String nickname;
        private String avatar;
    }
}
