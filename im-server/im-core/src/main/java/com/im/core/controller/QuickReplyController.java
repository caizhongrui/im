package com.im.core.controller;

import com.im.common.result.Result;
import com.im.core.dto.request.CreateQuickReplyRequest;
import com.im.core.dto.response.QuickReplyResponse;
import com.im.core.security.UserPrincipal;
import com.im.core.service.QuickReplyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 快捷回复控制器
 */
@RestController
@RequestMapping("/quick-replies")
@RequiredArgsConstructor
public class QuickReplyController {

    private final QuickReplyService quickReplyService;

    /**
     * 获取我的快捷回复列表
     */
    @GetMapping
    public Result<List<QuickReplyResponse>> getMyQuickReplies(
            @AuthenticationPrincipal UserPrincipal principal) {
        List<QuickReplyResponse> quickReplies = quickReplyService.getUserQuickReplies(principal.getId());
        return Result.success(quickReplies);
    }

    /**
     * 添加快捷回复
     */
    @PostMapping
    public Result<QuickReplyResponse> addQuickReply(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody CreateQuickReplyRequest request) {
        QuickReplyResponse response = quickReplyService.addQuickReply(principal.getId(), request);
        return Result.success(response);
    }

    /**
     * 更新快捷回复
     */
    @PutMapping("/{quickReplyId}")
    public Result<QuickReplyResponse> updateQuickReply(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long quickReplyId,
            @RequestParam(required = false) String content,
            @RequestParam(required = false) Integer sortOrder) {
        QuickReplyResponse response = quickReplyService.updateQuickReply(
                principal.getId(), quickReplyId, content, sortOrder);
        return Result.success(response);
    }

    /**
     * 删除快捷回复
     */
    @DeleteMapping("/{quickReplyId}")
    public Result<Void> deleteQuickReply(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long quickReplyId) {
        quickReplyService.deleteQuickReply(principal.getId(), quickReplyId);
        return Result.success();
    }

    /**
     * 调整排序
     */
    @PutMapping("/{quickReplyId}/sort")
    public Result<Void> updateSortOrder(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long quickReplyId,
            @RequestParam Integer sortOrder) {
        quickReplyService.updateSortOrder(principal.getId(), quickReplyId, sortOrder);
        return Result.success();
    }
}
