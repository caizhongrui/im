package com.im.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.im.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 群组共享文件实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("im_group_file")
public class GroupFile extends BaseEntity {

    /**
     * 群组ID
     */
    private Long groupId;

    /**
     * 文件ID（关联im_file表）
     */
    private Long fileId;

    /**
     * 上传者ID
     */
    private Long uploaderId;

    /**
     * 文件描述
     */
    private String description;

    /**
     * 下载次数
     */
    private Integer downloadCount;
}
