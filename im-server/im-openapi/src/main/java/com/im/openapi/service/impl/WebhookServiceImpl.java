package com.im.openapi.service.impl;

import cn.hutool.core.util.IdUtil;
import cn.hutool.crypto.SecureUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.im.common.exception.BusinessException;
import com.im.common.result.ResultCode;
import com.im.openapi.dto.request.WebhookConfigRequest;
import com.im.openapi.dto.response.WebhookConfigResponse;
import com.im.openapi.entity.WebhookConfig;
import com.im.openapi.mapper.WebhookConfigMapper;
import com.im.openapi.service.WebhookService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Webhook 服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WebhookServiceImpl implements WebhookService {

    private final WebhookConfigMapper webhookMapper;
    private final ObjectMapper objectMapper;
    private final RestTemplate restTemplate;

    @Override
    @Transactional
    public WebhookConfigResponse createWebhook(String clientId, WebhookConfigRequest request) {
        // 生成签名密钥
        String secret = IdUtil.fastSimpleUUID() + IdUtil.fastSimpleUUID();

        WebhookConfig config = new WebhookConfig();
        config.setClientId(clientId);
        config.setUrl(request.getUrl());
        config.setSecret(secret);
        config.setEvents(request.getEvents());
        config.setEnabled(request.getEnabled() != null ? request.getEnabled() : true);
        config.setRetryCount(request.getRetryCount() != null ? request.getRetryCount() : 3);
        config.setTimeout(request.getTimeout() != null ? request.getTimeout() : 10);
        config.setCreatedAt(LocalDateTime.now());
        config.setUpdatedAt(LocalDateTime.now());
        webhookMapper.insert(config);

        log.info("创建 Webhook: clientId={}, url={}", clientId, request.getUrl());
        return WebhookConfigResponse.fromEntityWithSecret(config);
    }

    @Override
    public List<WebhookConfigResponse> getClientWebhooks(String clientId) {
        List<WebhookConfig> configs = webhookMapper.findByClientId(clientId);
        return configs.stream()
                .map(WebhookConfigResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public WebhookConfigResponse updateWebhook(String clientId, Long webhookId, WebhookConfigRequest request) {
        WebhookConfig config = webhookMapper.selectById(webhookId);
        if (config == null || !config.getClientId().equals(clientId)) {
            throw new BusinessException(ResultCode.NOT_FOUND, "Webhook 配置不存在");
        }

        if (request.getUrl() != null) {
            config.setUrl(request.getUrl());
        }
        if (request.getEvents() != null) {
            config.setEvents(request.getEvents());
        }
        if (request.getEnabled() != null) {
            config.setEnabled(request.getEnabled());
        }
        if (request.getRetryCount() != null) {
            config.setRetryCount(request.getRetryCount());
        }
        if (request.getTimeout() != null) {
            config.setTimeout(request.getTimeout());
        }
        config.setUpdatedAt(LocalDateTime.now());
        webhookMapper.updateById(config);

        log.info("更新 Webhook: clientId={}, webhookId={}", clientId, webhookId);
        return WebhookConfigResponse.fromEntity(config);
    }

    @Override
    @Transactional
    public void deleteWebhook(String clientId, Long webhookId) {
        WebhookConfig config = webhookMapper.selectById(webhookId);
        if (config == null || !config.getClientId().equals(clientId)) {
            throw new BusinessException(ResultCode.NOT_FOUND, "Webhook 配置不存在");
        }

        webhookMapper.deleteById(webhookId);
        log.info("删除 Webhook: clientId={}, webhookId={}", clientId, webhookId);
    }

    @Override
    @Transactional
    public WebhookConfigResponse resetWebhookSecret(String clientId, Long webhookId) {
        WebhookConfig config = webhookMapper.selectById(webhookId);
        if (config == null || !config.getClientId().equals(clientId)) {
            throw new BusinessException(ResultCode.NOT_FOUND, "Webhook 配置不存在");
        }

        String newSecret = IdUtil.fastSimpleUUID() + IdUtil.fastSimpleUUID();
        config.setSecret(newSecret);
        config.setUpdatedAt(LocalDateTime.now());
        webhookMapper.updateById(config);

        log.info("重置 Webhook 密钥: clientId={}, webhookId={}", clientId, webhookId);
        return WebhookConfigResponse.fromEntityWithSecret(config);
    }

    @Override
    @Async
    public void sendEvent(String event, Map<String, Object> data) {
        List<WebhookConfig> configs = webhookMapper.findByEvent(event);
        for (WebhookConfig config : configs) {
            sendWebhookWithRetry(config, event, data);
        }
    }

    @Override
    @Async
    public void sendEventToClient(String clientId, String event, Map<String, Object> data) {
        List<WebhookConfig> configs = webhookMapper.findByClientId(clientId);
        for (WebhookConfig config : configs) {
            if (config.getEnabled() && config.getEvents().contains(event)) {
                sendWebhookWithRetry(config, event, data);
            }
        }
    }

    @Override
    public boolean testWebhook(String clientId, Long webhookId) {
        WebhookConfig config = webhookMapper.selectById(webhookId);
        if (config == null || !config.getClientId().equals(clientId)) {
            throw new BusinessException(ResultCode.NOT_FOUND, "Webhook 配置不存在");
        }

        Map<String, Object> testData = new HashMap<>();
        testData.put("type", "test");
        testData.put("message", "This is a test webhook event");
        testData.put("timestamp", System.currentTimeMillis());

        return sendWebhook(config, "test", testData);
    }

    @Override
    public List<String> getAvailableEvents() {
        return Arrays.asList(
                WebhookConfig.EVENT_MESSAGE_CREATED,
                WebhookConfig.EVENT_MESSAGE_UPDATED,
                WebhookConfig.EVENT_MESSAGE_DELETED,
                WebhookConfig.EVENT_GROUP_CREATED,
                WebhookConfig.EVENT_GROUP_UPDATED,
                WebhookConfig.EVENT_GROUP_MEMBER_ADDED,
                WebhookConfig.EVENT_GROUP_MEMBER_REMOVED,
                WebhookConfig.EVENT_USER_STATUS_CHANGED
        );
    }

    /**
     * 发送 Webhook（带重试）
     */
    private void sendWebhookWithRetry(WebhookConfig config, String event, Map<String, Object> data) {
        int maxRetries = config.getRetryCount();
        for (int i = 0; i <= maxRetries; i++) {
            if (sendWebhook(config, event, data)) {
                return;
            }
            if (i < maxRetries) {
                try {
                    // 指数退避
                    Thread.sleep((long) Math.pow(2, i) * 1000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }
        log.error("Webhook 发送失败，已达最大重试次数: clientId={}, url={}", config.getClientId(), config.getUrl());
    }

    /**
     * 发送 Webhook
     */
    private boolean sendWebhook(WebhookConfig config, String event, Map<String, Object> data) {
        try {
            // 构建请求体
            Map<String, Object> payload = new HashMap<>();
            payload.put("event", event);
            payload.put("timestamp", System.currentTimeMillis());
            payload.put("data", data);

            String payloadJson = objectMapper.writeValueAsString(payload);

            // 计算签名
            String signature = calculateSignature(payloadJson, config.getSecret());

            // 设置请求头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("X-Webhook-Signature", signature);
            headers.set("X-Webhook-Event", event);
            headers.set("X-Webhook-Timestamp", String.valueOf(System.currentTimeMillis()));

            HttpEntity<String> request = new HttpEntity<>(payloadJson, headers);

            // 发送请求
            restTemplate.postForEntity(config.getUrl(), request, String.class);

            log.debug("Webhook 发送成功: clientId={}, event={}, url={}",
                    config.getClientId(), event, config.getUrl());
            return true;

        } catch (Exception e) {
            log.warn("Webhook 发送失败: clientId={}, url={}, error={}",
                    config.getClientId(), config.getUrl(), e.getMessage());
            return false;
        }
    }

    /**
     * 计算签名
     */
    private String calculateSignature(String payload, String secret) {
        return "sha256=" + SecureUtil.hmacSha256(secret).digestHex(payload);
    }
}
