package com.im.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.im.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 项目成员实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("im_project_member")
public class ProjectMember extends BaseEntity {

    /**
     * 项目ID
     */
    private Long projectId;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 角色
     */
    private String role;

    /**
     * 加入时间
     */
    private LocalDateTime joinedAt;

    // 角色常量
    public static final String ROLE_OWNER = "OWNER";     // 项目负责人
    public static final String ROLE_ADMIN = "ADMIN";     // 管理员
    public static final String ROLE_MEMBER = "MEMBER";   // 成员
}
