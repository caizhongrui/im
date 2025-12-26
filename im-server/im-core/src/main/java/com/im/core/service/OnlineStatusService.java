package com.im.core.service;

import java.util.Collection;
import java.util.Map;

/**
 * 在线状态服务
 */
public interface OnlineStatusService {

    /**
     * 检查用户是否在线
     */
    boolean isOnline(Long userId);

    /**
     * 批量检查用户在线状态
     */
    Map<Long, Boolean> getOnlineStatus(Collection<Long> userIds);
}
