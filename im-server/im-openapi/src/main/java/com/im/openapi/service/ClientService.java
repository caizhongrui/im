package com.im.openapi.service;

import com.im.openapi.dto.request.CreateClientRequest;
import com.im.openapi.dto.response.OAuthClientResponse;
import com.im.openapi.entity.OAuthClient;

import java.util.List;

/**
 * OAuth 客户端管理服务接口
 */
public interface ClientService {

    /**
     * 创建客户端应用
     *
     * @param userId  所有者 ID
     * @param request 创建请求
     * @return 客户端信息（包含密钥）
     */
    OAuthClientResponse createClient(Long userId, CreateClientRequest request);

    /**
     * 获取客户端信息
     *
     * @param clientId 客户端 ID
     * @return 客户端信息
     */
    OAuthClientResponse getClient(String clientId);

    /**
     * 获取客户端实体
     *
     * @param clientId 客户端 ID
     * @return 客户端实体
     */
    OAuthClient getClientEntity(String clientId);

    /**
     * 获取用户创建的客户端列表
     *
     * @param userId 用户 ID
     * @return 客户端列表
     */
    List<OAuthClientResponse> getUserClients(Long userId);

    /**
     * 更新客户端信息
     *
     * @param userId   所有者 ID
     * @param clientId 客户端 ID
     * @param request  更新请求
     * @return 更新后的客户端信息
     */
    OAuthClientResponse updateClient(Long userId, String clientId, CreateClientRequest request);

    /**
     * 重置客户端密钥
     *
     * @param userId   所有者 ID
     * @param clientId 客户端 ID
     * @return 新的客户端信息（包含新密钥）
     */
    OAuthClientResponse resetClientSecret(Long userId, String clientId);

    /**
     * 删除客户端
     *
     * @param userId   所有者 ID
     * @param clientId 客户端 ID
     */
    void deleteClient(Long userId, String clientId);

    /**
     * 审核客户端（管理员）
     *
     * @param clientId 客户端 ID
     * @param approved 是否通过
     * @param reason   拒绝原因（如果拒绝）
     */
    void auditClient(String clientId, boolean approved, String reason);

    /**
     * 禁用客户端（管理员）
     *
     * @param clientId 客户端 ID
     */
    void disableClient(String clientId);

    /**
     * 启用客户端（管理员）
     *
     * @param clientId 客户端 ID
     */
    void enableClient(String clientId);

    /**
     * 获取待审核的客户端列表（管理员）
     *
     * @return 客户端列表
     */
    List<OAuthClientResponse> getPendingClients();

    /**
     * 验证回调地址
     *
     * @param clientId    客户端 ID
     * @param redirectUri 回调地址
     * @return 是否有效
     */
    boolean validateRedirectUri(String clientId, String redirectUri);

    /**
     * 获取客户端权限范围
     *
     * @param clientId 客户端 ID
     * @return 权限范围列表
     */
    List<String> getClientScopes(String clientId);

    // ============= 管理员专用方法 =============

    /**
     * 管理员重置客户端密钥（无权限检查）
     *
     * @param clientId 客户端 ID
     * @return 新密钥
     */
    String adminResetClientSecret(String clientId);

    /**
     * 管理员删除客户端（无权限检查）
     *
     * @param clientId 客户端 ID
     */
    void adminDeleteClient(String clientId);

    /**
     * 管理员更新客户端权限范围
     *
     * @param clientId 客户端 ID
     * @param scopes   权限范围列表
     */
    void adminUpdateScopes(String clientId, List<String> scopes);
}
