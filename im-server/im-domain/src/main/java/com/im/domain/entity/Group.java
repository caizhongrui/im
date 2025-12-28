package com.im.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.im.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 群组实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("im_group")
public class Group extends BaseEntity {

    /**
     * 群名称
     */
    private String name;

    /**
     * 群头像
     */
    private String avatar;

    /**
     * 群描述
     */
    private String description;

    /**
     * 群主ID
     */
    private Long ownerId;

    /**
     * 群类型：NORMAL-普通群，PROJECT-项目群
     */
    private String type;

    /**
     * 最大成员数
     */
    private Integer maxMembers;

    /**
     * 关联项目ID（项目群时有值）
     */
    private Long projectId;

    /**
     * 关联会话ID
     */
    private Long conversationId;

    // 群类型常量
    public static final String TYPE_NORMAL = "NORMAL";
    public static final String TYPE_PROJECT = "PROJECT";
}
