package com.im.openapi.service;

import com.im.openapi.dto.response.ApiStatsResponse;
import com.im.openapi.entity.ApiCallLog;

import java.time.LocalDateTime;
import java.util.List;

/**
 * API 调用日志服务接口
 */
public interface ApiLogService {

    /**
     * 记录 API 调用
     *
     * @param log 调用日志
     */
    void logApiCall(ApiCallLog log);

    /**
     * 异步记录 API 调用
     *
     * @param clientId      客户端 ID
     * @param userId        用户 ID
     * @param apiPath       API 路径
     * @param method        请求方法
     * @param requestParams 请求参数
     * @param responseCode  响应码
     * @param responseTime  响应时间（毫秒）
     * @param ipAddress     IP 地址
     * @param userAgent     User-Agent
     */
    void logApiCallAsync(String clientId, Long userId, String apiPath, String method,
                         String requestParams, Integer responseCode, Integer responseTime,
                         String ipAddress, String userAgent);

    /**
     * 获取客户端的调用日志
     *
     * @param clientId 客户端 ID
     * @param page     页码
     * @param size     每页大小
     * @return 调用日志列表
     */
    List<ApiCallLog> getClientLogs(String clientId, int page, int size);

    /**
     * 获取 API 统计信息
     *
     * @param clientId  客户端 ID
     * @param period    统计周期（TODAY, WEEK, MONTH）
     * @return 统计信息
     */
    ApiStatsResponse getApiStats(String clientId, String period);

    /**
     * 获取时间范围内的统计信息
     *
     * @param clientId  客户端 ID
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return 统计信息
     */
    ApiStatsResponse getApiStats(String clientId, LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 清理过期日志
     *
     * @param retentionDays 保留天数
     * @return 删除的记录数
     */
    int cleanupOldLogs(int retentionDays);

    /**
     * 定时清理过期日志（默认保留90天）
     */
    void scheduledCleanup();
}
