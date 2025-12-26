package com.im.openapi.controller;

import com.im.common.result.Result;
import com.im.core.security.UserPrincipal;
import com.im.openapi.dto.request.AuthorizeRequest;
import com.im.openapi.dto.request.TokenRequest;
import com.im.openapi.dto.response.TokenResponse;
import com.im.openapi.service.OAuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

/**
 * OAuth 2.0 授权控制器
 */
@RestController
@RequestMapping("/oauth")
@RequiredArgsConstructor
public class OAuthController {

    private final OAuthService oAuthService;

    /**
     * 授权端点 - 用户授权后生成授权码
     * GET /oauth/authorize?response_type=code&client_id=xxx&redirect_uri=xxx&scope=xxx&state=xxx
     */
    @PostMapping("/authorize")
    public Result<String> authorize(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody AuthorizeRequest request) {
        String code = oAuthService.generateAuthorizationCode(principal.getId(), request);

        // 构建回调 URL
        String redirectUrl = UriComponentsBuilder.fromUriString(request.getRedirectUri())
                .queryParam("code", code)
                .queryParamIfPresent("state", java.util.Optional.ofNullable(request.getState()))
                .build()
                .toUriString();

        return Result.success(redirectUrl);
    }

    /**
     * 令牌端点 - 获取访问令牌
     * POST /oauth/token
     */
    @PostMapping("/token")
    public TokenResponse token(@Valid @RequestBody TokenRequest request) {
        return oAuthService.getToken(request);
    }

    /**
     * 撤销令牌
     * POST /oauth/revoke
     */
    @PostMapping("/revoke")
    public Result<Void> revoke(@RequestParam String token) {
        oAuthService.revokeToken(token);
        return Result.success();
    }

    /**
     * 撤销用户对某应用的授权
     */
    @PostMapping("/revoke/user")
    public Result<Void> revokeUserAuthorization(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam String clientId) {
        oAuthService.revokeUserAuthorization(principal.getId(), clientId);
        return Result.success();
    }
}
