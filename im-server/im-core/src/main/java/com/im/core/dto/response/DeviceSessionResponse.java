package com.im.core.dto.response;

import com.im.domain.entity.DeviceSession;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 设备会话响应
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeviceSessionResponse {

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
     * 是否在线
     */
    private Boolean isOnline;

    /**
     * 最后活跃时间
     */
    private LocalDateTime lastActiveTime;

    /**
     * 最后同步时间
     */
    private LocalDateTime lastSyncTime;

    /**
     * 从实体转换
     */
    public static DeviceSessionResponse fromEntity(DeviceSession session) {
        return DeviceSessionResponse.builder()
                .deviceId(session.getDeviceId())
                .deviceType(session.getDeviceType())
                .deviceName(session.getDeviceName())
                .isOnline(session.getIsOnline())
                .lastActiveTime(session.getLastActiveTime())
                .lastSyncTime(session.getLastSyncTime())
                .build();
    }
}
