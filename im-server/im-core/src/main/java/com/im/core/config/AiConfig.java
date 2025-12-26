package com.im.core.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * AI 服务配置
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "im.ai")
public class AiConfig {

    /**
     * 是否启用 AI 服务
     */
    private boolean enabled = false;

    /**
     * AI 服务提供商
     */
    private String provider = "openai";

    /**
     * API Key
     */
    private String apiKey;

    /**
     * API 基础 URL
     */
    private String baseUrl;

    /**
     * 默认模型
     */
    private String defaultModel = "gpt-3.5-turbo";

    /**
     * 请求超时时间（秒）
     */
    private int timeout = 60;

    /**
     * 最大 Token 数
     */
    private int maxTokens = 2000;

    /**
     * 温度参数
     */
    private double temperature = 0.7;

    /**
     * 默认系统提示词
     */
    private String defaultSystemPrompt = "你是一个友好的 AI 助手，可以帮助用户回答问题和解决问题。";

    /**
     * 每用户每日请求限制
     */
    private int dailyLimitPerUser = 100;

    /**
     * OpenAI 配置
     */
    private OpenAiConfig openai = new OpenAiConfig();

    /**
     * Claude 配置
     */
    private ClaudeConfig claude = new ClaudeConfig();

    @Data
    public static class OpenAiConfig {
        private String apiKey;
        private String baseUrl = "https://api.openai.com/v1";
        private String model = "gpt-3.5-turbo";
    }

    @Data
    public static class ClaudeConfig {
        private String apiKey;
        private String baseUrl = "https://api.anthropic.com";
        private String model = "claude-3-sonnet-20240229";
    }
}
