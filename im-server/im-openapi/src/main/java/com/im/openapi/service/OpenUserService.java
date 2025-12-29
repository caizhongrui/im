package com.im.openapi.service;

import com.im.openapi.dto.request.OpenCreateUserRequest;
import com.im.openapi.dto.response.OpenUserResponse;

import java.util.List;

/**
 * 开放平台 - 用户服务接口
 */
public interface OpenUserService {

    /**
     * 创建用户
     */
    OpenUserResponse createUser(OpenCreateUserRequest request);

    /**
     * 获取用户详情
     */
    OpenUserResponse getUserById(Long userId);

    /**
     * 根据用户名获取用户
     */
    OpenUserResponse getUserByUsername(String username);

    /**
     * 搜索用户
     */
    List<OpenUserResponse> searchUsers(String keyword, int page, int size);

    /**
     * 更新用户信息
     */
    OpenUserResponse updateUser(Long userId, String nickname, String avatar, String email, String phone);

    /**
     * 禁用用户
     */
    void disableUser(Long userId, String reason);

    /**
     * 启用用户
     */
    void enableUser(Long userId);

    /**
     * 重置用户密码
     */
    String resetPassword(Long userId, String newPassword);

    /**
     * 删除用户
     */
    void deleteUser(Long userId);
}
