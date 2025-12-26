package com.im.openapi.dto.response;

import com.im.openapi.entity.WebhookConfig;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Webhook 配置响应
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WebhookConfigResponse {

    private Long id;
    private String clientId;
    private String url;
    private List<String> events;
    private Boolean enabled;
    private Integer retryCount;
    private Integer timeout;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    /**
     * 签名密钥（仅在创建时返回）
     */
    private String secret;

    /**
     * 从实体转换
     */
    public static WebhookConfigResponse fromEntity(WebhookConfig config) {
        return WebhookConfigResponse.builder()
                .id(config.getId())
                .clientId(config.getClientId())
                .url(config.getUrl())
                .events(config.getEvents())
                .enabled(config.getEnabled())
                .retryCount(config.getRetryCount())
                .timeout(config.getTimeout())
                .createdAt(config.getCreatedAt())
                .updatedAt(config.getUpdatedAt())
                .build();
    }

    /**
     * 从实体转换（包含密钥）
     */
    public static WebhookConfigResponse fromEntityWithSecret(WebhookConfig config) {
        WebhookConfigResponse response = fromEntity(config);
        response.setSecret(config.getSecret());
        return response;
    }
}
