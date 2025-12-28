package com.im.admin.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.im.admin.dto.request.WebhookQueryRequest;
import com.im.openapi.entity.WebhookConfig;

/**
 * 管理员 Webhook 服务
 */
public interface AdminWebhookService {

    /**
     * 分页查询 Webhook 配置
     */
    IPage<WebhookConfig> queryWebhooks(WebhookQueryRequest request);

    /**
     * 获取 Webhook 详情
     */
    WebhookConfig getById(Long id);

    /**
     * 启用 Webhook
     */
    void enable(Long id);

    /**
     * 禁用 Webhook
     */
    void disable(Long id);

    /**
     * 统计 Webhook 数量
     */
    long count();

    /**
     * 统计启用的 Webhook 数量
     */
    long countEnabled();
}
