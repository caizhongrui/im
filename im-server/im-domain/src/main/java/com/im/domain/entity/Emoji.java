package com.im.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 表情包实体
 */
@Data
@TableName("im_emoji")
public class Emoji {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 表情名称
     */
    private String name;

    /**
     * 表情URL
     */
    private String url;

    /**
     * 分类
     */
    private String category;

    /**
     * 排序
     */
    private Integer sortOrder;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    // 常用分类常量
    public static final String CATEGORY_DEFAULT = "default";
    public static final String CATEGORY_EMOJI = "emoji";
    public static final String CATEGORY_CUSTOM = "custom";
}
