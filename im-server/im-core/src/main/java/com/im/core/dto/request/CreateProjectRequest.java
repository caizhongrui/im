package com.im.core.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

/**
 * 创建项目请求
 */
@Data
public class CreateProjectRequest {

    /**
     * 项目名称
     */
    @NotBlank(message = "项目名称不能为空")
    @Size(max = 100, message = "项目名称不能超过100个字符")
    private String name;

    /**
     * 项目描述
     */
    @Size(max = 1000, message = "项目描述不能超过1000个字符")
    private String description;

    /**
     * 初始成员ID列表
     */
    private List<Long> memberIds;

    /**
     * 是否自动创建项目群组
     */
    private Boolean createGroup = true;
}
