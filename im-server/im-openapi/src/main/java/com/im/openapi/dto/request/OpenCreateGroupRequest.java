package com.im.openapi.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

/**
 * 开放 API - 创建群组请求
 */
@Data
public class OpenCreateGroupRequest {

    /**
     * 群名称
     */
    @NotBlank(message = "群名称不能为空")
    @Size(max = 50, message = "群名称最多50个字符")
    private String name;

    /**
     * 群主用户ID
     */
    @NotNull(message = "群主ID不能为空")
    private Long ownerId;

    /**
     * 初始成员ID列表（可选）
     */
    private List<Long> memberIds;
}
