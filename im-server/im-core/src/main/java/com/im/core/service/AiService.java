package com.im.core.service;

import com.im.core.dto.request.AiChatRequest;
import com.im.core.dto.response.AiChatResponse;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * AI 服务接口
 *
 * 该接口定义了 AI 助手的通用操作，可以对接多种 AI 服务提供商
 * 如 OpenAI、Claude、通义千问等
 */
public interface AiService {

    /**
     * 同步聊天
     *
     * @param userId  用户ID
     * @param request 聊天请求
     * @return 聊天响应
     */
    AiChatResponse chat(Long userId, AiChatRequest request);

    /**
     * 异步聊天
     *
     * @param userId  用户ID
     * @param request 聊天请求
     * @return 聊天响应（异步）
     */
    CompletableFuture<AiChatResponse> chatAsync(Long userId, AiChatRequest request);

    /**
     * 流式聊天
     *
     * @param userId  用户ID
     * @param request 聊天请求
     * @return 流式响应
     */
    Flux<String> chatStream(Long userId, AiChatRequest request);

    /**
     * 获取可用的 AI 模型列表
     *
     * @return 模型列表
     */
    List<String> getAvailableModels();

    /**
     * 检查服务是否可用
     *
     * @return 是否可用
     */
    boolean isAvailable();

    /**
     * 获取服务名称
     *
     * @return 服务名称
     */
    String getServiceName();
}
