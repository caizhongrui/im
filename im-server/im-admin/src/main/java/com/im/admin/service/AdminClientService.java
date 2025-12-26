package com.im.admin.service;

import com.im.admin.dto.request.ClientQueryRequest;
import com.im.admin.dto.response.AdminClientResponse;
import com.im.admin.dto.response.PageResponse;

import java.util.List;
import java.util.Map;

/**
 * 管理后台接入方服务接口
 */
public interface AdminClientService {

    /**
     * 分页查询接入方
     */
    PageResponse<AdminClientResponse> queryClients(ClientQueryRequest request);

    /**
     * 获取接入方详情
     */
    AdminClientResponse getClientDetail(Long id);

    /**
     * 审核通过接入方
     */
    void approveClient(Long id);

    /**
     * 拒绝接入方申请
     */
    void rejectClient(Long id, String reason);

    /**
     * 禁用接入方
     */
    void disableClient(Long id, String reason);

    /**
     * 启用接入方
     */
    void enableClient(Long id);

    /**
     * 重置接入方密钥
     */
    String resetClientSecret(Long id);

    /**
     * 删除接入方
     */
    void deleteClient(Long id);

    /**
     * 更新接入方权限范围
     */
    void updateScopes(Long id, List<String> scopes);

    /**
     * 获取接入方统计
     */
    Map<String, Long> getClientStats();
}
