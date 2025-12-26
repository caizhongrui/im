package com.im.websocket.server;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.im.websocket.protocol.WSMessage;
import io.netty.handler.codec.http.websocketx.TextWebSocketFrame;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Set;

/**
 * 消息推送服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MessagePushService {

    private final ChannelManager channelManager;
    private final ObjectMapper objectMapper;

    /**
     * 推送消息给单个用户
     */
    public void pushToUser(Long userId, WSMessage<?> message) {
        try {
            String json = objectMapper.writeValueAsString(message);
            channelManager.sendToUser(userId, new TextWebSocketFrame(json));
            log.debug("推送消息给用户: userId={}, type={}", userId, message.getType());
        } catch (Exception e) {
            log.error("推送消息失败: userId={}", userId, e);
        }
    }

    /**
     * 推送消息给多个用户
     */
    public void pushToUsers(Set<Long> userIds, WSMessage<?> message) {
        try {
            String json = objectMapper.writeValueAsString(message);
            TextWebSocketFrame frame = new TextWebSocketFrame(json);
            channelManager.sendToUsers(userIds, frame);
            log.debug("推送消息给多个用户: count={}, type={}", userIds.size(), message.getType());
        } catch (Exception e) {
            log.error("推送消息失败", e);
        }
    }

    /**
     * 广播消息
     */
    public void broadcast(WSMessage<?> message) {
        try {
            String json = objectMapper.writeValueAsString(message);
            channelManager.broadcast(new TextWebSocketFrame(json));
            log.debug("广播消息: type={}", message.getType());
        } catch (Exception e) {
            log.error("广播消息失败", e);
        }
    }

    /**
     * 广播消息（排除某用户）
     */
    public void broadcastExcept(WSMessage<?> message, Long excludeUserId) {
        try {
            String json = objectMapper.writeValueAsString(message);
            channelManager.broadcastExcept(new TextWebSocketFrame(json), excludeUserId);
        } catch (Exception e) {
            log.error("广播消息失败", e);
        }
    }

    /**
     * 检查用户是否在线
     */
    public boolean isOnline(Long userId) {
        return channelManager.isOnline(userId);
    }

    /**
     * 获取在线用户ID列表
     */
    public Set<Long> getOnlineUserIds() {
        return channelManager.getOnlineUserIds();
    }

    /**
     * 获取在线用户数
     */
    public int getOnlineCount() {
        return channelManager.getOnlineCount();
    }
}
