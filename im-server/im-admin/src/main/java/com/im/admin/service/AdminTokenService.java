package com.im.admin.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.im.admin.dto.request.TokenQueryRequest;
import com.im.admin.dto.response.TokenResponse;

/**
 * 管理员 Token 服务
 */
public interface AdminTokenService {

    /**
     * 分页查询 Token
     */
    IPage<TokenResponse> queryTokens(TokenQueryRequest request);

    /**
     * 撤销 Token
     */
    void revokeToken(Long tokenId);

    /**
     * 撤销客户端的所有 Token
     */
    void revokeByClient(String clientId);

    /**
     * 统计有效 Token 数量
     */
    long countValidTokens();

    /**
     * 清理过期的 Token
     */
    int cleanupExpiredTokens();
}
