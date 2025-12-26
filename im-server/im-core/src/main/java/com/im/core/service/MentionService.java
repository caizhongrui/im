package com.im.core.service;

import com.im.core.dto.response.MessageResponse;

import java.util.List;

/**
 * @提醒服务接口
 */
public interface MentionService {

    /**
     * 处理消息中的@提醒
     */
    void processMentions(Long conversationId, Long messageId, Long senderId, List<Long> atUserIds);

    /**
     * 获取@我的消息列表
     */
    List<MessageResponse> getMentionedMessages(Long userId, Long beforeMessageId, int limit);

    /**
     * 获取@我的未读消息数
     */
    int getUnreadMentionCount(Long userId);

    /**
     * 标记@消息已读
     */
    void markMentionAsRead(Long userId, Long messageId);

    /**
     * 标记所有@消息已读
     */
    void markAllMentionsAsRead(Long userId);

    /**
     * 检查是否@全体成员
     */
    boolean isAtAll(List<Long> atUserIds);

    /**
     * 特殊ID：@全体成员
     */
    Long AT_ALL_ID = 0L;
}
