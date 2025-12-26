package com.im.core.service.impl;

import com.im.core.dto.request.AiChatRequest;
import com.im.core.dto.response.AiChatResponse;
import com.im.core.service.AiService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * 默认 AI 服务实现
 *
 * 这是一个占位实现，返回模拟响应
 * 实际使用时需要替换为具体的 AI 服务实现
 */
@Slf4j
@Service
@ConditionalOnProperty(name = "im.ai.provider", havingValue = "default", matchIfMissing = true)
public class DefaultAiServiceImpl implements AiService {

    @Override
    public AiChatResponse chat(Long userId, AiChatRequest request) {
        log.info("AI 聊天请求: userId={}, message={}", userId, request.getMessage());

        // 模拟响应
        String responseContent = generateMockResponse(request.getMessage());

        return AiChatResponse.builder()
                .responseId(UUID.randomUUID().toString())
                .content(responseContent)
                .model("mock-model")
                .tokenUsage(AiChatResponse.TokenUsage.builder()
                        .promptTokens(request.getMessage().length() / 4)
                        .completionTokens(responseContent.length() / 4)
                        .totalTokens((request.getMessage().length() + responseContent.length()) / 4)
                        .build())
                .finishReason("stop")
                .responseTime(LocalDateTime.now())
                .build();
    }

    @Override
    public CompletableFuture<AiChatResponse> chatAsync(Long userId, AiChatRequest request) {
        return CompletableFuture.supplyAsync(() -> chat(userId, request));
    }

    @Override
    public Flux<String> chatStream(Long userId, AiChatRequest request) {
        String response = generateMockResponse(request.getMessage());
        // 模拟流式响应，每个字符一个事件
        return Flux.fromArray(response.split(""))
                .delayElements(java.time.Duration.ofMillis(50));
    }

    @Override
    public List<String> getAvailableModels() {
        return Arrays.asList("mock-model", "mock-model-pro");
    }

    @Override
    public boolean isAvailable() {
        // 默认实现始终可用
        return true;
    }

    @Override
    public String getServiceName() {
        return "Default Mock AI Service";
    }

    /**
     * 生成模拟响应
     */
    private String generateMockResponse(String message) {
        return String.format(
                "这是来自 AI 助手的模拟回复。\n\n" +
                "您的问题是：%s\n\n" +
                "由于当前使用的是默认模拟实现，无法提供真实的 AI 响应。\n" +
                "请配置实际的 AI 服务（如 OpenAI、Claude 等）以获得真实的 AI 功能。",
                message
        );
    }
}
