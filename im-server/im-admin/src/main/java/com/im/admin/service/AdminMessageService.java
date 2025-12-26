package com.im.admin.service;

import com.im.admin.dto.request.MessageQueryRequest;
import com.im.admin.dto.response.PageResponse;
import com.im.core.dto.response.MessageResponse;

/**
 * 管理后台消息服务接口
 */
public interface AdminMessageService {

    /**
     * 分页查询消息
     */
    PageResponse<MessageResponse> queryMessages(MessageQueryRequest request);

    /**
     * 获取消息详情
     */
    MessageResponse getMessageDetail(Long messageId);

    /**
     * 删除消息
     */
    void deleteMessage(Long messageId, String reason);

    /**
     * 批量删除消息
     */
    void batchDeleteMessages(java.util.List<Long> messageIds, String reason);

    /**
     * 获取消息总数
     */
    long countMessages();

    /**
     * 获取今日消息数
     */
    long countTodayMessages();

    /**
     * 获取消息类型分布
     */
    java.util.Map<String, Long> getMessageTypeDistribution();
}
