package com.im.admin.controller;

import com.im.admin.dto.request.SensitiveWordRequest;
import com.im.admin.dto.response.PageResponse;
import com.im.admin.entity.SensitiveWord;
import com.im.admin.service.SensitiveWordService;
import com.im.common.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 管理后台 - 敏感词管理控制器
 */
@Tag(name = "管理后台 - 敏感词管理")
@RestController
@RequestMapping("/admin/sensitive-words")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class SensitiveWordController {

    private final SensitiveWordService sensitiveWordService;

    @Operation(summary = "分页查询敏感词")
    @GetMapping
    public Result<PageResponse<SensitiveWord>> queryWords(
            @Parameter(description = "关键词") @RequestParam(required = false) String keyword,
            @Parameter(description = "分类") @RequestParam(required = false) String category,
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "20") int size) {
        return Result.success(sensitiveWordService.queryWords(keyword, category, page, size));
    }

    @Operation(summary = "添加敏感词")
    @PostMapping
    public Result<Void> addWord(@Valid @RequestBody SensitiveWordRequest request) {
        sensitiveWordService.addWord(request);
        return Result.success();
    }

    @Operation(summary = "批量添加敏感词")
    @PostMapping("/batch")
    public Result<Void> batchAddWords(@RequestBody List<SensitiveWordRequest> requests) {
        sensitiveWordService.batchAddWords(requests);
        return Result.success();
    }

    @Operation(summary = "更新敏感词")
    @PutMapping("/{id}")
    public Result<Void> updateWord(
            @Parameter(description = "敏感词ID") @PathVariable Long id,
            @Valid @RequestBody SensitiveWordRequest request) {
        sensitiveWordService.updateWord(id, request);
        return Result.success();
    }

    @Operation(summary = "删除敏感词")
    @DeleteMapping("/{id}")
    public Result<Void> deleteWord(
            @Parameter(description = "敏感词ID") @PathVariable Long id) {
        sensitiveWordService.deleteWord(id);
        return Result.success();
    }

    @Operation(summary = "批量删除敏感词")
    @DeleteMapping("/batch")
    public Result<Void> batchDeleteWords(@RequestBody Map<String, List<Long>> body) {
        List<Long> ids = body.get("ids");
        sensitiveWordService.batchDeleteWords(ids);
        return Result.success();
    }

    @Operation(summary = "启用敏感词")
    @PostMapping("/{id}/enable")
    public Result<Void> enableWord(
            @Parameter(description = "敏感词ID") @PathVariable Long id) {
        sensitiveWordService.enableWord(id);
        return Result.success();
    }

    @Operation(summary = "禁用敏感词")
    @PostMapping("/{id}/disable")
    public Result<Void> disableWord(
            @Parameter(description = "敏感词ID") @PathVariable Long id) {
        sensitiveWordService.disableWord(id);
        return Result.success();
    }

    @Operation(summary = "检测敏感词")
    @PostMapping("/detect")
    public Result<List<String>> detectSensitiveWords(@RequestBody Map<String, String> body) {
        String text = body.get("text");
        return Result.success(sensitiveWordService.detectSensitiveWords(text));
    }

    @Operation(summary = "过滤敏感词")
    @PostMapping("/filter")
    public Result<Map<String, String>> filterSensitiveWords(@RequestBody Map<String, String> body) {
        String text = body.get("text");
        String filtered = sensitiveWordService.filterSensitiveWords(text);
        return Result.success(Map.of("original", text, "filtered", filtered));
    }

    @Operation(summary = "获取敏感词统计")
    @GetMapping("/stats")
    public Result<Map<String, Long>> getWordStats() {
        return Result.success(sensitiveWordService.getWordStats());
    }

    @Operation(summary = "刷新敏感词缓存")
    @PostMapping("/refresh")
    public Result<Void> refreshCache() {
        sensitiveWordService.refreshCache();
        return Result.success();
    }
}
