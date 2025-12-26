package com.im.core.dto.response;

import lombok.Builder;
import lombok.Data;

/**
 * 登录响应
 */
@Data
@Builder
public class LoginResponse {

    /**
     * 访问令牌
     */
    private String accessToken;

    /**
     * 刷新令牌
     */
    private String refreshToken;

    /**
     * 过期时间(毫秒)
     */
    private Long expiresIn;

    /**
     * 用户信息
     */
    private UserResponse user;
}
