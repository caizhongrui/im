package com.im.core.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.im.core.config.AiConfig;
import com.im.core.dto.request.AiChatRequest;
import com.im.core.dto.response.AiChatResponse;
import com.im.core.service.AiService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * OpenAI 服务实现
 *
 * 需要在配置文件中设置:
 * im.ai.enabled=true
 * im.ai.provider=openai
 * im.ai.openai.api-key=your-api-key
 */
@Slf4j
@Service
@RequiredArgsConstructor
@ConditionalOnProperty(name = "im.ai.provider", havingValue = "openai")
public class OpenAiServiceImpl implements AiService {

    private final AiConfig aiConfig;
    private final ObjectMapper objectMapper;

    private WebClient webClient;

    private WebClient getWebClient() {
        if (webClient == null) {
            webClient = WebClient.builder()
                    .baseUrl(aiConfig.getOpenai().getBaseUrl())
                    .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + aiConfig.getOpenai().getApiKey())
                    .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                    .build();
        }
        return webClient;
    }

    @Override
    public AiChatResponse chat(Long userId, AiChatRequest request) {
        log.info("OpenAI 聊天请求: userId={}", userId);

        try {
            // 构建请求体
            ObjectNode requestBody = buildRequestBody(request);

            // 发送请求
            String response = getWebClient()
                    .post()
                    .uri("/chat/completions")
                    .bodyValue(requestBody.toString())
                    .retrieve()
                    .bodyToMono(String.class)
                    .timeout(Duration.ofSeconds(aiConfig.getTimeout()))
                    .block();

            // 解析响应
            return parseResponse(response);

        } catch (Exception e) {
            log.error("OpenAI 请求失败: {}", e.getMessage(), e);
            throw new RuntimeException("AI 服务请求失败: " + e.getMessage());
        }
    }

    @Override
    public CompletableFuture<AiChatResponse> chatAsync(Long userId, AiChatRequest request) {
        log.info("OpenAI 异步聊天请求: userId={}", userId);

        ObjectNode requestBody = buildRequestBody(request);

        return getWebClient()
                .post()
                .uri("/chat/completions")
                .bodyValue(requestBody.toString())
                .retrieve()
                .bodyToMono(String.class)
                .timeout(Duration.ofSeconds(aiConfig.getTimeout()))
                .map(this::parseResponse)
                .toFuture();
    }

    @Override
    public Flux<String> chatStream(Long userId, AiChatRequest request) {
        log.info("OpenAI 流式聊天请求: userId={}", userId);

        ObjectNode requestBody = buildRequestBody(request);
        requestBody.put("stream", true);

        return getWebClient()
                .post()
                .uri("/chat/completions")
                .bodyValue(requestBody.toString())
                .retrieve()
                .bodyToFlux(String.class)
                .timeout(Duration.ofSeconds(aiConfig.getTimeout()))
                .filter(line -> !line.equals("[DONE]"))
                .map(this::parseStreamResponse)
                .filter(content -> content != null && !content.isEmpty());
    }

    @Override
    public List<String> getAvailableModels() {
        return Arrays.asList(
                "gpt-4o",
                "gpt-4o-mini",
                "gpt-4-turbo",
                "gpt-4",
                "gpt-3.5-turbo"
        );
    }

    @Override
    public boolean isAvailable() {
        return aiConfig.isEnabled() &&
                aiConfig.getOpenai().getApiKey() != null &&
                !aiConfig.getOpenai().getApiKey().isEmpty();
    }

    @Override
    public String getServiceName() {
        return "OpenAI";
    }

    /**
     * 构建请求体
     */
    private ObjectNode buildRequestBody(AiChatRequest request) {
        ObjectNode body = objectMapper.createObjectNode();

        // 模型
        String model = request.getModel();
        if (model == null || model.isEmpty()) {
            model = aiConfig.getOpenai().getModel();
        }
        body.put("model", model);

        // 消息列表
        ArrayNode messages = objectMapper.createArrayNode();

        // 系统提示词
        String systemPrompt = request.getSystemPrompt();
        if (systemPrompt == null || systemPrompt.isEmpty()) {
            systemPrompt = aiConfig.getDefaultSystemPrompt();
        }
        ObjectNode systemMessage = objectMapper.createObjectNode();
        systemMessage.put("role", "system");
        systemMessage.put("content", systemPrompt);
        messages.add(systemMessage);

        // 历史消息
        if (request.getHistory() != null) {
            for (AiChatRequest.ChatMessage historyMsg : request.getHistory()) {
                ObjectNode msg = objectMapper.createObjectNode();
                msg.put("role", historyMsg.getRole());
                msg.put("content", historyMsg.getContent());
                messages.add(msg);
            }
        }

        // 用户消息
        ObjectNode userMessage = objectMapper.createObjectNode();
        userMessage.put("role", "user");
        userMessage.put("content", request.getMessage());
        messages.add(userMessage);

        body.set("messages", messages);

        // 其他参数
        body.put("max_tokens", aiConfig.getMaxTokens());
        body.put("temperature", aiConfig.getTemperature());

        return body;
    }

    /**
     * 解析响应
     */
    private AiChatResponse parseResponse(String responseJson) {
        try {
            JsonNode root = objectMapper.readTree(responseJson);

            String content = root.path("choices").path(0).path("message").path("content").asText();
            String finishReason = root.path("choices").path(0).path("finish_reason").asText();
            String responseId = root.path("id").asText();
            String model = root.path("model").asText();

            JsonNode usage = root.path("usage");
            AiChatResponse.TokenUsage tokenUsage = AiChatResponse.TokenUsage.builder()
                    .promptTokens(usage.path("prompt_tokens").asInt())
                    .completionTokens(usage.path("completion_tokens").asInt())
                    .totalTokens(usage.path("total_tokens").asInt())
                    .build();

            return AiChatResponse.builder()
                    .responseId(responseId)
                    .content(content)
                    .model(model)
                    .tokenUsage(tokenUsage)
                    .finishReason(finishReason)
                    .responseTime(LocalDateTime.now())
                    .build();

        } catch (Exception e) {
            log.error("解析 OpenAI 响应失败: {}", e.getMessage(), e);
            throw new RuntimeException("解析 AI 响应失败");
        }
    }

    /**
     * 解析流式响应
     */
    private String parseStreamResponse(String line) {
        try {
            if (line.startsWith("data: ")) {
                line = line.substring(6);
            }
            if (line.equals("[DONE]") || line.isEmpty()) {
                return "";
            }

            JsonNode root = objectMapper.readTree(line);
            JsonNode delta = root.path("choices").path(0).path("delta");
            return delta.path("content").asText("");

        } catch (Exception e) {
            log.debug("解析流式响应失败: {}", e.getMessage());
            return "";
        }
    }
}
