package com.im.openapi.service.impl;

import cn.hutool.core.util.IdUtil;
import com.im.common.exception.BusinessException;
import com.im.common.result.ResultCode;
import com.im.openapi.dto.request.CreateClientRequest;
import com.im.openapi.dto.response.OAuthClientResponse;
import com.im.openapi.entity.OAuthClient;
import com.im.openapi.entity.OAuthClientScope;
import com.im.openapi.mapper.OAuthAccessTokenMapper;
import com.im.openapi.mapper.OAuthClientMapper;
import com.im.openapi.mapper.OAuthClientScopeMapper;
import com.im.openapi.service.ClientService;
import com.im.openapi.service.RateLimitService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * OAuth 客户端管理服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ClientServiceImpl implements ClientService {

    private final OAuthClientMapper clientMapper;
    private final OAuthClientScopeMapper scopeMapper;
    private final OAuthAccessTokenMapper tokenMapper;
    private final RateLimitService rateLimitService;

    @Override
    @Transactional
    public OAuthClientResponse createClient(Long userId, CreateClientRequest request) {
        // 生成客户端凭证
        String clientId = "im_" + IdUtil.fastSimpleUUID().substring(0, 16);
        String clientSecret = IdUtil.fastSimpleUUID() + IdUtil.fastSimpleUUID();

        // 创建客户端
        OAuthClient client = new OAuthClient();
        client.setClientId(clientId);
        client.setClientSecret(clientSecret);
        client.setName(request.getName());
        client.setDescription(request.getDescription());
        client.setLogo(request.getLogo());
        client.setHomepageUrl(request.getHomepageUrl());
        client.setCallbackUrls(request.getCallbackUrls());
        client.setOwnerId(userId);
        client.setStatus(OAuthClient.STATUS_PENDING);
        client.setCreatedAt(LocalDateTime.now());
        client.setUpdatedAt(LocalDateTime.now());
        clientMapper.insert(client);

        // 添加权限范围
        if (request.getScopes() != null && !request.getScopes().isEmpty()) {
            for (String scope : request.getScopes()) {
                addScope(clientId, scope);
            }
        }

        // 初始化配额
        rateLimitService.initClientQuotas(clientId);

        log.info("创建客户端应用: clientId={}, name={}, ownerId={}", clientId, request.getName(), userId);

        OAuthClientResponse response = OAuthClientResponse.fromEntityWithSecret(client);
        response.setScopes(request.getScopes());
        return response;
    }

    @Override
    public OAuthClientResponse getClient(String clientId) {
        OAuthClient client = clientMapper.findByClientId(clientId);
        if (client == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "客户端不存在");
        }

        OAuthClientResponse response = OAuthClientResponse.fromEntity(client);
        response.setScopes(scopeMapper.findScopesByClientId(clientId));
        return response;
    }

    @Override
    public OAuthClient getClientEntity(String clientId) {
        return clientMapper.findByClientId(clientId);
    }

    @Override
    public List<OAuthClientResponse> getUserClients(Long userId) {
        List<OAuthClient> clients = clientMapper.findByOwnerId(userId);
        return clients.stream()
                .map(client -> {
                    OAuthClientResponse response = OAuthClientResponse.fromEntity(client);
                    response.setScopes(scopeMapper.findScopesByClientId(client.getClientId()));
                    return response;
                })
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public OAuthClientResponse updateClient(Long userId, String clientId, CreateClientRequest request) {
        OAuthClient client = clientMapper.findByClientId(clientId);
        if (client == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "客户端不存在");
        }
        if (!client.getOwnerId().equals(userId)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "无权修改此客户端");
        }

        // 更新信息
        if (request.getName() != null) {
            client.setName(request.getName());
        }
        if (request.getDescription() != null) {
            client.setDescription(request.getDescription());
        }
        if (request.getLogo() != null) {
            client.setLogo(request.getLogo());
        }
        if (request.getHomepageUrl() != null) {
            client.setHomepageUrl(request.getHomepageUrl());
        }
        if (request.getCallbackUrls() != null) {
            client.setCallbackUrls(request.getCallbackUrls());
        }
        client.setUpdatedAt(LocalDateTime.now());
        clientMapper.updateById(client);

        // 更新权限范围（需要重新审核）
        if (request.getScopes() != null) {
            scopeMapper.deleteByClientId(clientId);
            for (String scope : request.getScopes()) {
                addScope(clientId, scope);
            }
            // 修改权限需要重新审核
            client.setStatus(OAuthClient.STATUS_PENDING);
            clientMapper.updateById(client);
        }

        log.info("更新客户端应用: clientId={}", clientId);

        OAuthClientResponse response = OAuthClientResponse.fromEntity(client);
        response.setScopes(scopeMapper.findScopesByClientId(clientId));
        return response;
    }

    @Override
    @Transactional
    public OAuthClientResponse resetClientSecret(Long userId, String clientId) {
        OAuthClient client = clientMapper.findByClientId(clientId);
        if (client == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "客户端不存在");
        }
        if (!client.getOwnerId().equals(userId)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "无权修改此客户端");
        }

        String newSecret = doResetClientSecret(client);

        OAuthClientResponse response = OAuthClientResponse.fromEntityWithSecret(client);
        response.setScopes(scopeMapper.findScopesByClientId(clientId));
        return response;
    }

    @Override
    @Transactional
    public String adminResetClientSecret(String clientId) {
        OAuthClient client = clientMapper.findByClientId(clientId);
        if (client == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "客户端不存在");
        }
        return doResetClientSecret(client);
    }

    /**
     * 重置密钥核心逻辑
     */
    private String doResetClientSecret(OAuthClient client) {
        String newSecret = IdUtil.fastSimpleUUID() + IdUtil.fastSimpleUUID();
        client.setClientSecret(newSecret);
        client.setUpdatedAt(LocalDateTime.now());
        clientMapper.updateById(client);

        // 撤销所有现有令牌
        tokenMapper.revokeByClient(client.getClientId());

        log.info("重置客户端密钥: clientId={}", client.getClientId());
        return newSecret;
    }

    @Override
    @Transactional
    public void deleteClient(Long userId, String clientId) {
        OAuthClient client = clientMapper.findByClientId(clientId);
        if (client == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "客户端不存在");
        }
        if (!client.getOwnerId().equals(userId)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "无权删除此客户端");
        }

        doDeleteClient(client);
    }

    @Override
    @Transactional
    public void adminDeleteClient(String clientId) {
        OAuthClient client = clientMapper.findByClientId(clientId);
        if (client == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "客户端不存在");
        }
        doDeleteClient(client);
    }

    /**
     * 删除客户端核心逻辑
     */
    private void doDeleteClient(OAuthClient client) {
        // 撤销所有令牌
        tokenMapper.revokeByClient(client.getClientId());

        // 删除权限范围
        scopeMapper.deleteByClientId(client.getClientId());

        // 删除客户端
        clientMapper.deleteById(client.getId());

        log.info("删除客户端应用: clientId={}", client.getClientId());
    }

    @Override
    @Transactional
    public void adminUpdateScopes(String clientId, List<String> scopes) {
        OAuthClient client = clientMapper.findByClientId(clientId);
        if (client == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "客户端不存在");
        }

        // 删除旧权限
        scopeMapper.deleteByClientId(clientId);

        // 添加新权限
        if (scopes != null) {
            for (String scope : scopes) {
                addScope(clientId, scope);
            }
        }

        log.info("更新客户端权限: clientId={}, scopes={}", clientId, scopes);
    }

    @Override
    @Transactional
    public void auditClient(String clientId, boolean approved, String reason) {
        OAuthClient client = clientMapper.findByClientId(clientId);
        if (client == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "客户端不存在");
        }

        client.setStatus(approved ? OAuthClient.STATUS_APPROVED : OAuthClient.STATUS_REJECTED);
        client.setUpdatedAt(LocalDateTime.now());
        clientMapper.updateById(client);

        log.info("审核客户端: clientId={}, approved={}, reason={}", clientId, approved, reason);
    }

    @Override
    @Transactional
    public void disableClient(String clientId) {
        OAuthClient client = clientMapper.findByClientId(clientId);
        if (client == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "客户端不存在");
        }

        client.setStatus(OAuthClient.STATUS_DISABLED);
        client.setUpdatedAt(LocalDateTime.now());
        clientMapper.updateById(client);

        // 撤销所有令牌
        tokenMapper.revokeByClient(clientId);

        log.info("禁用客户端: clientId={}", clientId);
    }

    @Override
    @Transactional
    public void enableClient(String clientId) {
        OAuthClient client = clientMapper.findByClientId(clientId);
        if (client == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "客户端不存在");
        }

        client.setStatus(OAuthClient.STATUS_APPROVED);
        client.setUpdatedAt(LocalDateTime.now());
        clientMapper.updateById(client);

        log.info("启用客户端: clientId={}", clientId);
    }

    @Override
    public List<OAuthClientResponse> getPendingClients() {
        List<OAuthClient> clients = clientMapper.findByStatus(OAuthClient.STATUS_PENDING);
        return clients.stream()
                .map(client -> {
                    OAuthClientResponse response = OAuthClientResponse.fromEntity(client);
                    response.setScopes(scopeMapper.findScopesByClientId(client.getClientId()));
                    return response;
                })
                .collect(Collectors.toList());
    }

    @Override
    public boolean validateRedirectUri(String clientId, String redirectUri) {
        OAuthClient client = clientMapper.findByClientId(clientId);
        if (client == null || client.getCallbackUrls() == null) {
            return false;
        }
        return client.getCallbackUrls().contains(redirectUri);
    }

    @Override
    public List<String> getClientScopes(String clientId) {
        return scopeMapper.findScopesByClientId(clientId);
    }

    /**
     * 添加权限范围
     */
    private void addScope(String clientId, String scope) {
        OAuthClientScope clientScope = new OAuthClientScope();
        clientScope.setClientId(clientId);
        clientScope.setScope(scope);
        clientScope.setCreatedAt(LocalDateTime.now());
        scopeMapper.insert(clientScope);
    }
}
