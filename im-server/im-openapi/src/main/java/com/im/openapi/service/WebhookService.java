package com.im.openapi.service;

import com.im.openapi.dto.request.WebhookConfigRequest;
import com.im.openapi.dto.response.WebhookConfigResponse;

import java.util.List;
import java.util.Map;

/**
 * Webhook 服务接口
 */
public interface WebhookService {

    /**
     * 创建 Webhook 配置
     *
     * @param clientId 客户端 ID
     * @param request  配置请求
     * @return 配置信息（包含密钥）
     */
    WebhookConfigResponse createWebhook(String clientId, WebhookConfigRequest request);

    /**
     * 获取客户端的 Webhook 配置列表
     *
     * @param clientId 客户端 ID
     * @return 配置列表
     */
    List<WebhookConfigResponse> getClientWebhooks(String clientId);

    /**
     * 更新 Webhook 配置
     *
     * @param clientId  客户端 ID
     * @param webhookId Webhook ID
     * @param request   配置请求
     * @return 更新后的配置
     */
    WebhookConfigResponse updateWebhook(String clientId, Long webhookId, WebhookConfigRequest request);

    /**
     * 删除 Webhook 配置
     *
     * @param clientId  客户端 ID
     * @param webhookId Webhook ID
     */
    void deleteWebhook(String clientId, Long webhookId);

    /**
     * 重置 Webhook 密钥
     *
     * @param clientId  客户端 ID
     * @param webhookId Webhook ID
     * @return 新的配置信息（包含新密钥）
     */
    WebhookConfigResponse resetWebhookSecret(String clientId, Long webhookId);

    /**
     * 发送 Webhook 事件
     *
     * @param event 事件类型
     * @param data  事件数据
     */
    void sendEvent(String event, Map<String, Object> data);

    /**
     * 发送 Webhook 事件到指定客户端
     *
     * @param clientId 客户端 ID
     * @param event    事件类型
     * @param data     事件数据
     */
    void sendEventToClient(String clientId, String event, Map<String, Object> data);

    /**
     * 测试 Webhook
     *
     * @param clientId  客户端 ID
     * @param webhookId Webhook ID
     * @return 是否成功
     */
    boolean testWebhook(String clientId, Long webhookId);

    /**
     * 获取可订阅的事件类型列表
     *
     * @return 事件类型列表
     */
    List<String> getAvailableEvents();
}
