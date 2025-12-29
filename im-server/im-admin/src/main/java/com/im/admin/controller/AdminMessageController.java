package com.im.admin.controller;

import com.im.admin.dto.request.MessageQueryRequest;
import com.im.admin.dto.response.PageResponse;
import com.im.admin.service.AdminMessageService;
import com.im.common.result.Result;
import com.im.core.dto.response.MessageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 管理后台 - 消息审计控制器
 */
@Tag(name = "管理后台 - 消息审计")
@RestController
@RequestMapping("/admin/messages")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminMessageController {

    private final AdminMessageService adminMessageService;

    @Operation(summary = "分页查询消息")
    @GetMapping
    public Result<PageResponse<MessageResponse>> queryMessages(MessageQueryRequest request) {
        return Result.success(adminMessageService.queryMessages(request));
    }

    @Operation(summary = "获取消息详情")
    @GetMapping("/{messageId}")
    public Result<MessageResponse> getMessageDetail(
            @Parameter(description = "消息ID") @PathVariable Long messageId) {
        return Result.success(adminMessageService.getMessageDetail(messageId));
    }

    @Operation(summary = "删除消息")
    @DeleteMapping("/{messageId}")
    public Result<Void> deleteMessage(
            @Parameter(description = "消息ID") @PathVariable Long messageId,
            @RequestParam(required = false, defaultValue = "") String reason) {
        adminMessageService.deleteMessage(messageId, reason);
        return Result.success();
    }

    @Operation(summary = "批量删除消息")
    @DeleteMapping("/batch")
    public Result<Void> batchDeleteMessages(@RequestBody Map<String, Object> body) {
        @SuppressWarnings("unchecked")
        List<?> rawIds = (List<?>) body.get("messageIds");
        // 兼容字符串和数字类型的消息ID（前端雪花ID可能是字符串）
        List<Long> messageIds = rawIds.stream()
                .map(id -> id instanceof String ? Long.parseLong((String) id) : ((Number) id).longValue())
                .collect(java.util.stream.Collectors.toList());
        String reason = (String) body.getOrDefault("reason", "");
        adminMessageService.batchDeleteMessages(messageIds, reason);
        return Result.success();
    }

    @Operation(summary = "获取消息统计")
    @GetMapping("/stats")
    public Result<Map<String, Object>> getMessageStats() {
        return Result.success(Map.of(
                "total", adminMessageService.countMessages(),
                "todayTotal", adminMessageService.countTodayMessages(),
                "typeDistribution", adminMessageService.getMessageTypeDistribution()
        ));
    }
}
