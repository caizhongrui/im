package com.im.api.service;

import com.im.core.dto.request.LoginRequest;
import com.im.core.dto.request.RegisterRequest;
import com.im.core.dto.response.LoginResponse;
import com.im.core.dto.response.UserResponse;

/**
 * 认证服务接口
 */
public interface AuthService {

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
}
