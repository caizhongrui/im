package com.im.openapi.service;

import com.im.core.dto.response.MessageResponse;

import java.util.List;

/**
 * 开放平台 - 消息服务接口
 */
public interface OpenMessageService {

    /**
     * 分页查询消息
     */
    List<MessageResponse> queryMessages(Long conversationId, Long senderId, String type,
                                         String keyword, int page, int size);

    /**
     * 获取消息详情
     */
    MessageResponse getMessageById(Long messageId);

    /**
     * 删除消息
     */
    void deleteMessage(Long messageId, String reason);

    /**
     * 批量删除消息
     */
    void batchDeleteMessages(List<Long> messageIds, String reason);
}
