package com.im.openapi.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * OAuth 访问令牌实体
 */
@Data
@TableName("im_oauth_access_token")
public class OAuthAccessToken {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 访问令牌
     */
    private String accessToken;

    /**
     * 刷新令牌
     */
    private String refreshToken;

    /**
     * 客户端 ID
     */
    private String clientId;

    /**
     * 用户 ID
     */
    private Long userId;

    /**
     * 授权范围
     */
    private String scope;

    /**
     * 过期时间
     */
    private LocalDateTime expiresAt;

    /**
     * 刷新令牌过期时间
     */
    private LocalDateTime refreshExpiresAt;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 是否已撤销
     */
    private Boolean revoked;

    /**
     * 检查是否过期
     */
    public boolean isExpired() {
        return LocalDateTime.now().isAfter(expiresAt);
    }

    /**
     * 检查刷新令牌是否过期
     */
    public boolean isRefreshExpired() {
        return refreshExpiresAt != null && LocalDateTime.now().isAfter(refreshExpiresAt);
    }
}
