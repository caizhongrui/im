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
 * OAuth 客户端（接入方应用）实体
 */
@Data
@TableName(value = "im_oauth_client", autoResultMap = true)
public class OAuthClient {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 应用ID (client_id)
     */
    private String clientId;

    /**
     * 应用密钥 (client_secret)
     */
    private String clientSecret;

    /**
     * 应用名称
     */
    private String name;

    /**
     * 应用描述
     */
    private String description;

    /**
     * Logo URL
     */
    private String logo;

    /**
     * 主页 URL
     */
    private String homepageUrl;

    /**
     * 回调 URL 列表
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<String> callbackUrls;

    /**
     * 所有者 ID
     */
    private Long ownerId;

    /**
     * 状态
     */
    private String status;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;

    // 状态常量
    public static final String STATUS_PENDING = "PENDING";      // 待审核
    public static final String STATUS_APPROVED = "APPROVED";    // 已通过
    public static final String STATUS_REJECTED = "REJECTED";    // 已拒绝
    public static final String STATUS_DISABLED = "DISABLED";    // 已禁用
}
