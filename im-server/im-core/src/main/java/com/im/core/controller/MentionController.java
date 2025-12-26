package com.im.core.controller;

import com.im.common.result.Result;
import com.im.core.dto.response.MessageResponse;
import com.im.core.security.UserPrincipal;
import com.im.core.service.MentionService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @提醒控制器
 */
@RestController
@RequestMapping("/mentions")
@RequiredArgsConstructor
public class MentionController {

    private final MentionService mentionService;

    /**
     * 获取@我的消息列表
     */
    @GetMapping
    public Result<List<MessageResponse>> getMentionedMessages(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(required = false) Long beforeMessageId,
            @RequestParam(defaultValue = "20") int limit) {
        List<MessageResponse> messages = mentionService.getMentionedMessages(
                principal.getId(), beforeMessageId, limit);
        return Result.success(messages);
    }

    /**
     * 获取@我的未读消息数
     */
    @GetMapping("/unread/count")
    public Result<Map<String, Integer>> getUnreadMentionCount(
            @AuthenticationPrincipal UserPrincipal principal) {
        int count = mentionService.getUnreadMentionCount(principal.getId());
        Map<String, Integer> result = new HashMap<>();
        result.put("count", count);
        return Result.success(result);
    }

    /**
     * 标记@消息已读
     */
    @PostMapping("/{messageId}/read")
    public Result<Void> markMentionAsRead(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long messageId) {
        mentionService.markMentionAsRead(principal.getId(), messageId);
        return Result.success();
    }

    /**
     * 标记所有@消息已读
     */
    @PostMapping("/read-all")
    public Result<Void> markAllMentionsAsRead(
            @AuthenticationPrincipal UserPrincipal principal) {
        mentionService.markAllMentionsAsRead(principal.getId());
        return Result.success();
    }
}
