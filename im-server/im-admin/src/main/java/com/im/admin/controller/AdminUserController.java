package com.im.admin.controller;

import com.im.admin.dto.request.CreateUserRequest;
import com.im.admin.dto.request.UserQueryRequest;
import jakarta.validation.Valid;
import com.im.admin.dto.response.AdminUserResponse;
import com.im.admin.dto.response.PageResponse;
import com.im.admin.service.AdminUserService;
import com.im.common.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 管理后台 - 用户管理控制器
 */
@Tag(name = "管理后台 - 用户管理")
@RestController
@RequestMapping("/admin/users")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminUserController {

    private final AdminUserService adminUserService;

    @Operation(summary = "创建用户")
    @PostMapping
    public Result<AdminUserResponse> createUser(@Valid @RequestBody CreateUserRequest request) {
        return Result.success(adminUserService.createUser(request));
    }

    @Operation(summary = "分页查询用户")
    @GetMapping
    public Result<PageResponse<AdminUserResponse>> queryUsers(UserQueryRequest request) {
        return Result.success(adminUserService.queryUsers(request));
    }

    @Operation(summary = "获取用户详情")
    @GetMapping("/{userId}")
    public Result<AdminUserResponse> getUserDetail(
            @Parameter(description = "用户ID") @PathVariable Long userId) {
        return Result.success(adminUserService.getUserDetail(userId));
    }

    @Operation(summary = "禁用用户")
    @PostMapping("/{userId}/disable")
    public Result<Void> disableUser(
            @Parameter(description = "用户ID") @PathVariable Long userId,
            @RequestBody Map<String, String> body) {
        String reason = body.getOrDefault("reason", "");
        adminUserService.disableUser(userId, reason);
        return Result.success();
    }

    @Operation(summary = "启用用户")
    @PostMapping("/{userId}/enable")
    public Result<Void> enableUser(
            @Parameter(description = "用户ID") @PathVariable Long userId) {
        adminUserService.enableUser(userId);
        return Result.success();
    }

    @Operation(summary = "重置用户密码")
    @PostMapping("/{userId}/reset-password")
    public Result<Map<String, String>> resetPassword(
            @Parameter(description = "用户ID") @PathVariable Long userId) {
        String newPassword = adminUserService.resetPassword(userId);
        return Result.success(Map.of("newPassword", newPassword));
    }

    @Operation(summary = "删除用户")
    @DeleteMapping("/{userId}")
    public Result<Void> deleteUser(
            @Parameter(description = "用户ID") @PathVariable Long userId) {
        adminUserService.deleteUser(userId);
        return Result.success();
    }

    @Operation(summary = "获取用户统计")
    @GetMapping("/stats")
    public Result<Map<String, Long>> getUserStats() {
        return Result.success(Map.of(
                "total", adminUserService.countUsers(),
                "todayNew", adminUserService.countTodayNewUsers(),
                "active7Days", adminUserService.countActiveUsers(7),
                "active30Days", adminUserService.countActiveUsers(30)
        ));
    }
}
