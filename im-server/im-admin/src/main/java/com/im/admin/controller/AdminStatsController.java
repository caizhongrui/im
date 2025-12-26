package com.im.admin.controller;

import com.im.admin.dto.response.DashboardStatsResponse;
import com.im.admin.service.AdminStatsService;
import com.im.common.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 管理后台 - 数据统计控制器
 */
@Tag(name = "管理后台 - 数据统计")
@RestController
@RequestMapping("/admin/stats")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminStatsController {

    private final AdminStatsService adminStatsService;

    @Operation(summary = "获取仪表盘统计数据")
    @GetMapping("/dashboard")
    public Result<DashboardStatsResponse> getDashboardStats() {
        return Result.success(adminStatsService.getDashboardStats());
    }

    @Operation(summary = "获取消息趋势")
    @GetMapping("/messages/trend")
    public Result<List<DashboardStatsResponse.DailyCount>> getMessagesTrend(
            @Parameter(description = "天数") @RequestParam(defaultValue = "7") int days) {
        return Result.success(adminStatsService.getMessagesTrend(days));
    }

    @Operation(summary = "获取用户增长趋势")
    @GetMapping("/users/trend")
    public Result<List<DashboardStatsResponse.DailyCount>> getUsersTrend(
            @Parameter(description = "天数") @RequestParam(defaultValue = "7") int days) {
        return Result.success(adminStatsService.getUsersTrend(days));
    }

    @Operation(summary = "获取在线用户数")
    @GetMapping("/online-users")
    public Result<Long> getOnlineUsersCount() {
        return Result.success(adminStatsService.getOnlineUsersCount());
    }

    @Operation(summary = "获取文件存储统计")
    @GetMapping("/file-storage")
    public Result<Map<String, Object>> getFileStorageStats() {
        return Result.success(adminStatsService.getFileStorageStats());
    }

    @Operation(summary = "获取会话统计")
    @GetMapping("/conversations")
    public Result<Map<String, Long>> getConversationStats() {
        return Result.success(adminStatsService.getConversationStats());
    }

    @Operation(summary = "获取系统资源使用情况")
    @GetMapping("/system-resources")
    public Result<Map<String, Object>> getSystemResourceStats() {
        return Result.success(adminStatsService.getSystemResourceStats());
    }
}
