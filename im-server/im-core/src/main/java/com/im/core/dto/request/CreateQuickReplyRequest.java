package com.im.core.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 创建快捷回复请求
 */
@Data
public class CreateQuickReplyRequest {

    /**
     * 回复内容
     */
    @NotBlank(message = "回复内容不能为空")
    @Size(max = 500, message = "回复内容不能超过500字符")
    private String content;

    /**
     * 排序（可选）
     */
    private Integer sortOrder;
}
