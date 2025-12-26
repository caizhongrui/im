package com.im.core.controller;

import com.im.common.result.PageResult;
import com.im.common.result.Result;
import com.im.core.dto.request.UpdateUserRequest;
import com.im.core.dto.response.FileResponse;
import com.im.core.dto.response.UserResponse;
import com.im.core.service.FileService;
import com.im.core.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * 用户控制器
 */
@Tag(name = "用户接口")
@Validated
@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final FileService fileService;

    @Operation(summary = "获取当前用户信息")
    @GetMapping("/me")
    public Result<UserResponse> getCurrentUser(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        UserResponse response = userService.getCurrentUser(userId);
        return Result.success(response);
    }

    @Operation(summary = "更新用户信息")
    @PutMapping("/me")
    public Result<UserResponse> updateUser(
            HttpServletRequest request,
            @Valid @RequestBody UpdateUserRequest updateRequest) {
        Long userId = (Long) request.getAttribute("userId");
        UserResponse response = userService.updateUser(userId, updateRequest);
        return Result.success(response);
    }

    @Operation(summary = "上传头像")
    @PostMapping("/avatar")
    public Result<AvatarResponse> uploadAvatar(
            HttpServletRequest request,
            @RequestParam("file") MultipartFile file) {
        Long userId = (Long) request.getAttribute("userId");
        // 上传文件
        FileResponse fileResponse = fileService.uploadFile(userId, file);
        // 更新用户头像
        userService.updateAvatar(userId, fileResponse.getUrl());
        return Result.success(new AvatarResponse(fileResponse.getUrl()));
    }

    @Operation(summary = "修改密码")
    @PutMapping("/password")
    public Result<Void> updatePassword(
            HttpServletRequest request,
            @Valid @RequestBody UpdatePasswordRequest passwordRequest) {
        Long userId = (Long) request.getAttribute("userId");
        userService.updatePassword(userId, passwordRequest.getOldPassword(), passwordRequest.getNewPassword());
        return Result.success();
    }

    @Operation(summary = "更新用户设置")
    @PutMapping("/settings")
    public Result<Void> updateSettings(
            HttpServletRequest request,
            @RequestBody String settings) {
        Long userId = (Long) request.getAttribute("userId");
        userService.updateSettings(userId, settings);
        return Result.success();
    }

    @Operation(summary = "获取用户设置")
    @GetMapping("/settings")
    public Result<String> getSettings(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        String settings = userService.getSettings(userId);
        return Result.success(settings);
    }

    @Operation(summary = "获取用户信息")
    @GetMapping("/{id}")
    public Result<UserResponse> getUserById(@PathVariable Long id) {
        UserResponse response = userService.getUserById(id);
        return Result.success(response);
    }

    @Operation(summary = "搜索用户")
    @GetMapping("/search")
    public Result<PageResult<UserResponse>> searchUsers(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize) {
        PageResult<UserResponse> result = userService.searchUsers(keyword, page, pageSize);
        return Result.success(result);
    }

    /**
     * 修改密码请求
     */
    @Data
    public static class UpdatePasswordRequest {
        @NotBlank(message = "原密码不能为空")
        private String oldPassword;

        @NotBlank(message = "新密码不能为空")
        private String newPassword;
    }

    /**
     * 头像上传响应
     */
    @Data
    public static class AvatarResponse {
        private String url;

        public AvatarResponse(String url) {
            this.url = url;
        }
    }
}
