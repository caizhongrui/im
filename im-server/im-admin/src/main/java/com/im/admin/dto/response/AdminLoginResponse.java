package com.im.admin.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 管理员登录响应
 */
@Data
@Builder
public class AdminLoginResponse {

    /**
     * 访问令牌
     */
    private String accessToken;

    /**
     * 刷新令牌
     */
    private String refreshToken;

    /**
     * 过期时间（毫秒）
     */
    private Long expiresIn;

    /**
     * 管理员信息
     */
    private AdminInfo admin;

    @Data
    @Builder
    public static class AdminInfo {
        private Long id;
        private String username;
        private String nickname;
        private String avatar;
        private String email;
        private String phone;
        private String role;
        private String status;
        private LocalDateTime lastLoginTime;
        private LocalDateTime createdAt;
    }
}
