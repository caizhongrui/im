package com.im.core.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 创建群公告请求
 */
@Data
public class CreateAnnouncementRequest {

    /**
     * 公告内容
     */
    @NotBlank(message = "公告内容不能为空")
    @Size(max = 2000, message = "公告内容不能超过2000个字符")
    private String content;

    /**
     * 是否置顶
     */
    private Boolean isPinned;
}
