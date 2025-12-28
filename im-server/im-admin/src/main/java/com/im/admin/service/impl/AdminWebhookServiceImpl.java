package com.im.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.im.admin.dto.request.WebhookQueryRequest;
import com.im.admin.service.AdminWebhookService;
import com.im.common.exception.BusinessException;
import com.im.common.result.ResultCode;
import com.im.openapi.entity.WebhookConfig;
import com.im.openapi.mapper.WebhookConfigMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 管理员 Webhook 服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AdminWebhookServiceImpl implements AdminWebhookService {

    private final WebhookConfigMapper webhookConfigMapper;

    @Override
    public IPage<WebhookConfig> queryWebhooks(WebhookQueryRequest request) {
        Page<WebhookConfig> page = new Page<>(request.getPage(), request.getSize());

        LambdaQueryWrapper<WebhookConfig> wrapper = new LambdaQueryWrapper<>();

        if (StringUtils.hasText(request.getClientId())) {
            wrapper.eq(WebhookConfig::getClientId, request.getClientId());
        }
        if (StringUtils.hasText(request.getUrl())) {
            wrapper.like(WebhookConfig::getUrl, request.getUrl());
        }
        if (request.getEnabled() != null) {
            wrapper.eq(WebhookConfig::getEnabled, request.getEnabled());
        }

        wrapper.orderByDesc(WebhookConfig::getCreatedAt);

        return webhookConfigMapper.selectPage(page, wrapper);
    }

    @Override
    public WebhookConfig getById(Long id) {
        return webhookConfigMapper.selectById(id);
    }

    @Override
    public void enable(Long id) {
        WebhookConfig webhook = webhookConfigMapper.selectById(id);
        if (webhook == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "Webhook 不存在");
        }
        webhook.setEnabled(true);
        webhookConfigMapper.updateById(webhook);
        log.info("启用 Webhook: id={}", id);
    }

    @Override
    public void disable(Long id) {
        WebhookConfig webhook = webhookConfigMapper.selectById(id);
        if (webhook == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "Webhook 不存在");
        }
        webhook.setEnabled(false);
        webhookConfigMapper.updateById(webhook);
        log.info("禁用 Webhook: id={}", id);
    }

    @Override
    public long count() {
        return webhookConfigMapper.selectCount(null);
    }

    @Override
    public long countEnabled() {
        LambdaQueryWrapper<WebhookConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WebhookConfig::getEnabled, true);
        return webhookConfigMapper.selectCount(wrapper);
    }
}
