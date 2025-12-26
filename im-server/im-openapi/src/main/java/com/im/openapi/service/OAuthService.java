package com.im.openapi.service;

import com.im.openapi.dto.request.AuthorizeRequest;
import com.im.openapi.dto.request.TokenRequest;
import com.im.openapi.dto.response.TokenResponse;
import com.im.openapi.entity.OAuthAccessToken;

/**
 * OAuth 服务接口
 */
public interface OAuthService {

    /**
     * 生成授权码
     *
     * @param userId  用户 ID
     * @param request 授权请求
     * @return 授权码
     */
    String generateAuthorizationCode(Long userId, AuthorizeRequest request);

    /**
     * 获取令牌
     *
     * @param request 令牌请求
     * @return 令牌响应
     */
    TokenResponse getToken(TokenRequest request);

    /**
     * 刷新令牌
     *
     * @param request 令牌请求
     * @return 新令牌响应
     */
    TokenResponse refreshToken(TokenRequest request);

    /**
     * 撤销令牌
     *
     * @param accessToken 访问令牌
     */
    void revokeToken(String accessToken);

    /**
     * 验证令牌
     *
     * @param accessToken 访问令牌
     * @return 令牌信息
     */
    OAuthAccessToken validateToken(String accessToken);

    /**
     * 验证令牌和权限范围
     *
     * @param accessToken 访问令牌
     * @param requiredScope 需要的权限
     * @return 令牌信息
     */
    OAuthAccessToken validateTokenAndScope(String accessToken, String requiredScope);

    /**
     * 撤销用户对某应用的授权
     *
     * @param userId   用户 ID
     * @param clientId 客户端 ID
     */
    void revokeUserAuthorization(Long userId, String clientId);
}
