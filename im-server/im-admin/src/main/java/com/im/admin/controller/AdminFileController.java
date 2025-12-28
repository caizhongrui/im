package com.im.admin.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.im.admin.annotation.AuditAction;
import com.im.admin.dto.request.FileQueryRequest;
import com.im.admin.dto.response.FileDetailResponse;
import com.im.admin.dto.response.FileStatsResponse;
import com.im.admin.dto.response.PageResponse;
import com.im.admin.entity.AuditLog;
import com.im.admin.service.AdminFileService;
import com.im.common.result.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 文件管理控制器
 */
@RestController
@RequestMapping("/admin/files")
@RequiredArgsConstructor
public class AdminFileController {

    private final AdminFileService adminFileService;

    /**
     * 分页查询文件
     */
    @GetMapping
    public Result<PageResponse<FileDetailResponse>> queryFiles(FileQueryRequest request) {
        IPage<FileDetailResponse> page = adminFileService.queryFiles(request);
        return Result.success(PageResponse.of(page));
    }

    /**
     * 获取文件详情
     */
    @GetMapping("/{id}")
    public Result<FileDetailResponse> getDetail(@PathVariable Long id) {
        FileDetailResponse detail = adminFileService.getById(id);
        return Result.success(detail);
    }

    /**
     * 删除文件
     */
    @DeleteMapping("/{id}")
    @AuditAction(action = AuditLog.ACTION_DELETE, module = AuditLog.MODULE_FILE,
            targetType = "file", description = "删除文件")
    public Result<Void> deleteFile(@PathVariable Long id) {
        adminFileService.deleteFile(id);
        return Result.success();
    }

    /**
     * 获取文件统计
     */
    @GetMapping("/stats")
    public Result<FileStatsResponse> getStats() {
        FileStatsResponse stats = adminFileService.getStats();
        return Result.success(stats);
    }
}
