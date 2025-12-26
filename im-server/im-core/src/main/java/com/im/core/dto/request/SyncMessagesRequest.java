package com.im.core.dto.request;

import lombok.Data;

/**
 * 同步消息请求
 */
@Data
public class SyncMessagesRequest {

    /**
     * 设备ID
     */
    private String deviceId;

    /**
     * 设备类型
     */
    private String deviceType;

    /**
     * 设备名称
     */
    private String deviceName;

    /**
     * 上次同步的消息ID（用于增量同步）
     */
    private Long lastSyncMessageId;

    /**
     * 指定会话ID（可选，不传则同步所有会话）
     */
    private Long conversationId;

    /**
     * 每个会话同步的消息数量限制
     */
    private Integer limit;
}
