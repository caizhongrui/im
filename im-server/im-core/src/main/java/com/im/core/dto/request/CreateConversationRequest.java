package com.im.core.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * 创建会话请求
 */
@Data
public class CreateConversationRequest {

    /**
     * 会话类型：PRIVATE-私聊，GROUP-群聊
     */
    @NotNull(message = "会话类型不能为空")
    private String type;

    /**
     * 目标用户ID（私聊时必填）
     */
    private Long targetUserId;

    /**
     * 群组名称（群聊时必填）
     */
    private String name;

    /**
     * 群组头像
     */
    private String avatar;

    /**
     * 群成员ID列表（群聊时必填）
     */
    private List<Long> memberIds;
}
