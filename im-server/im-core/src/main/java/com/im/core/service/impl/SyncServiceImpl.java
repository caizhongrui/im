package com.im.core.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.im.core.dto.request.SyncMessagesRequest;
import com.im.core.dto.response.*;
import com.im.core.entity.*;
import com.im.core.mapper.*;
import com.im.core.service.ConversationService;
import com.im.core.service.MessagePushService;
import com.im.core.service.SyncService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 消息同步服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SyncServiceImpl implements SyncService {

    private final DeviceSessionMapper deviceSessionMapper;
    private final ConversationMemberMapper conversationMemberMapper;
    private final MessageMapper messageMapper;
    private final UserMapper userMapper;
    private final ConversationService conversationService;
    private final MessagePushService messagePushService;

    /**
     * 默认每个会话同步的消息数量
     */
    private static final int DEFAULT_SYNC_LIMIT = 50;

    /**
     * 最大每个会话同步的消息数量
     */
    private static final int MAX_SYNC_LIMIT = 200;

    @Override
    @Transactional
    public SyncMessagesResponse syncMessages(Long userId, SyncMessagesRequest request) {
        String deviceId = request.getDeviceId();
        Long lastSyncMessageId = request.getLastSyncMessageId();
        Integer limit = request.getLimit();

        if (limit == null || limit <= 0) {
            limit = DEFAULT_SYNC_LIMIT;
        } else if (limit > MAX_SYNC_LIMIT) {
            limit = MAX_SYNC_LIMIT;
        }

        // 获取或创建设备会话
        DeviceSession deviceSession = getOrCreateDeviceSession(userId, deviceId,
                request.getDeviceType(), request.getDeviceName());

        // 如果没有指定lastSyncMessageId，使用设备上次同步的消息ID
        if (lastSyncMessageId == null || lastSyncMessageId <= 0) {
            lastSyncMessageId = deviceSession.getLastSyncMessageId();
            if (lastSyncMessageId == null) {
                lastSyncMessageId = 0L;
            }
        }

        // 获取用户的会话列表
        List<ConversationResponse> conversations;
        if (request.getConversationId() != null) {
            // 同步指定会话
            ConversationResponse conversation = conversationService.getConversation(userId, request.getConversationId());
            conversations = Collections.singletonList(conversation);
        } else {
            // 同步所有会话
            conversations = conversationService.getUserConversations(userId);
        }

        // 查询新消息
        Map<Long, List<MessageResponse>> messagesByConversation = new HashMap<>();
        Long maxMessageId = lastSyncMessageId;
        int totalMessageCount = 0;
        boolean hasMore = false;

        for (ConversationResponse conversation : conversations) {
            List<Message> newMessages = findNewMessages(
                    conversation.getId(), lastSyncMessageId, limit);

            if (!newMessages.isEmpty()) {
                // 转换为响应对象
                List<MessageResponse> messageResponses = newMessages.stream()
                        .map(msg -> {
                            User sender = userMapper.selectById(msg.getSenderId());
                            return MessageResponse.fromEntity(msg,
                                    sender != null ? sender.getNickname() : null,
                                    sender != null ? sender.getAvatar() : null);
                        })
                        .collect(Collectors.toList());

                messagesByConversation.put(conversation.getId(), messageResponses);
                totalMessageCount += messageResponses.size();

                // 更新最大消息ID
                Long conversationMaxId = newMessages.stream()
                        .mapToLong(Message::getId)
                        .max()
                        .orElse(0L);
                if (conversationMaxId > maxMessageId) {
                    maxMessageId = conversationMaxId;
                }

                // 检查是否还有更多消息
                if (newMessages.size() >= limit) {
                    hasMore = true;
                }
            }
        }

        // 更新设备同步状态
        if (maxMessageId > lastSyncMessageId) {
            deviceSessionMapper.updateLastSyncMessageId(userId, deviceId, maxMessageId);
        }

        log.info("消息同步完成: userId={}, deviceId={}, messageCount={}, hasMore={}",
                userId, deviceId, totalMessageCount, hasMore);

        return SyncMessagesResponse.builder()
                .lastSyncMessageId(maxMessageId)
                .syncTime(LocalDateTime.now())
                .hasMore(hasMore)
                .conversations(conversations)
                .messagesByConversation(messagesByConversation)
                .totalMessageCount(totalMessageCount)
                .build();
    }

    @Override
    @Transactional
    public DeviceSessionResponse registerDevice(Long userId, String deviceId, String deviceType, String deviceName) {
        DeviceSession session = getOrCreateDeviceSession(userId, deviceId, deviceType, deviceName);
        return DeviceSessionResponse.fromEntity(session);
    }

    @Override
    @Transactional
    public void deviceOnline(Long userId, String deviceId) {
        deviceSessionMapper.updateOnlineStatus(userId, deviceId, true);
        log.info("设备上线: userId={}, deviceId={}", userId, deviceId);
    }

    @Override
    @Transactional
    public void deviceOffline(Long userId, String deviceId) {
        deviceSessionMapper.updateOnlineStatus(userId, deviceId, false);
        log.info("设备下线: userId={}, deviceId={}", userId, deviceId);
    }

    @Override
    public List<DeviceSessionResponse> getUserDevices(Long userId) {
        List<DeviceSession> sessions = deviceSessionMapper.findByUserId(userId);
        return sessions.stream()
                .map(DeviceSessionResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    public List<DeviceSessionResponse> getOnlineDevices(Long userId) {
        List<DeviceSession> sessions = deviceSessionMapper.findOnlineDevices(userId);
        return sessions.stream()
                .map(DeviceSessionResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void kickDevice(Long userId, String deviceId) {
        deviceSessionMapper.updateOnlineStatus(userId, deviceId, false);

        // 推送踢出通知给该设备
        Map<String, Object> notification = new HashMap<>();
        notification.put("type", "DEVICE_KICKED");
        notification.put("deviceId", deviceId);
        notification.put("message", "您已在其他设备上被踢出");

        messagePushService.pushSystemNotification("设备下线通知",
                "您的账号已在其他设备上登录", Collections.singletonList(userId));

        log.info("踢出设备: userId={}, deviceId={}", userId, deviceId);
    }

    @Override
    @Transactional
    public void kickOtherDevices(Long userId, String currentDeviceId) {
        List<DeviceSession> otherDevices = deviceSessionMapper.findOnlineDevices(userId).stream()
                .filter(d -> !d.getDeviceId().equals(currentDeviceId))
                .collect(Collectors.toList());

        for (DeviceSession device : otherDevices) {
            deviceSessionMapper.updateOnlineStatus(userId, device.getDeviceId(), false);
        }

        if (!otherDevices.isEmpty()) {
            messagePushService.pushSystemNotification("设备下线通知",
                    "您的账号已在其他设备上登录，当前设备已下线", Collections.singletonList(userId));
            log.info("踢出其他设备: userId={}, currentDeviceId={}, kickedCount={}",
                    userId, currentDeviceId, otherDevices.size());
        }
    }

    /**
     * 获取或创建设备会话
     */
    private DeviceSession getOrCreateDeviceSession(Long userId, String deviceId,
                                                   String deviceType, String deviceName) {
        DeviceSession session = deviceSessionMapper.findByUserAndDevice(userId, deviceId);
        if (session == null) {
            session = new DeviceSession();
            session.setUserId(userId);
            session.setDeviceId(deviceId);
            session.setDeviceType(deviceType != null ? deviceType : DeviceSession.TYPE_WEB);
            session.setDeviceName(deviceName != null ? deviceName : "Unknown Device");
            session.setLastSyncMessageId(0L);
            session.setIsOnline(true);
            session.setLastActiveTime(LocalDateTime.now());
            session.setLastSyncTime(LocalDateTime.now());
            session.setCreatedAt(LocalDateTime.now());
            session.setUpdatedAt(LocalDateTime.now());
            deviceSessionMapper.insert(session);
        } else {
            // 更新设备信息
            if (deviceType != null) {
                session.setDeviceType(deviceType);
            }
            if (deviceName != null) {
                session.setDeviceName(deviceName);
            }
            session.setIsOnline(true);
            session.setLastActiveTime(LocalDateTime.now());
            session.setUpdatedAt(LocalDateTime.now());
            deviceSessionMapper.updateById(session);
        }
        return session;
    }

    /**
     * 查询新消息
     */
    private List<Message> findNewMessages(Long conversationId, Long lastMessageId, int limit) {
        LambdaQueryWrapper<Message> query = new LambdaQueryWrapper<>();
        query.eq(Message::getConversationId, conversationId)
                .gt(Message::getId, lastMessageId)
                .eq(Message::getDeleted, 0)
                .orderByAsc(Message::getId)
                .last("LIMIT " + limit);

        return messageMapper.selectList(query);
    }
}
