package com.im.core.service;

import com.im.core.dto.response.MessageResponse;

import java.util.List;

/**
 * 消息推送服务接口
 */
public interface MessagePushService {

    /**
     * 推送消息给指定用户
     */
    void pushMessage(MessageResponse message, List<Long> targetUserIds);

    /**
     * 推送已读回执
     */
    void pushReadReceipt(Long conversationId, Long userId, Long messageId, Long senderId);

    /**
     * 推送撤回消息通知
     */
    void pushRevokeMessage(Long conversationId, Long messageId, List<Long> targetUserIds);

    /**
     * 推送系统通知
     */
    void pushSystemNotification(String title, String content, List<Long> targetUserIds);

    /**
     * 广播消息给所有在线用户
     */
    void broadcast(String type, Object data);

    /**
     * 推送群组事件
     * @param eventType 事件类型: GROUP_UPDATED, GROUP_MEMBER_ADDED, GROUP_MEMBER_REMOVED, GROUP_MEMBER_LEFT, GROUP_DISSOLVED
     * @param conversationId 会话ID
     * @param data 事件数据
     * @param targetUserIds 目标用户ID列表
     */
    void pushGroupEvent(String eventType, Long conversationId, Object data, List<Long> targetUserIds);
}
