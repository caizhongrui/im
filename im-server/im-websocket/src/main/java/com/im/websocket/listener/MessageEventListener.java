package com.im.websocket.listener;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.im.websocket.protocol.WSMessage;
import com.im.websocket.server.ChannelManager;
import io.netty.handler.codec.http.websocketx.TextWebSocketFrame;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * Redis 消息事件监听器
 * 监听 Redis 发布的消息并推送给相关用户
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class MessageEventListener implements MessageListener {

    private final ChannelManager channelManager;
    private final ObjectMapper objectMapper;

    @Override
    public void onMessage(Message message, byte[] pattern) {
        try {
            String json = new String(message.getBody());
            log.info("收到Redis消息: {}", json);

            WSMessage<?> wsMessage = objectMapper.readValue(json, WSMessage.class);
            handleMessage(wsMessage);
        } catch (Exception e) {
            log.error("处理Redis消息失败", e);
        }
    }

    private void handleMessage(WSMessage<?> message) {
        String type = message.getType();

        switch (type) {
            case WSMessage.TYPE_MESSAGE:
                handleChatMessage(message);
                break;
            case WSMessage.TYPE_READ:
                handleReadReceipt(message);
                break;
            case WSMessage.TYPE_NOTIFY:
                handleNotification(message);
                break;
            case WSMessage.TYPE_GROUP_EVENT:
                handleGroupEvent(message);
                break;
            case WSMessage.TYPE_REVOKE:
                handleRevokeMessage(message);
                break;
            default:
                log.debug("未处理的消息类型: {}", type);
        }
    }

    /**
     * 处理聊天消息
     */
    @SuppressWarnings("unchecked")
    private void handleChatMessage(WSMessage<?> message) {
        if (!(message.getData() instanceof Map)) {
            return;
        }

        Map<String, Object> data = (Map<String, Object>) message.getData();
        Object targetUserIdsObj = data.get("targetUserIds");
        Object conversationIdObj = data.get("conversationId");

        if (targetUserIdsObj instanceof List) {
            List<?> targetUserIds = (List<?>) targetUserIdsObj;
            String json = toJson(message);

            for (Object userIdObj : targetUserIds) {
                Long userId = parseToLong(userIdObj);
                if (userId != null) {
                    channelManager.sendToUser(userId, new TextWebSocketFrame(json));
                }
            }

            log.info("消息已推送给 {} 个用户, conversationId={}",
                    targetUserIds.size(), conversationIdObj);
        }
    }

    /**
     * 处理已读回执
     */
    @SuppressWarnings("unchecked")
    private void handleReadReceipt(WSMessage<?> message) {
        if (!(message.getData() instanceof Map)) {
            return;
        }

        Map<String, Object> data = (Map<String, Object>) message.getData();
        Object senderIdObj = data.get("senderId");
        Long senderId = parseToLong(senderIdObj);

        if (senderId != null) {
            channelManager.sendToUser(senderId, new TextWebSocketFrame(toJson(message)));
        }
    }

    /**
     * 处理系统通知
     */
    @SuppressWarnings("unchecked")
    private void handleNotification(WSMessage<?> message) {
        if (!(message.getData() instanceof Map)) {
            return;
        }

        Map<String, Object> data = (Map<String, Object>) message.getData();
        Object targetUserIdsObj = data.get("targetUserIds");

        if (targetUserIdsObj instanceof List) {
            List<?> targetUserIds = (List<?>) targetUserIdsObj;
            String json = toJson(message);

            for (Object userIdObj : targetUserIds) {
                Long userId = parseToLong(userIdObj);
                if (userId != null) {
                    channelManager.sendToUser(userId, new TextWebSocketFrame(json));
                }
            }
        } else if ("ALL".equals(data.get("target"))) {
            // 广播给所有在线用户
            channelManager.broadcast(new TextWebSocketFrame(toJson(message)));
        }
    }

    /**
     * 处理群组事件
     */
    @SuppressWarnings("unchecked")
    private void handleGroupEvent(WSMessage<?> message) {
        if (!(message.getData() instanceof Map)) {
            return;
        }

        Map<String, Object> data = (Map<String, Object>) message.getData();
        Object eventType = data.get("eventType");
        Object conversationIdObj = data.get("conversationId");
        Object targetUserIdsObj = data.get("targetUserIds");

        if (targetUserIdsObj instanceof List) {
            List<?> targetUserIds = (List<?>) targetUserIdsObj;
            String json = toJson(message);

            for (Object userIdObj : targetUserIds) {
                Long userId = parseToLong(userIdObj);
                if (userId != null) {
                    channelManager.sendToUser(userId, new TextWebSocketFrame(json));
                }
            }

            log.info("群组事件已推送给 {} 个用户, eventType={}, conversationId={}",
                    targetUserIds.size(), eventType, conversationIdObj);
        }
    }

    /**
     * 处理消息撤回
     */
    @SuppressWarnings("unchecked")
    private void handleRevokeMessage(WSMessage<?> message) {
        if (!(message.getData() instanceof Map)) {
            return;
        }

        Map<String, Object> data = (Map<String, Object>) message.getData();
        Object messageIdObj = data.get("messageId");
        Object conversationIdObj = data.get("conversationId");
        Object targetUserIdsObj = data.get("targetUserIds");

        if (targetUserIdsObj instanceof List) {
            List<?> targetUserIds = (List<?>) targetUserIdsObj;
            String json = toJson(message);

            for (Object userIdObj : targetUserIds) {
                Long userId = parseToLong(userIdObj);
                if (userId != null) {
                    channelManager.sendToUser(userId, new TextWebSocketFrame(json));
                }
            }

            log.info("撤回消息已推送给 {} 个用户, messageId={}, conversationId={}",
                    targetUserIds.size(), messageIdObj, conversationIdObj);
        }
    }

    /**
     * 将对象解析为 Long 类型
     * 支持 Number 和 String 类型的输入
     */
    private Long parseToLong(Object obj) {
        if (obj == null) {
            return null;
        }
        if (obj instanceof Number) {
            return ((Number) obj).longValue();
        }
        if (obj instanceof String) {
            try {
                return Long.parseLong((String) obj);
            } catch (NumberFormatException e) {
                log.warn("无法解析ID: {}", obj);
                return null;
            }
        }
        return null;
    }

    private String toJson(Object obj) {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (Exception e) {
            log.error("JSON序列化失败", e);
            return "{}";
        }
    }
}
