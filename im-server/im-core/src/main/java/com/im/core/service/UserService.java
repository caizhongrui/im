package com.im.core.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.im.common.result.PageResult;
import com.im.core.dto.request.LoginRequest;
import com.im.core.dto.request.RegisterRequest;
import com.im.core.dto.request.UpdateUserRequest;
import com.im.core.dto.response.LoginResponse;
import com.im.core.dto.response.UserResponse;
import com.im.domain.entity.User;

/**
 * 用户服务接口
 */
public interface UserService extends IService<User> {

    /**
     * 用户登录
     */
    LoginResponse login(LoginRequest request, String ip);

    /**
     * 用户注册
     */
    UserResponse register(RegisterRequest request);

    /**
     * 刷新令牌
     */
    LoginResponse refreshToken(String refreshToken);

    /**
     * 获取当前用户信息
     */
    UserResponse getCurrentUser(Long userId);

    /**
     * 更新用户信息
     */
    UserResponse updateUser(Long userId, UpdateUserRequest request);

    /**
     * 修改密码
     */
    void updatePassword(Long userId, String oldPassword, String newPassword);

    /**
     * 根据ID获取用户
     */
    UserResponse getUserById(Long userId);

    /**
     * 搜索用户
     */
    PageResult<UserResponse> searchUsers(String keyword, int page, int pageSize);

    /**
     * 根据用户名获取用户
     */
    User getByUsername(String username);

    /**
     * 更新用户设置
     */
    void updateSettings(Long userId, String settings);

    /**
     * 获取用户设置
     */
    String getSettings(Long userId);

    /**
     * 更新用户头像
     */
    void updateAvatar(Long userId, String avatarUrl);
}
