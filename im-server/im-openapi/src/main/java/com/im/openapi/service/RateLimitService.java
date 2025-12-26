package com.im.openapi.service;

import com.im.openapi.entity.ApiQuota;

import java.util.List;

/**
 * 限流服务接口
 */
public interface RateLimitService {

    /**
     * 检查是否允许请求
     *
     * @param clientId 客户端 ID
     * @return 是否允许
     */
    boolean isAllowed(String clientId);

    /**
     * 检查并消费配额
     *
     * @param clientId  客户端 ID
     * @param quotaType 配额类型
     * @return 是否成功
     */
    boolean tryAcquire(String clientId, String quotaType);

    /**
     * 获取剩余配额
     *
     * @param clientId  客户端 ID
     * @param quotaType 配额类型
     * @return 剩余配额
     */
    long getRemainingQuota(String clientId, String quotaType);

    /**
     * 获取客户端的所有配额信息
     *
     * @param clientId 客户端 ID
     * @return 配额列表
     */
    List<ApiQuota> getClientQuotas(String clientId);

    /**
     * 初始化客户端配额
     *
     * @param clientId 客户端 ID
     */
    void initClientQuotas(String clientId);

    /**
     * 更新配额限制
     *
     * @param clientId  客户端 ID
     * @param quotaType 配额类型
     * @param maxCalls  最大调用次数
     */
    void updateQuotaLimit(String clientId, String quotaType, long maxCalls);

    /**
     * 重置配额
     *
     * @param clientId  客户端 ID
     * @param quotaType 配额类型
     */
    void resetQuota(String clientId, String quotaType);

    /**
     * 重置所有过期的配额
     */
    void resetExpiredQuotas();
}
