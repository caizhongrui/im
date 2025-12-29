package com.im.websocket.server;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.im.websocket.protocol.WSMessage;
import io.netty.channel.Channel;
import io.netty.channel.group.ChannelGroup;
import io.netty.channel.group.DefaultChannelGroup;
import io.netty.handler.codec.http.websocketx.TextWebSocketFrame;
import io.netty.util.AttributeKey;
import io.netty.util.concurrent.GlobalEventExecutor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * WebSocket 连接管理器
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ChannelManager {

    private final StringRedisTemplate stringRedisTemplate;

    /**
     * Redis 在线用户集合 key
     */
    private static final String ONLINE_USERS_KEY = "im:online:users";

    /**
     * 用户ID属性键
     */
    public static final AttributeKey<Long> USER_ID_KEY = AttributeKey.valueOf("userId");

    /**
     * 用户名属性键
     */
    public static final AttributeKey<String> USERNAME_KEY = AttributeKey.valueOf("username");

    /**
     * 所有连接
     */
    private static final ChannelGroup ALL_CHANNELS = new DefaultChannelGroup(GlobalEventExecutor.INSTANCE);

    /**
     * 用户ID -> Channel 映射 (支持多端登录)
     */
    private static final Map<Long, Set<Channel>> USER_CHANNELS = new ConcurrentHashMap<>();

    /**
     * Channel -> 用户ID 映射
     */
    private static final Map<Channel, Long> CHANNEL_USER = new ConcurrentHashMap<>();

    private static final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 添加连接（单设备登录：踢掉旧连接）
     */
    public void addChannel(Channel channel, Long userId, String username) {
        // 设置属性
        channel.attr(USER_ID_KEY).set(userId);
        channel.attr(USERNAME_KEY).set(username);

        // 【单设备登录】踢掉该用户的所有旧连接
        Set<Channel> existingChannels = USER_CHANNELS.get(userId);
        if (existingChannels != null && !existingChannels.isEmpty()) {
            log.info("用户 {} 已有 {} 个连接，执行踢下线", userId, existingChannels.size());
            for (Channel oldChannel : existingChannels) {
                if (oldChannel != channel && oldChannel.isActive()) {
                    // 发送踢下线消息
                    try {
                        WSMessage<String> kickedMsg = WSMessage.of(
                            WSMessage.TYPE_KICKED,
                            "您的账号在其他设备登录，您已被迫下线"
                        );
                        String json = objectMapper.writeValueAsString(kickedMsg);
                        oldChannel.writeAndFlush(new TextWebSocketFrame(json));
                        log.info("向旧连接发送踢下线消息: userId={}, channelId={}", userId, oldChannel.id());
                    } catch (Exception e) {
                        log.error("发送踢下线消息失败", e);
                    }
                    // 关闭旧连接
                    oldChannel.close();
                }
            }
            // 清空旧连接记录
            existingChannels.clear();
        }

        // 添加到全局组
        ALL_CHANNELS.add(channel);

        // 添加到用户映射
        USER_CHANNELS.computeIfAbsent(userId, k -> ConcurrentHashMap.newKeySet()).add(channel);
        CHANNEL_USER.put(channel, userId);

        // 同步到 Redis
        try {
            stringRedisTemplate.opsForSet().add(ONLINE_USERS_KEY, String.valueOf(userId));
        } catch (Exception e) {
            log.error("同步在线状态到Redis失败: userId={}", userId, e);
        }

        log.info("用户连接: userId={}, channelId={}, 当前在线: {}", userId, channel.id(), getOnlineCount());
    }

    /**
     * 移除连接
     */
    public void removeChannel(Channel channel) {
        Long userId = CHANNEL_USER.remove(channel);
        if (userId != null) {
            Set<Channel> channels = USER_CHANNELS.get(userId);
            if (channels != null) {
                channels.remove(channel);
                if (channels.isEmpty()) {
                    USER_CHANNELS.remove(userId);
                    // 用户所有连接都断开了，从 Redis 移除
                    try {
                        stringRedisTemplate.opsForSet().remove(ONLINE_USERS_KEY, String.valueOf(userId));
                    } catch (Exception e) {
                        log.error("从Redis移除在线状态失败: userId={}", userId, e);
                    }
                }
            }
            log.info("用户断开: userId={}, channelId={}, 当前在线: {}", userId, channel.id(), getOnlineCount());
        }
        ALL_CHANNELS.remove(channel);
    }

    /**
     * 获取用户ID
     */
    public Long getUserId(Channel channel) {
        return channel.attr(USER_ID_KEY).get();
    }

    /**
     * 获取用户的所有连接
     */
    public Set<Channel> getChannels(Long userId) {
        return USER_CHANNELS.getOrDefault(userId, Set.of());
    }

    /**
     * 用户是否在线
     */
    public boolean isOnline(Long userId) {
        Set<Channel> channels = USER_CHANNELS.get(userId);
        return channels != null && !channels.isEmpty();
    }

    /**
     * 获取在线用户ID列表
     */
    public Set<Long> getOnlineUserIds() {
        return USER_CHANNELS.keySet();
    }

    /**
     * 获取在线用户数
     */
    public int getOnlineCount() {
        return USER_CHANNELS.size();
    }

    /**
     * 获取连接数
     */
    public int getConnectionCount() {
        return ALL_CHANNELS.size();
    }

    /**
     * 发送消息给用户
     */
    public void sendToUser(Long userId, Object message) {
        Set<Channel> channels = getChannels(userId);
        String text = extractText(message);
        for (Channel channel : channels) {
            if (channel.isActive()) {
                channel.writeAndFlush(new TextWebSocketFrame(text));
            }
        }
    }

    /**
     * 发送消息给多个用户
     */
    public void sendToUsers(Set<Long> userIds, Object message) {
        String text = extractText(message);
        for (Long userId : userIds) {
            Set<Channel> channels = getChannels(userId);
            for (Channel channel : channels) {
                if (channel.isActive()) {
                    channel.writeAndFlush(new TextWebSocketFrame(text));
                }
            }
        }
    }

    /**
     * 广播消息
     */
    public void broadcast(Object message) {
        String text = extractText(message);
        for (Channel channel : ALL_CHANNELS) {
            if (channel.isActive()) {
                channel.writeAndFlush(new TextWebSocketFrame(text));
            }
        }
    }

    /**
     * 广播消息（排除某用户）
     */
    public void broadcastExcept(Object message, Long excludeUserId) {
        String text = extractText(message);
        for (Channel channel : ALL_CHANNELS) {
            Long userId = getUserId(channel);
            if (userId != null && !userId.equals(excludeUserId) && channel.isActive()) {
                channel.writeAndFlush(new TextWebSocketFrame(text));
            }
        }
    }

    /**
     * 从消息对象中提取文本内容
     */
    private String extractText(Object message) {
        if (message instanceof TextWebSocketFrame) {
            return ((TextWebSocketFrame) message).text();
        } else if (message instanceof String) {
            return (String) message;
        } else {
            return message.toString();
        }
    }
}
