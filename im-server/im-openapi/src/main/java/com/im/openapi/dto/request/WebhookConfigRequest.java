package com.im.openapi.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;

/**
 * Webhook 配置请求
 */
@Data
public class WebhookConfigRequest {

    /**
     * Webhook URL
     */
    @NotBlank(message = "URL 不能为空")
    private String url;

    /**
     * 订阅的事件类型
     */
    private List<String> events;

    /**
     * 是否启用
     */
    private Boolean enabled = true;

    /**
     * 重试次数
     */
    private Integer retryCount = 3;

    /**
     * 超时时间（秒）
     */
    private Integer timeout = 10;
}
