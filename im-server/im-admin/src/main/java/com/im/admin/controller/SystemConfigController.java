package com.im.admin.controller;

import com.im.admin.dto.request.SystemConfigRequest;
import com.im.admin.entity.SystemConfig;
import com.im.admin.service.SystemConfigService;
import com.im.common.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 管理后台 - 系统配置控制器
 */
@Tag(name = "管理后台 - 系统配置")
@RestController
@RequestMapping("/admin/config")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class SystemConfigController {

    private final SystemConfigService systemConfigService;

    @Operation(summary = "获取所有配置")
    @GetMapping
    public Result<List<SystemConfig>> getAllConfigs() {
        return Result.success(systemConfigService.getAllConfigs());
    }

    @Operation(summary = "获取分组配置")
    @GetMapping("/group/{group}")
    public Result<List<SystemConfig>> getConfigsByGroup(
            @Parameter(description = "配置分组") @PathVariable String group) {
        return Result.success(systemConfigService.getConfigsByGroup(group));
    }

    @Operation(summary = "获取单个配置")
    @GetMapping("/{key}")
    public Result<SystemConfig> getConfig(
            @Parameter(description = "配置键") @PathVariable String key) {
        return Result.success(systemConfigService.getConfig(key));
    }

    @Operation(summary = "设置配置")
    @PostMapping
    public Result<Void> setConfig(@Valid @RequestBody SystemConfigRequest request) {
        systemConfigService.setConfig(request);
        return Result.success();
    }

    @Operation(summary = "批量设置配置")
    @PostMapping("/batch")
    public Result<Void> batchSetConfigs(@RequestBody List<SystemConfigRequest> requests) {
        systemConfigService.batchSetConfigs(requests);
        return Result.success();
    }

    @Operation(summary = "删除配置")
    @DeleteMapping("/{key}")
    public Result<Void> deleteConfig(
            @Parameter(description = "配置键") @PathVariable String key) {
        systemConfigService.deleteConfig(key);
        return Result.success();
    }

    @Operation(summary = "获取所有配置分组")
    @GetMapping("/groups")
    public Result<List<String>> getConfigGroups() {
        return Result.success(systemConfigService.getConfigGroups());
    }

    @Operation(summary = "刷新配置缓存")
    @PostMapping("/refresh")
    public Result<Void> refreshCache() {
        systemConfigService.refreshCache();
        return Result.success();
    }
}
