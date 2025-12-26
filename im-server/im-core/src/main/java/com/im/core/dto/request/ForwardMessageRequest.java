package com.im.core.dto.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * 转发消息请求
 */
@Data
public class ForwardMessageRequest {

    /**
     * 要转发的消息ID列表
     */
    @NotEmpty(message = "消息ID不能为空")
    private List<Long> messageIds;

    /**
     * 目标会话ID列表
     */
    @NotEmpty(message = "目标会话不能为空")
    private List<Long> targetConversationIds;

    /**
     * 转发类型：SINGLE-逐条转发，MERGE-合并转发
     */
    @NotNull(message = "转发类型不能为空")
    private ForwardType forwardType;

    public enum ForwardType {
        /**
         * 逐条转发
         */
        SINGLE,
        /**
         * 合并转发
         */
        MERGE
    }
}
