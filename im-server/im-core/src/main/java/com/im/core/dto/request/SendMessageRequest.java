package com.im.core.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * 发送消息请求
 */
@Data
public class SendMessageRequest {

    /**
     * 会话ID
     */
    @NotNull(message = "会话ID不能为空")
    private Long conversationId;

    /**
     * 消息类型：TEXT-文本，IMAGE-图片，FILE-文件，CODE-代码
     */
    @NotBlank(message = "消息类型不能为空")
    private String type;

    /**
     * 消息内容
     */
    @NotBlank(message = "消息内容不能为空")
    private String content;

    /**
     * 回复消息ID（可选）
     */
    private Long replyToId;

    /**
     * @用户ID列表（可选）
     */
    private List<Long> atUserIds;

    /**
     * 客户端消息ID（用于消息去重和确认）
     */
    private String clientMessageId;
}
