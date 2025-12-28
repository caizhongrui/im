package com.im.admin.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 操作日志实体
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("im_audit_log")
public class AuditLog {

    /**
     * ID
     */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 操作者ID（管理员ID）
     */
    private Long operatorId;

    /**
     * 操作者用户名
     */
    private String operatorName;

    /**
     * 操作类型
     */
    private String action;

    /**
     * 操作模块
     */
    private String module;

    /**
     * 目标类型（如 user, group, message 等）
     */
    private String targetType;

    /**
     * 目标ID
     */
    private Long targetId;

    /**
     * 操作详情
     */
    private String detail;

    /**
     * 请求参数
     */
    private String requestParams;

    /**
     * 操作结果: SUCCESS, FAILED
     */
    private String result;

    /**
     * 错误信息
     */
    private String errorMessage;

    /**
     * IP 地址
     */
    private String ipAddress;

    /**
     * User-Agent
     */
    private String userAgent;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    // 操作类型常量
    public static final String ACTION_CREATE = "CREATE";
    public static final String ACTION_UPDATE = "UPDATE";
    public static final String ACTION_DELETE = "DELETE";
    public static final String ACTION_DISABLE = "DISABLE";
    public static final String ACTION_ENABLE = "ENABLE";
    public static final String ACTION_LOGIN = "LOGIN";
    public static final String ACTION_LOGOUT = "LOGOUT";
    public static final String ACTION_EXPORT = "EXPORT";
    public static final String ACTION_IMPORT = "IMPORT";

    // 模块常量
    public static final String MODULE_USER = "USER";
    public static final String MODULE_GROUP = "GROUP";
    public static final String MODULE_MESSAGE = "MESSAGE";
    public static final String MODULE_CLIENT = "CLIENT";
    public static final String MODULE_WEBHOOK = "WEBHOOK";
    public static final String MODULE_CONFIG = "CONFIG";
    public static final String MODULE_SENSITIVE_WORD = "SENSITIVE_WORD";
    public static final String MODULE_ADMIN = "ADMIN";
    public static final String MODULE_FILE = "FILE";
    public static final String MODULE_AUTH = "AUTH";

    // 结果常量
    public static final String RESULT_SUCCESS = "SUCCESS";
    public static final String RESULT_FAILED = "FAILED";
}
