package com.im.core.config;

import io.minio.MinioClient;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * MinIO 配置
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "minio")
public class MinioConfig {

    /**
     * MinIO 服务地址（内部访问）
     */
    private String endpoint = "http://localhost:9000";

    /**
     * 公开访问地址（可选，用于生产环境通过 Nginx 代理访问）
     * 如果不设置，则使用 endpoint
     */
    private String publicUrl;

    /**
     * 访问密钥
     */
    private String accessKey = "minioadmin";

    /**
     * 密钥
     */
    private String secretKey = "minioadmin";

    /**
     * 默认桶名
     */
    private String bucket = "im-files";

    /**
     * 预签名URL过期时间（秒），用于上传URL
     */
    private Integer urlExpiry = 3600;

    /**
     * 获取公开访问的基础URL
     */
    public String getPublicBaseUrl() {
        String baseUrl = (publicUrl != null && !publicUrl.isEmpty()) ? publicUrl : endpoint;
        // 移除末尾的斜杠
        if (baseUrl.endsWith("/")) {
            baseUrl = baseUrl.substring(0, baseUrl.length() - 1);
        }
        return baseUrl;
    }

    @Bean
    public MinioClient minioClient() {
        return MinioClient.builder()
                .endpoint(endpoint)
                .credentials(accessKey, secretKey)
                .build();
    }
}
