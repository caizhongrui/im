package com.im.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.im.admin.dto.request.ApiLogQueryRequest;
import com.im.admin.dto.response.ApiLogStatsResponse;
import com.im.admin.service.AdminApiLogService;
import com.im.openapi.entity.ApiCallLog;
import com.im.openapi.entity.OAuthClient;
import com.im.openapi.mapper.ApiCallLogMapper;
import com.im.openapi.mapper.OAuthClientMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 管理员 API 日志服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AdminApiLogServiceImpl implements AdminApiLogService {

    private final ApiCallLogMapper apiCallLogMapper;
    private final OAuthClientMapper oAuthClientMapper;
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public IPage<ApiCallLog> queryLogs(ApiLogQueryRequest request) {
        Page<ApiCallLog> page = new Page<>(request.getPage(), request.getSize());

        LambdaQueryWrapper<ApiCallLog> wrapper = new LambdaQueryWrapper<>();

        if (StringUtils.hasText(request.getClientId())) {
            wrapper.eq(ApiCallLog::getClientId, request.getClientId());
        }
        if (StringUtils.hasText(request.getApiPath())) {
            wrapper.like(ApiCallLog::getApiPath, request.getApiPath());
        }
        if (StringUtils.hasText(request.getMethod())) {
            wrapper.eq(ApiCallLog::getMethod, request.getMethod());
        }
        if (request.getResponseCode() != null) {
            wrapper.eq(ApiCallLog::getResponseCode, request.getResponseCode());
        }
        if (StringUtils.hasText(request.getStartTime())) {
            wrapper.ge(ApiCallLog::getCreatedAt, LocalDateTime.parse(request.getStartTime(), FORMATTER));
        }
        if (StringUtils.hasText(request.getEndTime())) {
            wrapper.le(ApiCallLog::getCreatedAt, LocalDateTime.parse(request.getEndTime(), FORMATTER));
        }

        wrapper.orderByDesc(ApiCallLog::getCreatedAt);

        return apiCallLogMapper.selectPage(page, wrapper);
    }

    @Override
    public ApiLogStatsResponse getStats() {
        // 今日开始时间
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        // 本月开始时间
        LocalDateTime monthStart = LocalDate.now().withDayOfMonth(1).atStartOfDay();

        // 查询今日调用次数
        LambdaQueryWrapper<ApiCallLog> todayWrapper = new LambdaQueryWrapper<>();
        todayWrapper.ge(ApiCallLog::getCreatedAt, todayStart);
        long todayCalls = apiCallLogMapper.selectCount(todayWrapper);

        // 查询本月调用次数
        LambdaQueryWrapper<ApiCallLog> monthWrapper = new LambdaQueryWrapper<>();
        monthWrapper.ge(ApiCallLog::getCreatedAt, monthStart);
        long monthCalls = apiCallLogMapper.selectCount(monthWrapper);

        // 查询总调用次数
        long totalCalls = apiCallLogMapper.selectCount(null);

        // 查询平均响应时间
        LambdaQueryWrapper<ApiCallLog> avgWrapper = new LambdaQueryWrapper<>();
        avgWrapper.ge(ApiCallLog::getCreatedAt, todayStart);
        avgWrapper.select(ApiCallLog::getResponseTime);
        List<ApiCallLog> logs = apiCallLogMapper.selectList(avgWrapper);
        double avgResponseTime = logs.stream()
                .filter(l -> l.getResponseTime() != null)
                .mapToInt(ApiCallLog::getResponseTime)
                .average()
                .orElse(0.0);

        // 计算错误率
        LambdaQueryWrapper<ApiCallLog> errorWrapper = new LambdaQueryWrapper<>();
        errorWrapper.ge(ApiCallLog::getCreatedAt, todayStart);
        errorWrapper.ge(ApiCallLog::getResponseCode, 400);
        long errorCount = apiCallLogMapper.selectCount(errorWrapper);
        double errorRate = todayCalls > 0 ? (errorCount * 100.0 / todayCalls) : 0.0;

        // 调用趋势（最近7天）
        List<ApiLogStatsResponse.TrendItem> trend = new ArrayList<>();
        for (int i = 6; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            LocalDateTime start = date.atStartOfDay();
            LocalDateTime end = date.plusDays(1).atStartOfDay();

            LambdaQueryWrapper<ApiCallLog> trendWrapper = new LambdaQueryWrapper<>();
            trendWrapper.ge(ApiCallLog::getCreatedAt, start);
            trendWrapper.lt(ApiCallLog::getCreatedAt, end);
            long count = apiCallLogMapper.selectCount(trendWrapper);

            trend.add(ApiLogStatsResponse.TrendItem.builder()
                    .date(date.toString())
                    .count(count)
                    .build());
        }

        return ApiLogStatsResponse.builder()
                .todayCalls(todayCalls)
                .monthCalls(monthCalls)
                .totalCalls(totalCalls)
                .avgResponseTime(Math.round(avgResponseTime * 100.0) / 100.0)
                .errorRate(Math.round(errorRate * 100.0) / 100.0)
                .topApis(Arrays.asList(getTopApis(10)))
                .topClients(Arrays.asList(getTopClients(10)))
                .callsTrend(trend)
                .build();
    }

    @Override
    public ApiLogStatsResponse.ApiRank[] getTopApis(int limit) {
        // 使用分组统计
        LambdaQueryWrapper<ApiCallLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.select(ApiCallLog::getApiPath, ApiCallLog::getMethod);
        List<ApiCallLog> logs = apiCallLogMapper.selectList(wrapper);

        // 按 path+method 分组统计
        Map<String, Long> countMap = logs.stream()
                .collect(Collectors.groupingBy(
                        l -> l.getApiPath() + "|" + l.getMethod(),
                        Collectors.counting()
                ));

        return countMap.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(limit)
                .map(e -> {
                    String[] parts = e.getKey().split("\\|");
                    return ApiLogStatsResponse.ApiRank.builder()
                            .apiPath(parts[0])
                            .method(parts.length > 1 ? parts[1] : "GET")
                            .count(e.getValue())
                            .build();
                })
                .toArray(ApiLogStatsResponse.ApiRank[]::new);
    }

    @Override
    public ApiLogStatsResponse.ClientRank[] getTopClients(int limit) {
        // 按 clientId 分组统计
        LambdaQueryWrapper<ApiCallLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.select(ApiCallLog::getClientId);
        List<ApiCallLog> logs = apiCallLogMapper.selectList(wrapper);

        Map<String, Long> countMap = logs.stream()
                .filter(l -> l.getClientId() != null)
                .collect(Collectors.groupingBy(
                        ApiCallLog::getClientId,
                        Collectors.counting()
                ));

        // 获取客户端名称
        Set<String> clientIds = countMap.keySet();
        Map<String, String> clientNames = new HashMap<>();
        if (!clientIds.isEmpty()) {
            LambdaQueryWrapper<OAuthClient> clientWrapper = new LambdaQueryWrapper<>();
            clientWrapper.in(OAuthClient::getClientId, clientIds);
            List<OAuthClient> clients = oAuthClientMapper.selectList(clientWrapper);
            clientNames = clients.stream()
                    .collect(Collectors.toMap(OAuthClient::getClientId, OAuthClient::getName));
        }

        final Map<String, String> finalClientNames = clientNames;
        return countMap.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(limit)
                .map(e -> ApiLogStatsResponse.ClientRank.builder()
                        .clientId(e.getKey())
                        .clientName(finalClientNames.getOrDefault(e.getKey(), e.getKey()))
                        .count(e.getValue())
                        .build())
                .toArray(ApiLogStatsResponse.ClientRank[]::new);
    }
}
