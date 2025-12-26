package com.im.admin.controller;

import com.im.admin.dto.request.ClientQueryRequest;
import com.im.admin.dto.response.AdminClientResponse;
import com.im.admin.dto.response.PageResponse;
import com.im.admin.service.AdminClientService;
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
 * 管理后台 - 接入方管理控制器
 */
@Tag(name = "管理后台 - 接入方管理")
@RestController
@RequestMapping("/admin/clients")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminClientController {

    private final AdminClientService adminClientService;

    @Operation(summary = "分页查询接入方")
    @GetMapping
    public Result<PageResponse<AdminClientResponse>> queryClients(ClientQueryRequest request) {
        return Result.success(adminClientService.queryClients(request));
    }

    @Operation(summary = "获取接入方详情")
    @GetMapping("/{id}")
    public Result<AdminClientResponse> getClientDetail(
            @Parameter(description = "接入方ID") @PathVariable Long id) {
        return Result.success(adminClientService.getClientDetail(id));
    }

    @Operation(summary = "审核通过接入方")
    @PostMapping("/{id}/approve")
    public Result<Void> approveClient(
            @Parameter(description = "接入方ID") @PathVariable Long id) {
        adminClientService.approveClient(id);
        return Result.success();
    }

    @Operation(summary = "拒绝接入方申请")
    @PostMapping("/{id}/reject")
    public Result<Void> rejectClient(
            @Parameter(description = "接入方ID") @PathVariable Long id,
            @RequestBody Map<String, String> body) {
        String reason = body.getOrDefault("reason", "");
        adminClientService.rejectClient(id, reason);
        return Result.success();
    }

    @Operation(summary = "禁用接入方")
    @PostMapping("/{id}/disable")
    public Result<Void> disableClient(
            @Parameter(description = "接入方ID") @PathVariable Long id,
            @RequestBody Map<String, String> body) {
        String reason = body.getOrDefault("reason", "");
        adminClientService.disableClient(id, reason);
        return Result.success();
    }

    @Operation(summary = "启用接入方")
    @PostMapping("/{id}/enable")
    public Result<Void> enableClient(
            @Parameter(description = "接入方ID") @PathVariable Long id) {
        adminClientService.enableClient(id);
        return Result.success();
    }

    @Operation(summary = "重置接入方密钥")
    @PostMapping("/{id}/reset-secret")
    public Result<Map<String, String>> resetClientSecret(
            @Parameter(description = "接入方ID") @PathVariable Long id) {
        String newSecret = adminClientService.resetClientSecret(id);
        return Result.success(Map.of("clientSecret", newSecret));
    }

    @Operation(summary = "删除接入方")
    @DeleteMapping("/{id}")
    public Result<Void> deleteClient(
            @Parameter(description = "接入方ID") @PathVariable Long id) {
        adminClientService.deleteClient(id);
        return Result.success();
    }

    @Operation(summary = "更新接入方权限范围")
    @PutMapping("/{id}/scopes")
    public Result<Void> updateScopes(
            @Parameter(description = "接入方ID") @PathVariable Long id,
            @RequestBody Map<String, List<String>> body) {
        List<String> scopes = body.get("scopes");
        adminClientService.updateScopes(id, scopes);
        return Result.success();
    }

    @Operation(summary = "获取接入方统计")
    @GetMapping("/stats")
    public Result<Map<String, Long>> getClientStats() {
        return Result.success(adminClientService.getClientStats());
    }
}
