package com.im.openapi.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * OAuth 授权码实体
 */
@Data
@TableName("im_oauth_authorization_code")
public class OAuthAuthorizationCode {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 授权码
     */
    private String code;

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
     * 回调地址
     */
    private String redirectUri;

    /**
     * 过期时间
     */
    private LocalDateTime expiresAt;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 是否已使用
     */
    private Boolean used;

    /**
     * 检查是否过期
     */
    public boolean isExpired() {
        return LocalDateTime.now().isAfter(expiresAt);
    }
}
