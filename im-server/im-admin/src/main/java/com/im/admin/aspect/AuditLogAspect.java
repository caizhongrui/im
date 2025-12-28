package com.im.admin.aspect;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.im.admin.annotation.AuditAction;
import com.im.admin.entity.AuditLog;
import com.im.admin.security.AdminUserPrincipal;
import com.im.admin.service.AuditLogService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Method;
import java.time.LocalDateTime;

/**
 * 操作日志 AOP 切面
 */
@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class AuditLogAspect {

    private final AuditLogService auditLogService;
    private final ObjectMapper objectMapper;

    @Around("@annotation(com.im.admin.annotation.AuditAction)")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        // 获取注解信息
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        AuditAction auditAction = method.getAnnotation(AuditAction.class);

        // 获取当前用户
        Long operatorId = null;
        String operatorName = null;
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof AdminUserPrincipal) {
            AdminUserPrincipal principal = (AdminUserPrincipal) authentication.getPrincipal();
            operatorId = principal.getId();
            operatorName = principal.getUsername();
        }

        // 获取请求信息
        String ipAddress = null;
        String userAgent = null;
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            ipAddress = getClientIp(request);
            userAgent = request.getHeader("User-Agent");
        }

        // 获取请求参数
        String requestParams = null;
        try {
            Object[] args = joinPoint.getArgs();
            if (args != null && args.length > 0) {
                // 过滤掉不能序列化的参数
                Object[] filteredArgs = filterArgs(args);
                if (filteredArgs.length > 0) {
                    requestParams = objectMapper.writeValueAsString(filteredArgs);
                    if (requestParams.length() > 2000) {
                        requestParams = requestParams.substring(0, 2000) + "...";
                    }
                }
            }
        } catch (Exception e) {
            log.debug("序列化请求参数失败: {}", e.getMessage());
        }

        // 执行目标方法
        String result = AuditLog.RESULT_SUCCESS;
        String errorMessage = null;
        Object returnValue = null;

        try {
            returnValue = joinPoint.proceed();
            return returnValue;
        } catch (Throwable e) {
            result = AuditLog.RESULT_FAILED;
            errorMessage = e.getMessage();
            if (errorMessage != null && errorMessage.length() > 500) {
                errorMessage = errorMessage.substring(0, 500);
            }
            throw e;
        } finally {
            // 记录日志
            try {
                AuditLog auditLog = AuditLog.builder()
                        .operatorId(operatorId)
                        .operatorName(operatorName)
                        .action(auditAction.action())
                        .module(auditAction.module())
                        .targetType(auditAction.targetType())
                        .detail(auditAction.description())
                        .requestParams(requestParams)
                        .result(result)
                        .errorMessage(errorMessage)
                        .ipAddress(ipAddress)
                        .userAgent(userAgent)
                        .createdAt(LocalDateTime.now())
                        .build();

                auditLogService.log(auditLog);
            } catch (Exception e) {
                log.error("记录操作日志失败: {}", e.getMessage());
            }
        }
    }

    /**
     * 过滤不能序列化的参数
     */
    private Object[] filterArgs(Object[] args) {
        return java.util.Arrays.stream(args)
                .filter(arg -> arg != null)
                .filter(arg -> !(arg instanceof HttpServletRequest))
                .filter(arg -> !(arg instanceof org.springframework.security.core.Authentication))
                .filter(arg -> !(arg instanceof AdminUserPrincipal))
                .filter(arg -> !arg.getClass().getName().startsWith("org.springframework"))
                .toArray();
    }

    /**
     * 获取客户端 IP
     */
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        // 取第一个 IP
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}
