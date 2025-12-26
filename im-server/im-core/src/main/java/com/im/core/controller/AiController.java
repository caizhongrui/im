package com.im.core.controller;

import com.im.common.result.Result;
import com.im.core.config.AiConfig;
import com.im.core.dto.request.AiChatRequest;
import com.im.core.dto.response.AiChatResponse;
import com.im.core.security.UserPrincipal;
import com.im.core.service.AiService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * AI 助手控制器
 */
@RestController
@RequestMapping("/ai")
@RequiredArgsConstructor
public class AiController {

    private final AiService aiService;
    private final AiConfig aiConfig;

    /**
     * 同步聊天
     */
    @PostMapping("/chat")
    public Result<AiChatResponse> chat(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody AiChatRequest request) {
        AiChatResponse response = aiService.chat(principal.getId(), request);
        return Result.success(response);
    }

    /**
     * 异步聊天
     */
    @PostMapping("/chat/async")
    public CompletableFuture<Result<AiChatResponse>> chatAsync(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody AiChatRequest request) {
        return aiService.chatAsync(principal.getId(), request)
                .thenApply(Result::success);
    }

    /**
     * 流式聊天
     */
    @PostMapping(value = "/chat/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> chatStream(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody AiChatRequest request) {
        return aiService.chatStream(principal.getId(), request);
    }

    /**
     * 获取可用模型列表
     */
    @GetMapping("/models")
    public Result<List<String>> getAvailableModels() {
        List<String> models = aiService.getAvailableModels();
        return Result.success(models);
    }

    /**
     * 检查 AI 服务状态
     */
    @GetMapping("/status")
    public Result<Map<String, Object>> getStatus() {
        Map<String, Object> status = new HashMap<>();
        status.put("available", aiService.isAvailable());
        status.put("serviceName", aiService.getServiceName());
        status.put("enabled", aiConfig.isEnabled());
        status.put("provider", aiConfig.getProvider());
        return Result.success(status);
    }
}
