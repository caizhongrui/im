package com.im.core.service;

import com.im.core.dto.request.SyncMessagesRequest;
import com.im.core.dto.response.DeviceSessionResponse;
import com.im.core.dto.response.SyncMessagesResponse;

import java.util.List;

/**
 * 消息同步服务接口
 */
public interface SyncService {

    /**
     * 同步消息
     *
     * @param userId  用户ID
     * @param request 同步请求
     * @return 同步结果
     */
    SyncMessagesResponse syncMessages(Long userId, SyncMessagesRequest request);

    /**
     * 注册设备
     *
     * @param userId     用户ID
     * @param deviceId   设备ID
     * @param deviceType 设备类型
     * @param deviceName 设备名称
     * @return 设备会话信息
     */
    DeviceSessionResponse registerDevice(Long userId, String deviceId, String deviceType, String deviceName);

    /**
     * 设备上线
     *
     * @param userId   用户ID
     * @param deviceId 设备ID
     */
    void deviceOnline(Long userId, String deviceId);

    /**
     * 设备下线
     *
     * @param userId   用户ID
     * @param deviceId 设备ID
     */
    void deviceOffline(Long userId, String deviceId);

    /**
     * 获取用户的设备列表
     *
     * @param userId 用户ID
     * @return 设备列表
     */
    List<DeviceSessionResponse> getUserDevices(Long userId);

    /**
     * 获取用户的在线设备列表
     *
     * @param userId 用户ID
     * @return 在线设备列表
     */
    List<DeviceSessionResponse> getOnlineDevices(Long userId);

    /**
     * 踢出设备
     *
     * @param userId   用户ID
     * @param deviceId 设备ID
     */
    void kickDevice(Long userId, String deviceId);

    /**
     * 踢出所有其他设备
     *
     * @param userId          用户ID
     * @param currentDeviceId 当前设备ID
     */
    void kickOtherDevices(Long userId, String currentDeviceId);
}
