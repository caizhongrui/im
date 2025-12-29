package com.im.websocket.protocol;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * WebSocket 消息协议
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WSMessage<T> {

    /**
     * 消息类型
     */
    private String type;

    /**
     * 消息数据
     */
    private T data;

    /**
     * 时间戳
     */
    private Long timestamp;

    /**
     * 消息序号
     */
    private Long seq;

    /**
     * 创建消息
     */
    public static <T> WSMessage<T> of(String type, T data) {
        return WSMessage.<T>builder()
                .type(type)
                .data(data)
                .timestamp(System.currentTimeMillis())
                .build();
    }

    /**
     * 消息类型常量
     */
    public static final String TYPE_MESSAGE = "MESSAGE";          // 聊天消息
    public static final String TYPE_ACK = "ACK";                  // 确认
    public static final String TYPE_PING = "PING";                // 心跳请求
    public static final String TYPE_PONG = "PONG";                // 心跳响应
    public static final String TYPE_NOTIFY = "NOTIFY";            // 通知
    public static final String TYPE_TYPING = "TYPING";            // 正在输入
    public static final String TYPE_READ = "READ";                // 已读
    public static final String TYPE_ONLINE = "ONLINE";            // 上线
    public static final String TYPE_OFFLINE = "OFFLINE";          // 下线
    public static final String TYPE_REVOKE = "REVOKE";            // 撤回
    public static final String TYPE_ERROR = "ERROR";              // 错误
    public static final String TYPE_FRIEND_REQUEST = "FRIEND_REQUEST";        // 收到好友请求
    public static final String TYPE_FRIEND_ACCEPTED = "FRIEND_ACCEPTED";      // 好友请求被接受
    public static final String TYPE_FRIEND_REJECTED = "FRIEND_REJECTED";      // 好友请求被拒绝
    public static final String TYPE_GROUP_EVENT = "GROUP_EVENT";              // 群组事件
    public static final String TYPE_KICKED = "KICKED";                        // 被踢下线（其他设备登录）
}
