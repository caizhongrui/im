package com.im.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 设备会话实体（用于多端同步）
 */
@Data
@TableName("im_device_session")
public class DeviceSession {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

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
     * 最后同步的消息ID
     */
    private Long lastSyncMessageId;

    /**
     * 最后同步时间
     */
    private LocalDateTime lastSyncTime;

    /**
     * 最后在线时间
     */
    private LocalDateTime lastActiveTime;

    /**
     * 是否在线
     */
    private Boolean isOnline;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;

    // 设备类型常量
    public static final String TYPE_WEB = "WEB";
    public static final String TYPE_DESKTOP = "DESKTOP";
    public static final String TYPE_MOBILE = "MOBILE";
    public static final String TYPE_API = "API";
}
