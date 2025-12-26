package com.im.core.service;

import com.im.core.dto.request.MarkReadRequest;
import com.im.core.dto.response.MessageReadStatusResponse;

import java.util.List;
import java.util.Map;

/**
 * 消息已读状态服务接口
 */
public interface MessageReadService {

    /**
     * 标记消息已读
     *
     * @param userId  用户ID
     * @param request 标记已读请求
     */
    void markAsRead(Long userId, MarkReadRequest request);

    /**
     * 标记会话所有消息已读
     *
     * @param userId         用户ID
     * @param conversationId 会话ID
     */
    void markAllAsRead(Long userId, Long conversationId);

    /**
     * 获取消息已读状态
     *
     * @param userId    用户ID
     * @param messageId 消息ID
     * @return 已读状态
     */
    MessageReadStatusResponse getReadStatus(Long userId, Long messageId);

    /**
     * 批量获取消息已读状态
     *
     * @param userId     用户ID
     * @param messageIds 消息ID列表
     * @return 消息ID -> 已读状态映射
     */
    Map<Long, MessageReadStatusResponse> batchGetReadStatus(Long userId, List<Long> messageIds);

    /**
     * 检查用户是否已读消息
     *
     * @param userId    用户ID
     * @param messageId 消息ID
     * @return 是否已读
     */
    boolean isRead(Long userId, Long messageId);

    /**
     * 获取消息已读人数
     *
     * @param messageId 消息ID
     * @return 已读人数
     */
    int getReadCount(Long messageId);
}
