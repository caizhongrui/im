package com.im.core.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

/**
 * 创建群组请求
 */
@Data
public class CreateGroupRequest {

    /**
     * 群名称
     */
    @NotBlank(message = "群名称不能为空")
    @Size(max = 50, message = "群名称不能超过50个字符")
    private String name;

    /**
     * 群头像
     */
    private String avatar;

    /**
     * 群描述
     */
    @Size(max = 500, message = "群描述不能超过500个字符")
    private String description;

    /**
     * 初始成员ID列表
     */
    private List<Long> memberIds;

    /**
     * 最大成员数（默认500）
     */
    private Integer maxMembers;
}
