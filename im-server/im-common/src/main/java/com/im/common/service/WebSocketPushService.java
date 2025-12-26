package com.im.common.service;

/**
 * WebSocket 推送服务接口
 */
public interface WebSocketPushService {

    /**
     * 推送消息给用户
     * @param userId 用户ID
     * @param type 消息类型
     * @param data 消息数据
     */
    void pushToUser(Long userId, String type, Object data);

    /**
     * 用户是否在线
     * @param userId 用户ID
     * @return 是否在线
     */
    boolean isUserOnline(Long userId);
}
