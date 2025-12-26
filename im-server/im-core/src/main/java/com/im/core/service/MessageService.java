package com.im.core.service;

import com.im.core.dto.request.ForwardMessageRequest;
import com.im.core.dto.request.SendMessageRequest;
import com.im.core.dto.response.MessageResponse;

import java.util.List;

/**
 * 消息服务接口
 */
public interface MessageService {

    /**
     * 发送消息
     */
    MessageResponse sendMessage(Long senderId, SendMessageRequest request);

    /**
     * 获取会话消息列表（分页）
     */
    List<MessageResponse> getConversationMessages(Long userId, Long conversationId, Long beforeMessageId, int limit);

    /**
     * 获取消息详情
     */
    MessageResponse getMessage(Long userId, Long messageId);

    /**
     * 撤回消息
     */
    void revokeMessage(Long userId, Long messageId);

    /**
     * 删除消息（仅对自己删除）
     */
    void deleteMessage(Long userId, Long messageId);

    /**
     * 获取未读消息
     */
    List<MessageResponse> getUnreadMessages(Long userId, Long conversationId);

    /**
     * 根据消息ID批量获取消息
     */
    List<MessageResponse> getMessagesByIds(Long userId, List<Long> messageIds);

    /**
     * 更新消息状态
     */
    void updateMessageStatus(Long messageId, String status);

    /**
     * 标记消息已读
     */
    void markAsRead(Long userId, Long messageId);

    /**
     * 获取消息已读状态
     */
    com.im.core.dto.response.MessageReadResponse getReadStatus(Long userId, Long messageId);

    /**
     * 转发消息
     */
    List<MessageResponse> forwardMessages(Long userId, ForwardMessageRequest request);
}
