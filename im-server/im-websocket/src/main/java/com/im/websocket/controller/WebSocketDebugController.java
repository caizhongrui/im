package com.im.websocket.controller;

import com.im.websocket.server.ChannelManager;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * WebSocket 调试控制器
 */
@RestController
@RequestMapping("/debug/ws")
@RequiredArgsConstructor
public class WebSocketDebugController {

    private final ChannelManager channelManager;

    @GetMapping("/online")
    public Map<String, Object> getOnlineUsers() {
        Set<Long> onlineUserIds = channelManager.getOnlineUserIds();
        Map<String, Object> result = new HashMap<>();
        result.put("onlineCount", channelManager.getOnlineCount());
        result.put("connectionCount", channelManager.getConnectionCount());
        result.put("onlineUserIds", onlineUserIds);
        return result;
    }
}
