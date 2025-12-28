package com.im.admin.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.im.admin.annotation.AuditAction;
import com.im.admin.dto.request.WebhookQueryRequest;
import com.im.admin.dto.response.PageResponse;
import com.im.admin.entity.AuditLog;
import com.im.admin.service.AdminWebhookService;
import com.im.common.result.Result;
import com.im.openapi.entity.WebhookConfig;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * Webhook 管理控制器
 */
@RestController
@RequestMapping("/admin/webhooks")
@RequiredArgsConstructor
public class AdminWebhookController {

    private final AdminWebhookService adminWebhookService;

    /**
     * 分页查询 Webhook
     */
    @GetMapping
    public Result<PageResponse<WebhookConfig>> queryWebhooks(WebhookQueryRequest request) {
        IPage<WebhookConfig> page = adminWebhookService.queryWebhooks(request);
        return Result.success(PageResponse.of(page));
    }

    /**
     * 获取 Webhook 详情
     */
    @GetMapping("/{id}")
    public Result<WebhookConfig> getDetail(@PathVariable Long id) {
        WebhookConfig webhook = adminWebhookService.getById(id);
        return Result.success(webhook);
    }

    /**
     * 启用 Webhook
     */
    @PostMapping("/{id}/enable")
    @AuditAction(action = AuditLog.ACTION_ENABLE, module = AuditLog.MODULE_WEBHOOK,
            targetType = "webhook", description = "启用 Webhook")
    public Result<Void> enable(@PathVariable Long id) {
        adminWebhookService.enable(id);
        return Result.success();
    }

    /**
     * 禁用 Webhook
     */
    @PostMapping("/{id}/disable")
    @AuditAction(action = AuditLog.ACTION_DISABLE, module = AuditLog.MODULE_WEBHOOK,
            targetType = "webhook", description = "禁用 Webhook")
    public Result<Void> disable(@PathVariable Long id) {
        adminWebhookService.disable(id);
        return Result.success();
    }
}
