package com.im.core.controller;

import com.im.common.result.Result;
import com.im.core.dto.request.MarkReadRequest;
import com.im.core.dto.response.MessageReadStatusResponse;
import com.im.core.security.UserPrincipal;
import com.im.core.service.MessageReadService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 消息已读状态控制器
 */
@RestController
@RequestMapping("/messages/read")
@RequiredArgsConstructor
public class MessageReadController {

    private final MessageReadService messageReadService;

    /**
     * 标记消息已读
     */
    @PostMapping
    public Result<Void> markAsRead(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody MarkReadRequest request) {
        messageReadService.markAsRead(principal.getId(), request);
        return Result.success();
    }

    /**
     * 标记会话所有消息已读
     */
    @PostMapping("/all/{conversationId}")
    public Result<Void> markAllAsRead(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long conversationId) {
        messageReadService.markAllAsRead(principal.getId(), conversationId);
        return Result.success();
    }

    /**
     * 获取消息已读状态
     */
    @GetMapping("/{messageId}")
    public Result<MessageReadStatusResponse> getReadStatus(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long messageId) {
        MessageReadStatusResponse response = messageReadService.getReadStatus(principal.getId(), messageId);
        return Result.success(response);
    }

    /**
     * 批量获取消息已读状态
     */
    @PostMapping("/batch")
    public Result<Map<Long, MessageReadStatusResponse>> batchGetReadStatus(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestBody List<Long> messageIds) {
        Map<Long, MessageReadStatusResponse> result = messageReadService.batchGetReadStatus(principal.getId(), messageIds);
        return Result.success(result);
    }
}
