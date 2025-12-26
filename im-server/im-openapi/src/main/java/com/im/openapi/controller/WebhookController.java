package com.im.openapi.controller;

import com.im.common.result.Result;
import com.im.openapi.dto.request.WebhookConfigRequest;
import com.im.openapi.dto.response.WebhookConfigResponse;
import com.im.openapi.service.WebhookService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Webhook 管理控制器
 */
@RestController
@RequestMapping("/api/oauth/clients/{clientId}/webhooks")
@RequiredArgsConstructor
public class WebhookController {

    private final WebhookService webhookService;

    /**
     * 创建 Webhook
     */
    @PostMapping
    public Result<WebhookConfigResponse> createWebhook(
            @PathVariable String clientId,
            @Valid @RequestBody WebhookConfigRequest request) {
        WebhookConfigResponse response = webhookService.createWebhook(clientId, request);
        return Result.success(response);
    }

    /**
     * 获取客户端的 Webhook 列表
     */
    @GetMapping
    public Result<List<WebhookConfigResponse>> getClientWebhooks(@PathVariable String clientId) {
        List<WebhookConfigResponse> webhooks = webhookService.getClientWebhooks(clientId);
        return Result.success(webhooks);
    }

    /**
     * 更新 Webhook
     */
    @PutMapping("/{webhookId}")
    public Result<WebhookConfigResponse> updateWebhook(
            @PathVariable String clientId,
            @PathVariable Long webhookId,
            @Valid @RequestBody WebhookConfigRequest request) {
        WebhookConfigResponse response = webhookService.updateWebhook(clientId, webhookId, request);
        return Result.success(response);
    }

    /**
     * 删除 Webhook
     */
    @DeleteMapping("/{webhookId}")
    public Result<Void> deleteWebhook(
            @PathVariable String clientId,
            @PathVariable Long webhookId) {
        webhookService.deleteWebhook(clientId, webhookId);
        return Result.success();
    }

    /**
     * 重置 Webhook 密钥
     */
    @PostMapping("/{webhookId}/reset-secret")
    public Result<WebhookConfigResponse> resetWebhookSecret(
            @PathVariable String clientId,
            @PathVariable Long webhookId) {
        WebhookConfigResponse response = webhookService.resetWebhookSecret(clientId, webhookId);
        return Result.success(response);
    }

    /**
     * 测试 Webhook
     */
    @PostMapping("/{webhookId}/test")
    public Result<Boolean> testWebhook(
            @PathVariable String clientId,
            @PathVariable Long webhookId) {
        boolean success = webhookService.testWebhook(clientId, webhookId);
        return Result.success(success);
    }

    /**
     * 获取可订阅的事件类型
     */
    @GetMapping("/events")
    public Result<List<String>> getAvailableEvents() {
        List<String> events = webhookService.getAvailableEvents();
        return Result.success(events);
    }
}
