package com.im.core.service.impl;

import com.im.core.service.OnlineStatusService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

/**
 * 在线状态服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OnlineStatusServiceImpl implements OnlineStatusService {

    private final StringRedisTemplate stringRedisTemplate;

    /**
     * Redis 在线用户集合 key（与 im-websocket 的 ChannelManager 保持一致）
     */
    private static final String ONLINE_USERS_KEY = "im:online:users";

    @Override
    public boolean isOnline(Long userId) {
        try {
            Boolean isMember = stringRedisTemplate.opsForSet().isMember(ONLINE_USERS_KEY, String.valueOf(userId));
            return Boolean.TRUE.equals(isMember);
        } catch (Exception e) {
            log.error("检查用户在线状态失败: userId={}", userId, e);
            return false;
        }
    }

    @Override
    public Map<Long, Boolean> getOnlineStatus(Collection<Long> userIds) {
        Map<Long, Boolean> result = new HashMap<>();
        for (Long userId : userIds) {
            result.put(userId, isOnline(userId));
        }
        return result;
    }
}
