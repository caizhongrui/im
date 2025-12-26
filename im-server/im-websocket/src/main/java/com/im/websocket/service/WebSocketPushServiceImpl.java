package com.im.websocket.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.im.common.service.WebSocketPushService;
import com.im.websocket.protocol.WSMessage;
import com.im.websocket.server.ChannelManager;
import io.netty.handler.codec.http.websocketx.TextWebSocketFrame;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * WebSocket 推送服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WebSocketPushServiceImpl implements WebSocketPushService {

    private final ChannelManager channelManager;
    private final ObjectMapper objectMapper;

    @Override
    public void pushToUser(Long userId, String type, Object data) {
        if (userId == null) {
            log.warn("推送消息失败: userId 为空");
            return;
        }

        try {
            boolean online = channelManager.isOnline(userId);
            log.info("推送消息给用户: userId={}, type={}, online={}", userId, type, online);

            if (!online) {
                log.info("用户不在线，跳过推送: userId={}", userId);
                return;
            }

            WSMessage<Object> message = WSMessage.of(type, data);
            String json = objectMapper.writeValueAsString(message);
            log.info("推送消息内容: {}", json);
            TextWebSocketFrame frame = new TextWebSocketFrame(json);
            channelManager.sendToUser(userId, frame);
            log.info("推送消息成功: userId={}, type={}", userId, type);
        } catch (Exception e) {
            log.error("推送消息失败: userId={}, type={}", userId, type, e);
        }
    }

    @Override
    public boolean isUserOnline(Long userId) {
        return channelManager.isOnline(userId);
    }
}
