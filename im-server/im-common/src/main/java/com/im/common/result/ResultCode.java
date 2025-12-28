package com.im.common.result;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 响应状态码枚举
 */
@Getter
@AllArgsConstructor
public enum ResultCode {

    // 成功
    SUCCESS(200, "操作成功"),

    // 客户端错误 4xx
    FAIL(400, "操作失败"),
    PARAM_ERROR(400, "参数错误"),
    UNAUTHORIZED(401, "未授权"),
    TOKEN_EXPIRED(401, "Token已过期"),
    TOKEN_INVALID(401, "Token无效"),
    FORBIDDEN(403, "禁止访问"),
    NOT_FOUND(404, "资源不存在"),
    METHOD_NOT_ALLOWED(405, "方法不允许"),

    // 业务错误 5xx
    USER_NOT_FOUND(5001, "用户不存在"),
    USER_DISABLED(5002, "用户已禁用"),
    USERNAME_EXISTS(5003, "用户名已存在"),
    PASSWORD_ERROR(5004, "密码错误"),
    EMAIL_EXISTS(5005, "邮箱已存在"),
    PHONE_EXISTS(5006, "手机号已存在"),

    CONVERSATION_NOT_FOUND(5101, "会话不存在"),
    NOT_CONVERSATION_MEMBER(5102, "非会话成员"),

    GROUP_NOT_FOUND(5201, "群组不存在"),
    NOT_GROUP_MEMBER(5202, "非群组成员"),
    NOT_GROUP_OWNER(5203, "非群主"),
    NOT_GROUP_ADMIN(5204, "非管理员"),
    GROUP_FULL(5205, "群组已满"),

    MESSAGE_NOT_FOUND(5301, "消息不存在"),
    MESSAGE_REVOKE_TIMEOUT(5302, "消息撤回超时"),
    NOT_MESSAGE_SENDER(5303, "非消息发送者"),

    FILE_NOT_FOUND(5401, "文件不存在"),
    FILE_UPLOAD_FAIL(5402, "文件上传失败"),
    FILE_TOO_LARGE(5403, "文件过大"),
    FILE_TYPE_NOT_ALLOWED(5404, "文件类型不允许"),

    // OAuth 错误
    OAUTH_CLIENT_NOT_FOUND(5501, "应用不存在"),
    OAUTH_CLIENT_DISABLED(5502, "应用已禁用"),
    OAUTH_INVALID_REDIRECT_URI(5503, "回调地址无效"),
    OAUTH_INVALID_SCOPE(5504, "权限范围无效"),
    OAUTH_CODE_EXPIRED(5505, "授权码已过期"),
    OAUTH_TOKEN_EXPIRED(5506, "访问令牌已过期"),
    OAUTH_RATE_LIMITED(5507, "请求频率超限"),

    // 服务器错误
    INTERNAL_ERROR(500, "服务器内部错误"),
    SERVICE_UNAVAILABLE(503, "服务不可用"),
    SYSTEM_ERROR(500, "系统错误"),
    OPERATION_NOT_ALLOWED(403, "操作不允许"),

    // API 限流错误
    TOO_MANY_REQUESTS(429, "请求过于频繁"),
    QUOTA_EXCEEDED(429, "API 调用配额已用尽");

    private final Integer code;
    private final String message;

    /**
     * 获取 HTTP 状态码
     */
    public int getHttpStatus() {
        if (code >= 200 && code < 600) {
            return code;
        }
        // 业务错误码返回 400
        return code >= 5000 ? 400 : code;
    }
}
