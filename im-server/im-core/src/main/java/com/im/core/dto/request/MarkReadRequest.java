package com.im.core.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * 标记已读请求
 */
@Data
public class MarkReadRequest {

    /**
     * 会话ID
     */
    @NotNull(message = "会话ID不能为空")
    private Long conversationId;

    /**
     * 消息ID列表（可选，不传则标记会话所有未读为已读）
     */
    private List<Long> messageIds;
}
