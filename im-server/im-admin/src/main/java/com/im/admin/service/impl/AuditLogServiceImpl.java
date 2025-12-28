package com.im.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.im.admin.dto.request.AuditLogQueryRequest;
import com.im.admin.entity.AuditLog;
import com.im.admin.mapper.AuditLogMapper;
import com.im.admin.service.AuditLogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 操作日志服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuditLogServiceImpl implements AuditLogService {

    private final AuditLogMapper auditLogMapper;
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    @Async
    public void log(AuditLog auditLog) {
        try {
            if (auditLog.getCreatedAt() == null) {
                auditLog.setCreatedAt(LocalDateTime.now());
            }
            auditLogMapper.insert(auditLog);
        } catch (Exception e) {
            log.error("记录操作日志失败: {}", e.getMessage());
        }
    }

    @Override
    @Async
    public void log(Long operatorId, String operatorName, String action, String module,
                    String targetType, Long targetId, String detail, String result) {
        AuditLog auditLog = AuditLog.builder()
                .operatorId(operatorId)
                .operatorName(operatorName)
                .action(action)
                .module(module)
                .targetType(targetType)
                .targetId(targetId)
                .detail(detail)
                .result(result)
                .createdAt(LocalDateTime.now())
                .build();
        log(auditLog);
    }

    @Override
    public IPage<AuditLog> queryLogs(AuditLogQueryRequest request) {
        Page<AuditLog> page = new Page<>(request.getPage(), request.getSize());

        LambdaQueryWrapper<AuditLog> wrapper = new LambdaQueryWrapper<>();

        if (StringUtils.hasText(request.getOperatorName())) {
            wrapper.like(AuditLog::getOperatorName, request.getOperatorName());
        }
        if (StringUtils.hasText(request.getAction())) {
            wrapper.eq(AuditLog::getAction, request.getAction());
        }
        if (StringUtils.hasText(request.getModule())) {
            wrapper.eq(AuditLog::getModule, request.getModule());
        }
        if (StringUtils.hasText(request.getTargetType())) {
            wrapper.eq(AuditLog::getTargetType, request.getTargetType());
        }
        if (StringUtils.hasText(request.getResult())) {
            wrapper.eq(AuditLog::getResult, request.getResult());
        }
        if (StringUtils.hasText(request.getStartTime())) {
            wrapper.ge(AuditLog::getCreatedAt, LocalDateTime.parse(request.getStartTime(), FORMATTER));
        }
        if (StringUtils.hasText(request.getEndTime())) {
            wrapper.le(AuditLog::getCreatedAt, LocalDateTime.parse(request.getEndTime(), FORMATTER));
        }

        wrapper.orderByDesc(AuditLog::getCreatedAt);

        return auditLogMapper.selectPage(page, wrapper);
    }

    @Override
    public AuditLog getById(Long id) {
        return auditLogMapper.selectById(id);
    }
}
