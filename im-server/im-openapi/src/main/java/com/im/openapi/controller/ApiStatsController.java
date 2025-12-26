package com.im.openapi.controller;

import com.im.common.result.Result;
import com.im.openapi.dto.response.ApiStatsResponse;
import com.im.openapi.entity.ApiCallLog;
import com.im.openapi.service.ApiLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * API 统计控制器
 */
@RestController
@RequestMapping("/api/oauth/clients/{clientId}/stats")
@RequiredArgsConstructor
public class ApiStatsController {

    private final ApiLogService apiLogService;

    /**
     * 获取 API 统计信息
     *
     * @param clientId 客户端 ID
     * @param period   统计周期（TODAY, WEEK, MONTH）
     */
    @GetMapping
    public Result<ApiStatsResponse> getApiStats(
            @PathVariable String clientId,
            @RequestParam(defaultValue = "TODAY") String period) {
        ApiStatsResponse stats = apiLogService.getApiStats(clientId, period);
        return Result.success(stats);
    }

    /**
     * 获取指定时间范围的 API 统计信息
     */
    @GetMapping("/range")
    public Result<ApiStatsResponse> getApiStatsRange(
            @PathVariable String clientId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime) {
        ApiStatsResponse stats = apiLogService.getApiStats(clientId, startTime, endTime);
        return Result.success(stats);
    }

    /**
     * 获取 API 调用日志
     */
    @GetMapping("/logs")
    public Result<List<ApiCallLog>> getApiLogs(
            @PathVariable String clientId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        List<ApiCallLog> logs = apiLogService.getClientLogs(clientId, page, size);
        return Result.success(logs);
    }
}
