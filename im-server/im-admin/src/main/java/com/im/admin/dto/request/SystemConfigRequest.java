package com.im.admin.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 系统配置请求
 */
@Data
public class SystemConfigRequest {

    /**
     * 配置键
     */
    @NotBlank(message = "配置键不能为空")
    private String key;

    /**
     * 配置值
     */
    @NotBlank(message = "配置值不能为空")
    private String value;

    /**
     * 配置类型: string, number, boolean, json
     */
    private String valueType = "string";

    /**
     * 配置分组
     */
    private String group = "general";

    /**
     * 描述
     */
    private String description;
}
