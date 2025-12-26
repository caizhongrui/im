package com.im.core.controller;

import com.im.common.result.Result;
import com.im.core.dto.request.ForwardMessageRequest;
import com.im.core.dto.request.SendMessageRequest;
import com.im.core.dto.response.MessageReadResponse;
import com.im.core.dto.response.MessageResponse;
import com.im.core.security.UserPrincipal;
import com.im.core.service.MessageService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 消息控制器
 */
@RestController
@RequestMapping("/messages")
@RequiredArgsConstructor
public class MessageController {

    private final MessageService messageService;

    /**
     * 发送消息
     */
    @PostMapping
    public Result<MessageResponse> sendMessage(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody SendMessageRequest request) {
        MessageResponse response = messageService.sendMessage(principal.getId(), request);
        return Result.success(response);
    }

    /**
     * 获取会话消息列表
     */
    @GetMapping("/conversation/{conversationId}")
    public Result<List<MessageResponse>> getConversationMessages(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long conversationId,
            @RequestParam(required = false) Long beforeMessageId,
            @RequestParam(defaultValue = "50") int limit) {
        List<MessageResponse> messages = messageService.getConversationMessages(
                principal.getId(), conversationId, beforeMessageId, limit);
        return Result.success(messages);
    }

    /**
     * 获取消息详情
     */
    @GetMapping("/{messageId}")
    public Result<MessageResponse> getMessage(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long messageId) {
        MessageResponse response = messageService.getMessage(principal.getId(), messageId);
        return Result.success(response);
    }

    /**
     * 撤回消息
     */
    @PostMapping("/{messageId}/revoke")
    public Result<Void> revokeMessage(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long messageId) {
        messageService.revokeMessage(principal.getId(), messageId);
        return Result.success();
    }

    /**
     * 删除消息
     */
    @DeleteMapping("/{messageId}")
    public Result<Void> deleteMessage(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long messageId) {
        messageService.deleteMessage(principal.getId(), messageId);
        return Result.success();
    }

    /**
     * 获取未读消息
     */
    @GetMapping("/unread/{conversationId}")
    public Result<List<MessageResponse>> getUnreadMessages(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long conversationId) {
        List<MessageResponse> messages = messageService.getUnreadMessages(principal.getId(), conversationId);
        return Result.success(messages);
    }

    /**
     * 批量获取消息
     */
    @PostMapping("/batch")
    public Result<List<MessageResponse>> getMessagesByIds(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestBody List<Long> messageIds) {
        List<MessageResponse> messages = messageService.getMessagesByIds(principal.getId(), messageIds);
        return Result.success(messages);
    }

    /**
     * 标记消息已读
     */
    @PostMapping("/{messageId}/read")
    public Result<Void> markAsRead(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long messageId) {
        messageService.markAsRead(principal.getId(), messageId);
        return Result.success();
    }

    /**
     * 获取消息已读状态
     */
    @GetMapping("/{messageId}/read-status")
    public Result<MessageReadResponse> getReadStatus(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long messageId) {
        MessageReadResponse response = messageService.getReadStatus(principal.getId(), messageId);
        return Result.success(response);
    }

    /**
     * 转发消息
     */
    @PostMapping("/forward")
    public Result<List<MessageResponse>> forwardMessages(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody ForwardMessageRequest request) {
        List<MessageResponse> responses = messageService.forwardMessages(principal.getId(), request);
        return Result.success(responses);
    }
}
