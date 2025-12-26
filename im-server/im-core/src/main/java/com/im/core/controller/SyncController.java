package com.im.core.controller;

import com.im.common.result.Result;
import com.im.core.dto.request.SyncMessagesRequest;
import com.im.core.dto.response.DeviceSessionResponse;
import com.im.core.dto.response.SyncMessagesResponse;
import com.im.core.security.UserPrincipal;
import com.im.core.service.SyncService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 消息同步控制器
 */
@RestController
@RequestMapping("/sync")
@RequiredArgsConstructor
public class SyncController {

    private final SyncService syncService;

    /**
     * 同步消息
     */
    @PostMapping("/messages")
    public Result<SyncMessagesResponse> syncMessages(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody SyncMessagesRequest request) {
        SyncMessagesResponse response = syncService.syncMessages(principal.getId(), request);
        return Result.success(response);
    }

    /**
     * 注册设备
     */
    @PostMapping("/device/register")
    public Result<DeviceSessionResponse> registerDevice(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam String deviceId,
            @RequestParam(required = false) String deviceType,
            @RequestParam(required = false) String deviceName) {
        DeviceSessionResponse response = syncService.registerDevice(
                principal.getId(), deviceId, deviceType, deviceName);
        return Result.success(response);
    }

    /**
     * 设备上线
     */
    @PostMapping("/device/online")
    public Result<Void> deviceOnline(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam String deviceId) {
        syncService.deviceOnline(principal.getId(), deviceId);
        return Result.success();
    }

    /**
     * 设备下线
     */
    @PostMapping("/device/offline")
    public Result<Void> deviceOffline(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam String deviceId) {
        syncService.deviceOffline(principal.getId(), deviceId);
        return Result.success();
    }

    /**
     * 获取我的设备列表
     */
    @GetMapping("/devices")
    public Result<List<DeviceSessionResponse>> getMyDevices(
            @AuthenticationPrincipal UserPrincipal principal) {
        List<DeviceSessionResponse> devices = syncService.getUserDevices(principal.getId());
        return Result.success(devices);
    }

    /**
     * 获取在线设备列表
     */
    @GetMapping("/devices/online")
    public Result<List<DeviceSessionResponse>> getOnlineDevices(
            @AuthenticationPrincipal UserPrincipal principal) {
        List<DeviceSessionResponse> devices = syncService.getOnlineDevices(principal.getId());
        return Result.success(devices);
    }

    /**
     * 踢出设备
     */
    @PostMapping("/device/kick")
    public Result<Void> kickDevice(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam String deviceId) {
        syncService.kickDevice(principal.getId(), deviceId);
        return Result.success();
    }

    /**
     * 踢出其他所有设备
     */
    @PostMapping("/device/kick-others")
    public Result<Void> kickOtherDevices(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam String currentDeviceId) {
        syncService.kickOtherDevices(principal.getId(), currentDeviceId);
        return Result.success();
    }
}
