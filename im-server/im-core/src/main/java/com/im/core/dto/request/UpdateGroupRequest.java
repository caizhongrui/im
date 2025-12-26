package com.im.core.dto.request;

import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 更新群组请求
 */
@Data
public class UpdateGroupRequest {

    /**
     * 群名称
     */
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
}
