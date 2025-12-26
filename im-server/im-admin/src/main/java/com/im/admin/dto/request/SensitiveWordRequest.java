package com.im.admin.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 敏感词请求
 */
@Data
public class SensitiveWordRequest {

    /**
     * 敏感词
     */
    @NotBlank(message = "敏感词不能为空")
    private String word;

    /**
     * 分类: politics, porn, ads, abuse, other
     */
    private String category = "other";

    /**
     * 处理方式: replace, block, warn
     */
    private String handleType = "replace";

    /**
     * 替换内容
     */
    private String replacement = "***";

    /**
     * 是否启用
     */
    private Boolean enabled = true;
}
