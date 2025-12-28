package com.im.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.im.admin.dto.request.TokenQueryRequest;
import com.im.admin.dto.response.TokenResponse;
import com.im.admin.service.AdminTokenService;
import com.im.common.exception.BusinessException;
import com.im.common.result.ResultCode;
import com.im.domain.entity.User;
import com.im.domain.mapper.UserMapper;
import com.im.openapi.entity.OAuthAccessToken;
import com.im.openapi.entity.OAuthClient;
import com.im.openapi.mapper.OAuthAccessTokenMapper;
import com.im.openapi.mapper.OAuthClientMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 管理员 Token 服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AdminTokenServiceImpl implements AdminTokenService {

    private final OAuthAccessTokenMapper tokenMapper;
    private final OAuthClientMapper clientMapper;
    private final UserMapper userMapper;

    @Override
    public IPage<TokenResponse> queryTokens(TokenQueryRequest request) {
        Page<OAuthAccessToken> page = new Page<>(request.getPage(), request.getSize());

        LambdaQueryWrapper<OAuthAccessToken> wrapper = new LambdaQueryWrapper<>();

        if (StringUtils.hasText(request.getClientId())) {
            wrapper.eq(OAuthAccessToken::getClientId, request.getClientId());
        }
        if (request.getUserId() != null) {
            wrapper.eq(OAuthAccessToken::getUserId, request.getUserId());
        }
        if (Boolean.TRUE.equals(request.getValidOnly())) {
            wrapper.eq(OAuthAccessToken::getRevoked, false);
            wrapper.gt(OAuthAccessToken::getExpiresAt, LocalDateTime.now());
        }

        wrapper.orderByDesc(OAuthAccessToken::getCreatedAt);

        IPage<OAuthAccessToken> tokenPage = tokenMapper.selectPage(page, wrapper);

        // 获取客户端名称和用户名
        Set<String> clientIds = tokenPage.getRecords().stream()
                .map(OAuthAccessToken::getClientId)
                .collect(Collectors.toSet());
        Set<Long> userIds = tokenPage.getRecords().stream()
                .map(OAuthAccessToken::getUserId)
                .filter(id -> id != null)
                .collect(Collectors.toSet());

        Map<String, String> clientNames = new HashMap<>();
        if (!clientIds.isEmpty()) {
            LambdaQueryWrapper<OAuthClient> clientWrapper = new LambdaQueryWrapper<>();
            clientWrapper.in(OAuthClient::getClientId, clientIds);
            List<OAuthClient> clients = clientMapper.selectList(clientWrapper);
            clientNames = clients.stream()
                    .collect(Collectors.toMap(OAuthClient::getClientId, OAuthClient::getName));
        }

        Map<Long, String> usernames = new HashMap<>();
        if (!userIds.isEmpty()) {
            List<User> users = userMapper.selectBatchIds(userIds);
            usernames = users.stream()
                    .collect(Collectors.toMap(User::getId, User::getUsername));
        }

        final Map<String, String> finalClientNames = clientNames;
        final Map<Long, String> finalUsernames = usernames;

        // 转换为响应对象
        return tokenPage.convert(token -> TokenResponse.builder()
                .id(token.getId())
                .accessToken(maskToken(token.getAccessToken()))
                .clientId(token.getClientId())
                .clientName(finalClientNames.getOrDefault(token.getClientId(), token.getClientId()))
                .userId(token.getUserId())
                .username(token.getUserId() != null ? finalUsernames.get(token.getUserId()) : null)
                .scope(token.getScope())
                .expiresAt(token.getExpiresAt())
                .createdAt(token.getCreatedAt())
                .revoked(token.getRevoked())
                .expired(token.isExpired())
                .build());
    }

    @Override
    public void revokeToken(Long tokenId) {
        OAuthAccessToken token = tokenMapper.selectById(tokenId);
        if (token == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "Token 不存在");
        }
        token.setRevoked(true);
        tokenMapper.updateById(token);
        log.info("撤销 Token: id={}", tokenId);
    }

    @Override
    public void revokeByClient(String clientId) {
        int count = tokenMapper.revokeByClient(clientId);
        log.info("撤销客户端所有 Token: clientId={}, count={}", clientId, count);
    }

    @Override
    public long countValidTokens() {
        LambdaQueryWrapper<OAuthAccessToken> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OAuthAccessToken::getRevoked, false);
        wrapper.gt(OAuthAccessToken::getExpiresAt, LocalDateTime.now());
        return tokenMapper.selectCount(wrapper);
    }

    @Override
    public int cleanupExpiredTokens() {
        int count = tokenMapper.deleteExpiredAndRevoked();
        log.info("清理过期 Token: count={}", count);
        return count;
    }

    /**
     * 脱敏 Token
     */
    private String maskToken(String token) {
        if (token == null || token.length() < 20) {
            return "***";
        }
        return token.substring(0, 8) + "..." + token.substring(token.length() - 4);
    }
}
