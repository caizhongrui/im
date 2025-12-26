package com.im.core.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * 发送代码消息请求
 */
@Data
public class SendCodeMessageRequest {

    /**
     * 会话ID
     */
    @NotNull(message = "会话ID不能为空")
    private Long conversationId;

    /**
     * 编程语言
     */
    @NotBlank(message = "编程语言不能为空")
    private String language;

    /**
     * 代码内容
     */
    @NotBlank(message = "代码内容不能为空")
    private String code;

    /**
     * 标题（可选）
     */
    private String title;

    /**
     * 文件名（可选）
     */
    private String fileName;

    /**
     * 回复消息ID（可选）
     */
    private Long replyToId;

    /**
     * @用户ID列表（可选）
     */
    private List<Long> atUserIds;
}
