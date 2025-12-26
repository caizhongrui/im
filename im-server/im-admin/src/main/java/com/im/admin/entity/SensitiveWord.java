package com.im.admin.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 敏感词实体
 */
@Data
@TableName("im_sensitive_word")
public class SensitiveWord {

    /**
     * ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 敏感词
     */
    private String word;

    /**
     * 分类: politics, porn, ads, abuse, other
     */
    private String category;

    /**
     * 处理方式: replace, block, warn
     */
    private String handleType;

    /**
     * 替换内容
     */
    private String replacement;

    /**
     * 是否启用
     */
    private Boolean enabled;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    /**
     * 逻辑删除
     */
    @TableLogic
    private Boolean deleted;
}
