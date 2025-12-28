package com.im.admin.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.im.admin.dto.request.ApiLogQueryRequest;
import com.im.admin.dto.response.ApiLogStatsResponse;
import com.im.admin.dto.response.PageResponse;
import com.im.admin.service.AdminApiLogService;
import com.im.common.result.Result;
import com.im.openapi.entity.ApiCallLog;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * API 调用日志控制器
 */
@RestController
@RequestMapping("/admin/api")
@RequiredArgsConstructor
public class AdminApiLogController {

    private final AdminApiLogService adminApiLogService;

    /**
     * 分页查询 API 调用日志
     */
    @GetMapping("/logs")
    public Result<PageResponse<ApiCallLog>> queryLogs(ApiLogQueryRequest request) {
        IPage<ApiCallLog> page = adminApiLogService.queryLogs(request);
        return Result.success(PageResponse.of(page));
    }

    /**
     * 获取 API 统计信息
     */
    @GetMapping("/stats")
    public Result<ApiLogStatsResponse> getStats() {
        ApiLogStatsResponse stats = adminApiLogService.getStats();
        return Result.success(stats);
    }

    /**
     * 获取 API 调用排行
     */
    @GetMapping("/stats/top-apis")
    public Result<ApiLogStatsResponse.ApiRank[]> getTopApis(
            @RequestParam(defaultValue = "10") int limit) {
        return Result.success(adminApiLogService.getTopApis(limit));
    }

    /**
     * 获取客户端调用排行
     */
    @GetMapping("/stats/top-clients")
    public Result<ApiLogStatsResponse.ClientRank[]> getTopClients(
            @RequestParam(defaultValue = "10") int limit) {
        return Result.success(adminApiLogService.getTopClients(limit));
    }
}
