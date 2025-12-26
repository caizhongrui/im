package com.im.openapi.service.impl;

import cn.hutool.core.util.IdUtil;
import com.im.common.exception.BusinessException;
import com.im.common.result.ResultCode;
import com.im.openapi.dto.request.AuthorizeRequest;
import com.im.openapi.dto.request.TokenRequest;
import com.im.openapi.dto.response.TokenResponse;
import com.im.openapi.entity.OAuthAccessToken;
import com.im.openapi.entity.OAuthAuthorizationCode;
import com.im.openapi.entity.OAuthClient;
import com.im.openapi.mapper.OAuthAccessTokenMapper;
import com.im.openapi.mapper.OAuthAuthorizationCodeMapper;
import com.im.openapi.mapper.OAuthClientScopeMapper;
import com.im.openapi.service.ClientService;
import com.im.openapi.service.OAuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

/**
 * OAuth 服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OAuthServiceImpl implements OAuthService {

    private final OAuthAuthorizationCodeMapper authCodeMapper;
    private final OAuthAccessTokenMapper tokenMapper;
    private final OAuthClientScopeMapper scopeMapper;
    private final ClientService clientService;

    // 授权码有效期（分钟）
    private static final int AUTH_CODE_EXPIRES_MINUTES = 10;

    // 访问令牌有效期（小时）
    private static final int ACCESS_TOKEN_EXPIRES_HOURS = 2;

    // 刷新令牌有效期（天）
    private static final int REFRESH_TOKEN_EXPIRES_DAYS = 30;

    @Override
    @Transactional
    public String generateAuthorizationCode(Long userId, AuthorizeRequest request) {
        // 验证 response_type
        if (!"code".equals(request.getResponseType())) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "不支持的 response_type");
        }

        // 验证客户端
        OAuthClient client = clientService.getClientEntity(request.getClientId());
        if (client == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "客户端不存在");
        }
        if (!OAuthClient.STATUS_APPROVED.equals(client.getStatus())) {
            throw new BusinessException(ResultCode.FORBIDDEN, "客户端未通过审核或已被禁用");
        }

        // 验证回调地址
        if (!clientService.validateRedirectUri(request.getClientId(), request.getRedirectUri())) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "无效的回调地址");
        }

        // 验证权限范围
        String validScope = validateAndFilterScope(request.getClientId(), request.getScope());

        // 删除之前的授权码
        authCodeMapper.deleteByClientAndUser(request.getClientId(), userId);

        // 生成授权码
        String code = IdUtil.fastSimpleUUID();

        OAuthAuthorizationCode authCode = new OAuthAuthorizationCode();
        authCode.setCode(code);
        authCode.setClientId(request.getClientId());
        authCode.setUserId(userId);
        authCode.setScope(validScope);
        authCode.setRedirectUri(request.getRedirectUri());
        authCode.setExpiresAt(LocalDateTime.now().plusMinutes(AUTH_CODE_EXPIRES_MINUTES));
        authCode.setCreatedAt(LocalDateTime.now());
        authCode.setUsed(false);
        authCodeMapper.insert(authCode);

        log.info("生成授权码: clientId={}, userId={}", request.getClientId(), userId);
        return code;
    }

    @Override
    @Transactional
    public TokenResponse getToken(TokenRequest request) {
        String grantType = request.getGrantType();

        switch (grantType) {
            case TokenRequest.GRANT_AUTHORIZATION_CODE:
                return exchangeCodeForToken(request);
            case TokenRequest.GRANT_REFRESH_TOKEN:
                return refreshToken(request);
            case TokenRequest.GRANT_CLIENT_CREDENTIALS:
                return clientCredentialsToken(request);
            default:
                throw new BusinessException(ResultCode.PARAM_ERROR, "不支持的 grant_type");
        }
    }

    @Override
    @Transactional
    public TokenResponse refreshToken(TokenRequest request) {
        // 验证客户端
        OAuthClient client = clientService.getClientEntity(request.getClientId());
        if (client == null || !client.getClientSecret().equals(request.getClientSecret())) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "客户端验证失败");
        }

        // 查找刷新令牌
        OAuthAccessToken oldToken = tokenMapper.findByRefreshToken(request.getRefreshToken());
        if (oldToken == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "无效的刷新令牌");
        }
        if (oldToken.isRefreshExpired()) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "刷新令牌已过期");
        }

        // 撤销旧令牌
        tokenMapper.revokeByAccessToken(oldToken.getAccessToken());

        // 生成新令牌
        return createTokenResponse(oldToken.getClientId(), oldToken.getUserId(), oldToken.getScope());
    }

    @Override
    @Transactional
    public void revokeToken(String accessToken) {
        tokenMapper.revokeByAccessToken(accessToken);
        log.info("撤销令牌: accessToken={}...", accessToken.substring(0, 10));
    }

    @Override
    public OAuthAccessToken validateToken(String accessToken) {
        OAuthAccessToken token = tokenMapper.findByAccessToken(accessToken);
        if (token == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "无效的访问令牌");
        }
        if (token.isExpired()) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "访问令牌已过期");
        }
        if (Boolean.TRUE.equals(token.getRevoked())) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "访问令牌已被撤销");
        }
        return token;
    }

    @Override
    public OAuthAccessToken validateTokenAndScope(String accessToken, String requiredScope) {
        OAuthAccessToken token = validateToken(accessToken);

        // 检查权限范围
        if (requiredScope != null && !requiredScope.isEmpty()) {
            List<String> grantedScopes = Arrays.asList(token.getScope().split(" "));
            if (!grantedScopes.contains(requiredScope)) {
                throw new BusinessException(ResultCode.FORBIDDEN, "权限不足，需要 " + requiredScope + " 权限");
            }
        }

        return token;
    }

    @Override
    @Transactional
    public void revokeUserAuthorization(Long userId, String clientId) {
        tokenMapper.revokeByClientAndUser(clientId, userId);
        authCodeMapper.deleteByClientAndUser(clientId, userId);
        log.info("撤销用户授权: userId={}, clientId={}", userId, clientId);
    }

    /**
     * 授权码换取令牌
     */
    private TokenResponse exchangeCodeForToken(TokenRequest request) {
        // 验证客户端
        OAuthClient client = clientService.getClientEntity(request.getClientId());
        if (client == null || !client.getClientSecret().equals(request.getClientSecret())) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "客户端验证失败");
        }

        // 查找授权码
        OAuthAuthorizationCode authCode = authCodeMapper.findByCode(request.getCode());
        if (authCode == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "无效的授权码");
        }
        if (!authCode.getClientId().equals(request.getClientId())) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "授权码与客户端不匹配");
        }
        if (authCode.isExpired()) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "授权码已过期");
        }
        if (Boolean.TRUE.equals(authCode.getUsed())) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "授权码已被使用");
        }
        if (!authCode.getRedirectUri().equals(request.getRedirectUri())) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "回调地址不匹配");
        }

        // 标记授权码已使用
        authCodeMapper.markAsUsed(request.getCode());

        // 生成令牌
        return createTokenResponse(authCode.getClientId(), authCode.getUserId(), authCode.getScope());
    }

    /**
     * 客户端凭证模式获取令牌
     */
    private TokenResponse clientCredentialsToken(TokenRequest request) {
        // 验证客户端
        OAuthClient client = clientService.getClientEntity(request.getClientId());
        if (client == null || !client.getClientSecret().equals(request.getClientSecret())) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "客户端验证失败");
        }
        if (!OAuthClient.STATUS_APPROVED.equals(client.getStatus())) {
            throw new BusinessException(ResultCode.FORBIDDEN, "客户端未通过审核或已被禁用");
        }

        // 验证权限范围
        String validScope = validateAndFilterScope(request.getClientId(), request.getScope());

        // 生成令牌（无用户关联）
        return createTokenResponse(request.getClientId(), null, validScope);
    }

    /**
     * 创建令牌响应
     */
    private TokenResponse createTokenResponse(String clientId, Long userId, String scope) {
        String accessToken = IdUtil.fastSimpleUUID() + IdUtil.fastSimpleUUID();
        String refreshToken = IdUtil.fastSimpleUUID() + IdUtil.fastSimpleUUID();

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime expiresAt = now.plusHours(ACCESS_TOKEN_EXPIRES_HOURS);
        LocalDateTime refreshExpiresAt = now.plusDays(REFRESH_TOKEN_EXPIRES_DAYS);

        OAuthAccessToken token = new OAuthAccessToken();
        token.setAccessToken(accessToken);
        token.setRefreshToken(refreshToken);
        token.setClientId(clientId);
        token.setUserId(userId);
        token.setScope(scope);
        token.setExpiresAt(expiresAt);
        token.setRefreshExpiresAt(refreshExpiresAt);
        token.setCreatedAt(now);
        token.setRevoked(false);
        tokenMapper.insert(token);

        log.info("生成访问令牌: clientId={}, userId={}", clientId, userId);

        return TokenResponse.builder()
                .accessToken(accessToken)
                .tokenType("Bearer")
                .expiresIn((long) ACCESS_TOKEN_EXPIRES_HOURS * 3600)
                .refreshToken(refreshToken)
                .scope(scope)
                .build();
    }

    /**
     * 验证并过滤权限范围
     */
    private String validateAndFilterScope(String clientId, String requestedScope) {
        List<String> allowedScopes = scopeMapper.findScopesByClientId(clientId);

        if (requestedScope == null || requestedScope.isEmpty()) {
            // 返回客户端所有允许的权限
            return String.join(" ", allowedScopes);
        }

        // 过滤请求的权限，只保留允许的
        List<String> requestedScopes = Arrays.asList(requestedScope.split(" "));
        List<String> validScopes = requestedScopes.stream()
                .filter(allowedScopes::contains)
                .toList();

        if (validScopes.isEmpty()) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "无效的权限范围");
        }

        return String.join(" ", validScopes);
    }
}
