package com.im.admin.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * 仪表盘统计响应
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardStatsResponse {

    // ============ 用户统计 ============

    /**
     * 总用户数
     */
    private Long totalUsers;

    /**
     * 今日新增用户数
     */
    private Long todayNewUsers;

    /**
     * 当前在线用户数
     */
    private Long onlineUsers;

    /**
     * 活跃用户数（7天内登录）
     */
    private Long activeUsers;

    // ============ 消息统计 ============

    /**
     * 总消息数
     */
    private Long totalMessages;

    /**
     * 今日消息数
     */
    private Long todayMessages;

    /**
     * 消息类型分布
     */
    private Map<String, Long> messagesByType;

    // ============ 群组统计 ============

    /**
     * 总群组数
     */
    private Long totalGroups;

    /**
     * 今日新建群组数
     */
    private Long todayNewGroups;

    // ============ 会话统计 ============

    /**
     * 总会话数
     */
    private Long totalConversations;

    /**
     * 私聊会话数
     */
    private Long privateConversations;

    /**
     * 群聊会话数
     */
    private Long groupConversations;

    // ============ 文件统计 ============

    /**
     * 总文件数
     */
    private Long totalFiles;

    /**
     * 总文件大小（字节）
     */
    private Long totalFileSize;

    // ============ 趋势数据 ============

    /**
     * 近7天每日消息数
     */
    private List<DailyCount> messagesTrend;

    /**
     * 近7天每日新增用户数
     */
    private List<DailyCount> usersTrend;

    /**
     * 每日统计数据
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DailyCount {
        private String date;
        private Long count;
    }
}
