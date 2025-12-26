package com.im.openapi.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Webhook 配置实体
 */
@Data
@TableName(value = "im_webhook_config", autoResultMap = true)
public class WebhookConfig {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 客户端 ID
     */
    private String clientId;

    /**
     * Webhook URL
     */
    private String url;

    /**
     * 签名密钥
     */
    private String secret;

    /**
     * 订阅的事件类型列表
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<String> events;

    /**
     * 是否启用
     */
    private Boolean enabled;

    /**
     * 重试次数
     */
    private Integer retryCount;

    /**
     * 超时时间（秒）
     */
    private Integer timeout;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;

    // 事件类型常量
    public static final String EVENT_MESSAGE_CREATED = "message.created";
    public static final String EVENT_MESSAGE_UPDATED = "message.updated";
    public static final String EVENT_MESSAGE_DELETED = "message.deleted";
    public static final String EVENT_GROUP_CREATED = "group.created";
    public static final String EVENT_GROUP_UPDATED = "group.updated";
    public static final String EVENT_GROUP_MEMBER_ADDED = "group.member.added";
    public static final String EVENT_GROUP_MEMBER_REMOVED = "group.member.removed";
    public static final String EVENT_USER_STATUS_CHANGED = "user.status.changed";
}
