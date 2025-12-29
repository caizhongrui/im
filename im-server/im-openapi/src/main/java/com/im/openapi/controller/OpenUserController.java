package com.im.openapi.controller;

import com.im.common.result.Result;
import com.im.openapi.dto.request.OpenCreateUserRequest;
import com.im.openapi.dto.request.OpenUpdateUserRequest;
import com.im.openapi.dto.response.OpenUserResponse;
import com.im.openapi.service.OpenUserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 开放平台 - 用户管理 API
 *
 * 需要 OAuth 2.0 访问令牌认证
 * 路径前缀: /open/api/users
 * 逻辑与管理后台 AdminUserController 保持一致
 */
@Slf4j
@RestController
@RequestMapping("/open/api/users")
@RequiredArgsConstructor
public class OpenUserController {

    private final OpenUserService openUserService;

    /**
     * 创建用户
     *
     * 需要 scope: user:write
     */
    @PostMapping
    public Result<OpenUserResponse> createUser(@Valid @RequestBody OpenCreateUserRequest request) {
        OpenUserResponse response = openUserService.createUser(request);
        return Result.success(response);
    }

    /**
     * 获取用户信息
     *
     * 需要 scope: user:read
     */
    @GetMapping("/{userId}")
    public Result<OpenUserResponse> getUser(@PathVariable Long userId) {
        OpenUserResponse response = openUserService.getUserById(userId);
        return Result.success(response);
    }

    /**
     * 根据用户名获取用户
     *
     * 需要 scope: user:read
     */
    @GetMapping("/username/{username}")
    public Result<OpenUserResponse> getUserByUsername(@PathVariable String username) {
        OpenUserResponse response = openUserService.getUserByUsername(username);
        return Result.success(response);
    }

    /**
     * 搜索用户
     *
     * 需要 scope: user:read
     */
    @GetMapping("/search")
    public Result<List<OpenUserResponse>> searchUsers(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        List<OpenUserResponse> result = openUserService.searchUsers(keyword, page, size);
        return Result.success(result);
    }

    /**
     * 更新用户信息
     *
     * 需要 scope: user:write
     */
    @PutMapping("/{userId}")
    public Result<OpenUserResponse> updateUser(
            @PathVariable Long userId,
            @Valid @RequestBody OpenUpdateUserRequest request) {
        OpenUserResponse response = openUserService.updateUser(
                userId,
                request.getNickname(),
                request.getAvatar(),
                request.getEmail(),
                request.getPhone()
        );
        return Result.success(response);
    }

    /**
     * 禁用用户
     *
     * 需要 scope: user:write
     */
    @PostMapping("/{userId}/disable")
    public Result<Void> disableUser(
            @PathVariable Long userId,
            @RequestBody(required = false) Map<String, String> body) {
        String reason = body != null ? body.getOrDefault("reason", "") : "";
        openUserService.disableUser(userId, reason);
        return Result.success();
    }

    /**
     * 启用用户
     *
     * 需要 scope: user:write
     */
    @PostMapping("/{userId}/enable")
    public Result<Void> enableUser(@PathVariable Long userId) {
        openUserService.enableUser(userId);
        return Result.success();
    }

    /**
     * 重置用户密码
     *
     * 需要 scope: user:write
     */
    @PostMapping("/{userId}/reset-password")
    public Result<Map<String, String>> resetPassword(
            @PathVariable Long userId,
            @RequestBody Map<String, String> body) {
        String newPassword = body.get("newPassword");
        if (newPassword == null || newPassword.length() < 6) {
            return Result.fail("密码长度不能少于6位");
        }
        openUserService.resetPassword(userId, newPassword);
        return Result.success(Map.of("message", "密码重置成功"));
    }

    /**
     * 删除用户
     *
     * 需要 scope: user:write
     */
    @DeleteMapping("/{userId}")
    public Result<Void> deleteUser(@PathVariable Long userId) {
        openUserService.deleteUser(userId);
        return Result.success();
    }
}
