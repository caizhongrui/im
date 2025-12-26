package com.im.admin.service;

import com.im.admin.dto.response.DashboardStatsResponse;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 管理后台统计服务接口
 */
public interface AdminStatsService {

    /**
     * 获取仪表盘统计数据
     */
    DashboardStatsResponse getDashboardStats();

    /**
     * 获取每日消息趋势
     */
    List<DashboardStatsResponse.DailyCount> getMessagesTrend(int days);

    /**
     * 获取每日新增用户趋势
     */
    List<DashboardStatsResponse.DailyCount> getUsersTrend(int days);

    /**
     * 获取在线用户数
     */
    long getOnlineUsersCount();

    /**
     * 获取文件存储统计
     */
    Map<String, Object> getFileStorageStats();

    /**
     * 获取会话统计
     */
    Map<String, Long> getConversationStats();

    /**
     * 获取系统资源使用情况
     */
    Map<String, Object> getSystemResourceStats();
}
