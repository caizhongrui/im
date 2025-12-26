package com.im.openapi.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * OAuth 令牌请求
 */
@Data
public class TokenRequest {

    /**
     * 授权类型
     */
    @NotBlank(message = "grant_type 不能为空")
    private String grantType;

    /**
     * 客户端 ID
     */
    @NotBlank(message = "client_id 不能为空")
    private String clientId;

    /**
     * 客户端密钥
     */
    @NotBlank(message = "client_secret 不能为空")
    private String clientSecret;

    /**
     * 授权码（authorization_code 模式）
     */
    private String code;

    /**
     * 回调地址
     */
    private String redirectUri;

    /**
     * 刷新令牌（refresh_token 模式）
     */
    private String refreshToken;

    /**
     * 授权范围（client_credentials 模式）
     */
    private String scope;

    // Grant Type 常量
    public static final String GRANT_AUTHORIZATION_CODE = "authorization_code";
    public static final String GRANT_REFRESH_TOKEN = "refresh_token";
    public static final String GRANT_CLIENT_CREDENTIALS = "client_credentials";
}
