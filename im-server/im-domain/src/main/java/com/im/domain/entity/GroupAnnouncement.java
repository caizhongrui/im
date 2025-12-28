package com.im.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.im.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 群公告实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("im_group_announcement")
public class GroupAnnouncement extends BaseEntity {

    /**
     * 群组ID
     */
    private Long groupId;

    /**
     * 公告内容
     */
    private String content;

    /**
     * 发布者ID
     */
    private Long publisherId;

    /**
     * 是否置顶
     */
    private Boolean isPinned;
}
