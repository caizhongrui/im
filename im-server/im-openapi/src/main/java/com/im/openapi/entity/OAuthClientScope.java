package com.im.openapi.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * OAuth 客户端权限范围实体
 */
@Data
@TableName("im_oauth_client_scope")
public class OAuthClientScope {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 应用 ID
     */
    private String clientId;

    /**
     * 权限范围
     */
    private String scope;

    /**
     * 描述
     */
    private String description;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    // 预定义权限范围
    public static final String SCOPE_USER_READ = "user:read";
    public static final String SCOPE_USER_WRITE = "user:write";
    public static final String SCOPE_MESSAGE_READ = "message:read";
    public static final String SCOPE_MESSAGE_WRITE = "message:write";
    public static final String SCOPE_GROUP_READ = "group:read";
    public static final String SCOPE_GROUP_WRITE = "group:write";
    public static final String SCOPE_FILE_READ = "file:read";
    public static final String SCOPE_FILE_WRITE = "file:write";
    public static final String SCOPE_PROJECT_READ = "project:read";
    public static final String SCOPE_PROJECT_WRITE = "project:write";
}
