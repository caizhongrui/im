package com.im.openapi.service.impl;

import com.im.openapi.dto.response.ApiStatsResponse;
import com.im.openapi.entity.ApiCallLog;
import com.im.openapi.mapper.ApiCallLogMapper;
import com.im.openapi.service.ApiLogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * API 调用日志服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ApiLogServiceImpl implements ApiLogService {

    private final ApiCallLogMapper logMapper;

    // 日志保留天数
    private static final int LOG_RETENTION_DAYS = 90;

    @Override
    public void logApiCall(ApiCallLog log) {
        log.setCreatedAt(LocalDateTime.now());
        logMapper.insert(log);
    }

    @Override
    @Async
    public void logApiCallAsync(String clientId, Long userId, String apiPath, String method,
                                String requestParams, Integer responseCode, Integer responseTime,
                                String ipAddress, String userAgent) {
        ApiCallLog log = new ApiCallLog();
        log.setClientId(clientId);
        log.setUserId(userId);
        log.setApiPath(apiPath);
        log.setMethod(method);
        log.setRequestParams(requestParams);
        log.setResponseCode(responseCode);
        log.setResponseTime(responseTime);
        log.setIpAddress(ipAddress);
        log.setUserAgent(userAgent);
        log.setCreatedAt(LocalDateTime.now());
        logMapper.insert(log);
    }

    @Override
    public List<ApiCallLog> getClientLogs(String clientId, int page, int size) {
        int offset = (page - 1) * size;
        return logMapper.findByClientId(clientId, offset, size);
    }

    @Override
    public ApiStatsResponse getApiStats(String clientId, String period) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime startTime;

        switch (period.toUpperCase()) {
            case "TODAY":
                startTime = now.withHour(0).withMinute(0).withSecond(0);
                break;
            case "WEEK":
                startTime = now.minusWeeks(1);
                break;
            case "MONTH":
                startTime = now.minusMonths(1);
                break;
            default:
                startTime = now.withHour(0).withMinute(0).withSecond(0);
        }

        return getApiStats(clientId, startTime, now);
    }

    @Override
    public ApiStatsResponse getApiStats(String clientId, LocalDateTime startTime, LocalDateTime endTime) {
        long totalCalls = logMapper.countByClientAndTimeRange(clientId, startTime, endTime);
        Double avgResponseTime = logMapper.avgResponseTime(clientId, startTime);
        Double errorRate = logMapper.errorRate(clientId, startTime);

        // 计算成功和失败的调用次数
        long failedCalls = (long) (totalCalls * (errorRate != null ? errorRate / 100 : 0));
        long successCalls = totalCalls - failedCalls;

        return ApiStatsResponse.builder()
                .clientId(clientId)
                .period(startTime + " - " + endTime)
                .totalCalls(totalCalls)
                .successCalls(successCalls)
                .failedCalls(failedCalls)
                .avgResponseTime(avgResponseTime != null ? avgResponseTime : 0.0)
                .errorRate(errorRate != null ? errorRate : 0.0)
                .callsByPath(new HashMap<>()) // 可以进一步实现按路径统计
                .callsByResponseCode(new HashMap<>()) // 可以进一步实现按响应码统计
                .startTime(startTime)
                .endTime(endTime)
                .build();
    }

    @Override
    public int cleanupOldLogs(int retentionDays) {
        LocalDateTime cutoff = LocalDateTime.now().minusDays(retentionDays > 0 ? retentionDays : LOG_RETENTION_DAYS);
        int deleted = logMapper.deleteOlderThan(cutoff);
        if (deleted > 0) {
            log.info("清理过期日志: 删除 {} 条记录", deleted);
        }
        return deleted;
    }

    @Override
    @Scheduled(cron = "0 0 3 * * ?") // 每天凌晨3点执行
    public void scheduledCleanup() {
        cleanupOldLogs(LOG_RETENTION_DAYS);
    }
}
