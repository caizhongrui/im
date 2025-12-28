package com.im.admin.service;

import com.im.admin.dto.request.CreateUserRequest;
import com.im.admin.dto.request.UserQueryRequest;
import com.im.admin.dto.response.AdminUserResponse;
import com.im.admin.dto.response.PageResponse;

/**
 * 管理后台用户服务接口
 */
public interface AdminUserService {

    /**
     * 创建用户
     */
    AdminUserResponse createUser(CreateUserRequest request);

    /**
     * 分页查询用户
     */
    PageResponse<AdminUserResponse> queryUsers(UserQueryRequest request);

    /**
     * 获取用户详情
     */
    AdminUserResponse getUserDetail(Long userId);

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
    String resetPassword(Long userId);

    /**
     * 删除用户
     */
    void deleteUser(Long userId);

    /**
     * 获取用户总数
     */
    long countUsers();

    /**
     * 获取今日新增用户数
     */
    long countTodayNewUsers();

    /**
     * 获取活跃用户数
     */
    long countActiveUsers(int days);
}
