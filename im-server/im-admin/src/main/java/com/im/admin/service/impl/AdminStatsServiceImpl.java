package com.im.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.im.admin.dto.response.DashboardStatsResponse;
import com.im.admin.service.AdminStatsService;
import com.im.domain.entity.Conversation;
import com.im.domain.entity.User;
import com.im.domain.mapper.ConversationMapper;
import com.im.domain.mapper.UserMapper;
import com.im.core.service.SearchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.lang.management.OperatingSystemMXBean;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * 管理后台统计服务实现 - 消息统计基于 ES
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AdminStatsServiceImpl implements AdminStatsService {

    private final UserMapper userMapper;
    private final ConversationMapper conversationMapper;
    private final StringRedisTemplate redisTemplate;
    private final SearchService searchService;

    private static final String ONLINE_USERS_KEY = "im:online:users";
    private static final int TYPE_GROUP = 2;

    @Override
    public DashboardStatsResponse getDashboardStats() {
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        LocalDateTime weekAgo = LocalDateTime.now().minusDays(7);

        // 用户统计
        long totalUsers = userMapper.selectCount(null);

        LambdaQueryWrapper<User> todayUserWrapper = new LambdaQueryWrapper<>();
        todayUserWrapper.ge(User::getCreatedAt, todayStart);
        long todayNewUsers = userMapper.selectCount(todayUserWrapper);

        long onlineUsers = getOnlineUsersCount();

        LambdaQueryWrapper<User> activeWrapper = new LambdaQueryWrapper<>();
        activeWrapper.ge(User::getLastLoginTime, weekAgo);
        long activeUsers = userMapper.selectCount(activeWrapper);

        // 消息统计 - 使用 ES
        long totalMessages = searchService.countMessages();
        long todayMessages = searchService.countMessagesByTimeRange(
                todayStart.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME),
                null
        );

        // 消息类型分布 - 使用 ES
        Map<String, Long> messagesByType = searchService.countMessagesByType();

        // 群组统计
        LambdaQueryWrapper<Conversation> groupWrapper = new LambdaQueryWrapper<>();
        groupWrapper.eq(Conversation::getType, TYPE_GROUP);
        long totalGroups = conversationMapper.selectCount(groupWrapper);

        LambdaQueryWrapper<Conversation> todayGroupWrapper = new LambdaQueryWrapper<>();
        todayGroupWrapper.eq(Conversation::getType, TYPE_GROUP)
                        .ge(Conversation::getCreatedAt, todayStart);
        long todayNewGroups = conversationMapper.selectCount(todayGroupWrapper);

        // 趋势数据
        List<DashboardStatsResponse.DailyCount> messagesTrend = getMessagesTrend(7);
        List<DashboardStatsResponse.DailyCount> usersTrend = getUsersTrend(7);

        return DashboardStatsResponse.builder()
                .totalUsers(totalUsers)
                .todayNewUsers(todayNewUsers)
                .onlineUsers(onlineUsers)
                .activeUsers(activeUsers)
                .totalMessages(totalMessages)
                .todayMessages(todayMessages)
                .messagesByType(messagesByType)
                .totalGroups(totalGroups)
                .todayNewGroups(todayNewGroups)
                .messagesTrend(messagesTrend)
                .usersTrend(usersTrend)
                .build();
    }

    @Override
    public List<DashboardStatsResponse.DailyCount> getMessagesTrend(int days) {
        List<DashboardStatsResponse.DailyCount> trend = new ArrayList<>();
        LocalDate today = LocalDate.now();

        for (int i = days - 1; i >= 0; i--) {
            LocalDate date = today.minusDays(i);
            LocalDateTime dayStart = date.atStartOfDay();
            LocalDateTime dayEnd = date.plusDays(1).atStartOfDay();

            // 使用 ES 统计
            long count = searchService.countMessagesByTimeRange(
                    dayStart.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME),
                    dayEnd.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
            );

            trend.add(DashboardStatsResponse.DailyCount.builder()
                    .date(date.toString())
                    .count(count)
                    .build());
        }

        return trend;
    }

    @Override
    public List<DashboardStatsResponse.DailyCount> getUsersTrend(int days) {
        List<DashboardStatsResponse.DailyCount> trend = new ArrayList<>();
        LocalDate today = LocalDate.now();

        for (int i = days - 1; i >= 0; i--) {
            LocalDate date = today.minusDays(i);
            LocalDateTime dayStart = date.atStartOfDay();
            LocalDateTime dayEnd = date.plusDays(1).atStartOfDay();

            LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
            wrapper.ge(User::getCreatedAt, dayStart)
                   .lt(User::getCreatedAt, dayEnd);
            long count = userMapper.selectCount(wrapper);

            trend.add(DashboardStatsResponse.DailyCount.builder()
                    .date(date.toString())
                    .count(count)
                    .build());
        }

        return trend;
    }

    @Override
    public long getOnlineUsersCount() {
        try {
            Long size = redisTemplate.opsForSet().size(ONLINE_USERS_KEY);
            return size != null ? size : 0;
        } catch (Exception e) {
            log.warn("获取在线用户数失败", e);
            return 0;
        }
    }

    @Override
    public Map<String, Object> getFileStorageStats() {
        Map<String, Object> stats = new HashMap<>();
        // TODO: 从 MinIO 获取文件存储统计
        stats.put("totalSize", 0L);
        stats.put("totalFiles", 0L);
        stats.put("imageSize", 0L);
        stats.put("imageCount", 0L);
        stats.put("documentSize", 0L);
        stats.put("documentCount", 0L);
        stats.put("videoSize", 0L);
        stats.put("videoCount", 0L);
        stats.put("otherSize", 0L);
        stats.put("otherCount", 0L);
        return stats;
    }

    @Override
    public Map<String, Long> getConversationStats() {
        Map<String, Long> stats = new HashMap<>();

        // 私聊数量
        LambdaQueryWrapper<Conversation> privateWrapper = new LambdaQueryWrapper<>();
        privateWrapper.eq(Conversation::getType, 1);
        stats.put("private", conversationMapper.selectCount(privateWrapper));

        // 群聊数量
        LambdaQueryWrapper<Conversation> groupWrapper = new LambdaQueryWrapper<>();
        groupWrapper.eq(Conversation::getType, TYPE_GROUP);
        stats.put("group", conversationMapper.selectCount(groupWrapper));

        // 总数
        stats.put("total", conversationMapper.selectCount(null));

        return stats;
    }

    @Override
    public Map<String, Object> getSystemResourceStats() {
        Map<String, Object> stats = new HashMap<>();

        // JVM 内存使用
        MemoryMXBean memoryBean = ManagementFactory.getMemoryMXBean();
        long heapUsed = memoryBean.getHeapMemoryUsage().getUsed();
        long heapMax = memoryBean.getHeapMemoryUsage().getMax();
        stats.put("heapUsed", heapUsed);
        stats.put("heapMax", heapMax);
        stats.put("heapUsage", heapMax > 0 ? (double) heapUsed / heapMax * 100 : 0);

        // CPU 使用率
        OperatingSystemMXBean osBean = ManagementFactory.getOperatingSystemMXBean();
        stats.put("systemLoadAverage", osBean.getSystemLoadAverage());
        stats.put("availableProcessors", osBean.getAvailableProcessors());

        // 运行时间
        long uptime = ManagementFactory.getRuntimeMXBean().getUptime();
        stats.put("uptimeMillis", uptime);
        stats.put("uptimeHours", uptime / 1000.0 / 60 / 60);

        // 线程信息
        stats.put("threadCount", ManagementFactory.getThreadMXBean().getThreadCount());
        stats.put("peakThreadCount", ManagementFactory.getThreadMXBean().getPeakThreadCount());

        return stats;
    }
}
