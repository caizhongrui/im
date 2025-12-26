package com.im.openapi.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * OAuth 授权请求
 */
@Data
public class AuthorizeRequest {

    /**
     * 响应类型（code）
     */
    @NotBlank(message = "response_type 不能为空")
    private String responseType;

    /**
     * 客户端 ID
     */
    @NotBlank(message = "client_id 不能为空")
    private String clientId;

    /**
     * 回调地址
     */
    @NotBlank(message = "redirect_uri 不能为空")
    private String redirectUri;

    /**
     * 授权范围
     */
    private String scope;

    /**
     * 状态值（防 CSRF）
     */
    private String state;
}
