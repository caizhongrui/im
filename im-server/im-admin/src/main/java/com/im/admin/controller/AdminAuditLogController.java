package com.im.admin.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.im.admin.dto.request.AuditLogQueryRequest;
import com.im.admin.dto.response.PageResponse;
import com.im.admin.entity.AuditLog;
import com.im.admin.service.AuditLogService;
import com.im.common.result.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 操作日志控制器
 */
@RestController
@RequestMapping("/admin/audit-logs")
@RequiredArgsConstructor
public class AdminAuditLogController {

    private final AuditLogService auditLogService;

    /**
     * 分页查询操作日志
     */
    @GetMapping
    public Result<PageResponse<AuditLog>> queryLogs(AuditLogQueryRequest request) {
        IPage<AuditLog> page = auditLogService.queryLogs(request);
        return Result.success(PageResponse.of(page));
    }

    /**
     * 获取日志详情
     */
    @GetMapping("/{id}")
    public Result<AuditLog> getDetail(@PathVariable Long id) {
        AuditLog log = auditLogService.getById(id);
        return Result.success(log);
    }
}
