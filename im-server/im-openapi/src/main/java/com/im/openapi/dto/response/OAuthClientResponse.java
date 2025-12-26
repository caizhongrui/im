package com.im.openapi.dto.response;

import com.im.openapi.entity.OAuthClient;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * OAuth 客户端响应
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OAuthClientResponse {

    private Long id;
    private String clientId;
    private String name;
    private String description;
    private String logo;
    private String homepageUrl;
    private List<String> callbackUrls;
    private String status;
    private List<String> scopes;
    private LocalDateTime createdAt;

    /**
     * 客户端密钥（仅在创建时返回）
     */
    private String clientSecret;

    /**
     * 从实体转换（不包含 secret）
     */
    public static OAuthClientResponse fromEntity(OAuthClient client) {
        return OAuthClientResponse.builder()
                .id(client.getId())
                .clientId(client.getClientId())
                .name(client.getName())
                .description(client.getDescription())
                .logo(client.getLogo())
                .homepageUrl(client.getHomepageUrl())
                .callbackUrls(client.getCallbackUrls())
                .status(client.getStatus())
                .createdAt(client.getCreatedAt())
                .build();
    }

    /**
     * 从实体转换（包含 secret，仅在创建时使用）
     */
    public static OAuthClientResponse fromEntityWithSecret(OAuthClient client) {
        OAuthClientResponse response = fromEntity(client);
        response.setClientSecret(client.getClientSecret());
        return response;
    }
}
