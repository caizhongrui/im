package com.im.openapi.controller;

import com.im.common.result.Result;
import com.im.core.security.UserPrincipal;
import com.im.openapi.dto.request.CreateClientRequest;
import com.im.openapi.dto.response.OAuthClientResponse;
import com.im.openapi.entity.ApiQuota;
import com.im.openapi.service.ClientService;
import com.im.openapi.service.RateLimitService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * OAuth 客户端管理控制器
 */
@RestController
@RequestMapping("/api/oauth/clients")
@RequiredArgsConstructor
public class ClientController {

    private final ClientService clientService;
    private final RateLimitService rateLimitService;

    /**
     * 创建客户端应用
     */
    @PostMapping
    public Result<OAuthClientResponse> createClient(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody CreateClientRequest request) {
        OAuthClientResponse response = clientService.createClient(principal.getId(), request);
        return Result.success(response);
    }

    /**
     * 获取我的客户端列表
     */
    @GetMapping
    public Result<List<OAuthClientResponse>> getMyClients(
            @AuthenticationPrincipal UserPrincipal principal) {
        List<OAuthClientResponse> clients = clientService.getUserClients(principal.getId());
        return Result.success(clients);
    }

    /**
     * 获取客户端详情
     */
    @GetMapping("/{clientId}")
    public Result<OAuthClientResponse> getClient(@PathVariable String clientId) {
        OAuthClientResponse response = clientService.getClient(clientId);
        return Result.success(response);
    }

    /**
     * 更新客户端信息
     */
    @PutMapping("/{clientId}")
    public Result<OAuthClientResponse> updateClient(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable String clientId,
            @Valid @RequestBody CreateClientRequest request) {
        OAuthClientResponse response = clientService.updateClient(principal.getId(), clientId, request);
        return Result.success(response);
    }

    /**
     * 重置客户端密钥
     */
    @PostMapping("/{clientId}/reset-secret")
    public Result<OAuthClientResponse> resetClientSecret(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable String clientId) {
        OAuthClientResponse response = clientService.resetClientSecret(principal.getId(), clientId);
        return Result.success(response);
    }

    /**
     * 删除客户端
     */
    @DeleteMapping("/{clientId}")
    public Result<Void> deleteClient(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable String clientId) {
        clientService.deleteClient(principal.getId(), clientId);
        return Result.success();
    }

    /**
     * 获取客户端配额
     */
    @GetMapping("/{clientId}/quotas")
    public Result<List<ApiQuota>> getClientQuotas(@PathVariable String clientId) {
        List<ApiQuota> quotas = rateLimitService.getClientQuotas(clientId);
        return Result.success(quotas);
    }

    /**
     * 获取客户端权限范围
     */
    @GetMapping("/{clientId}/scopes")
    public Result<List<String>> getClientScopes(@PathVariable String clientId) {
        List<String> scopes = clientService.getClientScopes(clientId);
        return Result.success(scopes);
    }
}
