package com.im.admin.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.im.admin.dto.request.AuditLogQueryRequest;
import com.im.admin.entity.AuditLog;

/**
 * 操作日志服务
 */
public interface AuditLogService {

    /**
     * 记录操作日志
     */
    void log(AuditLog auditLog);

    /**
     * 记录操作日志（简化版）
     */
    void log(Long operatorId, String operatorName, String action, String module,
             String targetType, Long targetId, String detail, String result);

    /**
     * 分页查询操作日志
     */
    IPage<AuditLog> queryLogs(AuditLogQueryRequest request);

    /**
     * 获取日志详情
     */
    AuditLog getById(Long id);
}
