package com.im.openapi.controller;

import com.im.common.result.Result;
import com.im.core.dto.response.MessageResponse;
import com.im.openapi.service.OpenMessageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 开放平台 - 消息管理 API
 *
 * 需要 OAuth 2.0 访问令牌认证
 * 路径前缀: /open/api/messages
 * 逻辑与管理后台 AdminMessageController 保持一致
 */
@Slf4j
@RestController
@RequestMapping("/open/api/messages")
@RequiredArgsConstructor
public class OpenMessageController {

    private final OpenMessageService openMessageService;

    /**
     * 分页查询消息
     *
     * 需要 scope: message:read
     */
    @GetMapping
    public Result<List<MessageResponse>> queryMessages(
            @RequestParam(required = false) Long conversationId,
            @RequestParam(required = false) Long senderId,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        List<MessageResponse> messages = openMessageService.queryMessages(
                conversationId, senderId, type, keyword, page, size);
        return Result.success(messages);
    }

    /**
     * 获取消息详情
     *
     * 需要 scope: message:read
     */
    @GetMapping("/{messageId}")
    public Result<MessageResponse> getMessageDetail(@PathVariable Long messageId) {
        MessageResponse message = openMessageService.getMessageById(messageId);
        return Result.success(message);
    }

    /**
     * 删除消息
     *
     * 需要 scope: message:write
     */
    @DeleteMapping("/{messageId}")
    public Result<Void> deleteMessage(
            @PathVariable Long messageId,
            @RequestParam(required = false, defaultValue = "") String reason) {
        openMessageService.deleteMessage(messageId, reason);
        return Result.success();
    }

    /**
     * 批量删除消息
     *
     * 需要 scope: message:write
     */
    @DeleteMapping("/batch")
    public Result<Void> batchDeleteMessages(@RequestBody Map<String, Object> body) {
        @SuppressWarnings("unchecked")
        List<?> rawIds = (List<?>) body.get("messageIds");
        // 兼容字符串和数字类型的消息ID（前端雪花ID可能是字符串）
        List<Long> messageIds = rawIds.stream()
                .map(id -> id instanceof String ? Long.parseLong((String) id) : ((Number) id).longValue())
                .collect(java.util.stream.Collectors.toList());
        String reason = (String) body.getOrDefault("reason", "");
        openMessageService.batchDeleteMessages(messageIds, reason);
        return Result.success();
    }
}
