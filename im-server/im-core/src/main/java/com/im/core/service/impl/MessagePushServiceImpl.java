package com.im.core.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.im.core.dto.response.MessageResponse;
import com.im.core.service.MessagePushService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 消息推送服务实现
 * 使用 StringRedisTemplate 发送 Pub/Sub 消息，避免 Jackson 类型信息导致的序列化问题
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MessagePushServiceImpl implements MessagePushService {

    private final StringRedisTemplate stringRedisTemplate;
    private final ObjectMapper objectMapper;

    /**
     * Redis 消息通道
     */
    private static final String REDIS_MESSAGE_CHANNEL = "im:message:channel";

    @Override
    public void pushMessage(MessageResponse message, List<Long> targetUserIds) {
        try {
            Map<String, Object> data = new HashMap<>();
            data.put("message", message);
            data.put("targetUserIds", targetUserIds);
            data.put("conversationId", message.getConversationId());

            Map<String, Object> wsMessage = new HashMap<>();
            wsMessage.put("type", "MESSAGE");
            wsMessage.put("data", data);
            wsMessage.put("timestamp", System.currentTimeMillis());

            // 使用 StringRedisTemplate 发送纯 JSON 字符串，避免类型信息
            String json = objectMapper.writeValueAsString(wsMessage);
            stringRedisTemplate.convertAndSend(REDIS_MESSAGE_CHANNEL, json);

            log.info("消息推送到Redis成功: messageId={}, targetUserIds={}", message.getId(), targetUserIds);
        } catch (Exception e) {
            log.error("消息推送失败: messageId={}", message.getId(), e);
        }
    }

    @Override
    public void pushReadReceipt(Long conversationId, Long userId, Long messageId, Long senderId) {
        try {
            Map<String, Object> data = new HashMap<>();
            data.put("conversationId", conversationId);
            data.put("userId", userId);
            data.put("messageId", messageId);
            data.put("senderId", senderId);

            Map<String, Object> wsMessage = new HashMap<>();
            wsMessage.put("type", "READ");
            wsMessage.put("data", data);
            wsMessage.put("timestamp", System.currentTimeMillis());

            String json = objectMapper.writeValueAsString(wsMessage);
            stringRedisTemplate.convertAndSend(REDIS_MESSAGE_CHANNEL, json);

            log.debug("已读回执推送成功: conversationId={}, userId={}", conversationId, userId);
        } catch (Exception e) {
            log.error("已读回执推送失败: conversationId={}", conversationId, e);
        }
    }

    @Override
    public void pushRevokeMessage(Long conversationId, Long messageId, List<Long> targetUserIds) {
        try {
            Map<String, Object> data = new HashMap<>();
            data.put("conversationId", conversationId);
            data.put("messageId", messageId);
            data.put("targetUserIds", targetUserIds);

            Map<String, Object> wsMessage = new HashMap<>();
            wsMessage.put("type", "REVOKE");
            wsMessage.put("data", data);
            wsMessage.put("timestamp", System.currentTimeMillis());

            String json = objectMapper.writeValueAsString(wsMessage);
            stringRedisTemplate.convertAndSend(REDIS_MESSAGE_CHANNEL, json);

            log.debug("撤回消息通知推送成功: messageId={}", messageId);
        } catch (Exception e) {
            log.error("撤回消息通知推送失败: messageId={}", messageId, e);
        }
    }

    @Override
    public void pushSystemNotification(String title, String content, List<Long> targetUserIds) {
        try {
            Map<String, Object> data = new HashMap<>();
            data.put("title", title);
            data.put("content", content);
            data.put("targetUserIds", targetUserIds);

            Map<String, Object> wsMessage = new HashMap<>();
            wsMessage.put("type", "NOTIFY");
            wsMessage.put("data", data);
            wsMessage.put("timestamp", System.currentTimeMillis());

            String json = objectMapper.writeValueAsString(wsMessage);
            stringRedisTemplate.convertAndSend(REDIS_MESSAGE_CHANNEL, json);

            log.debug("系统通知推送成功: title={}, targetUserIds={}", title, targetUserIds);
        } catch (Exception e) {
            log.error("系统通知推送失败: title={}", title, e);
        }
    }

    @Override
    public void broadcast(String type, Object data) {
        try {
            Map<String, Object> wsData = new HashMap<>();
            wsData.put("data", data);
            wsData.put("target", "ALL");

            Map<String, Object> wsMessage = new HashMap<>();
            wsMessage.put("type", type);
            wsMessage.put("data", wsData);
            wsMessage.put("timestamp", System.currentTimeMillis());

            String json = objectMapper.writeValueAsString(wsMessage);
            stringRedisTemplate.convertAndSend(REDIS_MESSAGE_CHANNEL, json);

            log.debug("广播消息成功: type={}", type);
        } catch (Exception e) {
            log.error("广播消息失败: type={}", type, e);
        }
    }

    @Override
    public void pushGroupEvent(String eventType, Long conversationId, Object data, List<Long> targetUserIds) {
        try {
            Map<String, Object> eventData = new HashMap<>();
            eventData.put("eventType", eventType);
            eventData.put("conversationId", conversationId);
            eventData.put("data", data);
            eventData.put("targetUserIds", targetUserIds);

            Map<String, Object> wsMessage = new HashMap<>();
            wsMessage.put("type", "GROUP_EVENT");
            wsMessage.put("data", eventData);
            wsMessage.put("timestamp", System.currentTimeMillis());

            String json = objectMapper.writeValueAsString(wsMessage);
            stringRedisTemplate.convertAndSend(REDIS_MESSAGE_CHANNEL, json);

            log.info("群组事件推送成功: eventType={}, conversationId={}, targetUserIds={}", eventType, conversationId, targetUserIds);
        } catch (Exception e) {
            log.error("群组事件推送失败: eventType={}, conversationId={}", eventType, conversationId, e);
        }
    }
}
