package com.im.admin.service;

import com.im.admin.dto.request.AdminLoginRequest;
import com.im.admin.dto.response.AdminLoginResponse;

/**
 * 管理员认证服务接口
 */
public interface AdminAuthService {

    /**
     * 管理员登录
     *
     * @param request 登录请求
     * @param ip      客户端IP
     * @return 登录响应
     */
    AdminLoginResponse login(AdminLoginRequest request, String ip);

    /**
     * 刷新令牌
     *
     * @param refreshToken 刷新令牌
     * @return 新的登录响应
     */
    AdminLoginResponse refreshToken(String refreshToken);
}
