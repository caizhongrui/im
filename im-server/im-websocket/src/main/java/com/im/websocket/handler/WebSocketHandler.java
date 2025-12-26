package com.im.websocket.handler;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.im.websocket.protocol.WSMessage;
import com.im.websocket.server.ChannelManager;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.handler.codec.http.websocketx.TextWebSocketFrame;
import io.netty.handler.timeout.IdleState;
import io.netty.handler.timeout.IdleStateEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

/**
 * WebSocket 消息处理器
 */
@Slf4j
@Component
@ChannelHandler.Sharable
@RequiredArgsConstructor
public class WebSocketHandler extends SimpleChannelInboundHandler<TextWebSocketFrame> {

    private final ChannelManager channelManager;
    private final ObjectMapper objectMapper;
    private final RedisTemplate<String, Object> redisTemplate;

    /**
     * Redis 消息通道
     */
    private static final String REDIS_MESSAGE_CHANNEL = "im:message:channel";

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, TextWebSocketFrame frame) throws Exception {
        String content = frame.text();
        log.debug("收到消息: {}", content);

        try {
            WSMessage<?> message = objectMapper.readValue(content, WSMessage.class);
            handleMessage(ctx, message);
        } catch (Exception e) {
            log.error("消息解析失败: {}", content, e);
            sendError(ctx, "消息格式错误");
        }
    }

    /**
     * 处理消息
     */
    private void handleMessage(ChannelHandlerContext ctx, WSMessage<?> message) {
        String type = message.getType();
        Long userId = channelManager.getUserId(ctx.channel());

        switch (type) {
            case WSMessage.TYPE_PING:
                // 心跳响应
                sendPong(ctx);
                break;

            case WSMessage.TYPE_MESSAGE:
                // 聊天消息 - 发布到 Redis
                publishMessage(message);
                break;

            case WSMessage.TYPE_TYPING:
                // 正在输入 - 转发给目标用户
                forwardTyping(userId, message);
                break;

            case WSMessage.TYPE_READ:
                // 已读回执 - 发布到 Redis
                publishMessage(message);
                break;

            default:
                log.warn("未知消息类型: {}", type);
        }
    }

    /**
     * 发送心跳响应
     */
    private void sendPong(ChannelHandlerContext ctx) {
        WSMessage<Object> pong = WSMessage.of(WSMessage.TYPE_PONG, null);
        ctx.writeAndFlush(new TextWebSocketFrame(toJson(pong)));
    }

    /**
     * 发送错误消息
     */
    private void sendError(ChannelHandlerContext ctx, String errorMessage) {
        WSMessage<String> error = WSMessage.of(WSMessage.TYPE_ERROR, errorMessage);
        ctx.writeAndFlush(new TextWebSocketFrame(toJson(error)));
    }

    /**
     * 发布消息到 Redis
     */
    private void publishMessage(WSMessage<?> message) {
        try {
            String json = objectMapper.writeValueAsString(message);
            redisTemplate.convertAndSend(REDIS_MESSAGE_CHANNEL, json);
        } catch (Exception e) {
            log.error("发布消息到Redis失败", e);
        }
    }

    /**
     * 转发打字状态
     */
    private void forwardTyping(Long fromUserId, WSMessage<?> message) {
        // 从消息数据中获取目标用户ID
        if (message.getData() instanceof java.util.Map) {
            @SuppressWarnings("unchecked")
            java.util.Map<String, Object> data = (java.util.Map<String, Object>) message.getData();
            Object targetUserIdObj = data.get("targetUserId");
            if (targetUserIdObj != null) {
                Long targetUserId = Long.parseLong(targetUserIdObj.toString());
                data.put("userId", fromUserId);
                channelManager.sendToUser(targetUserId, new TextWebSocketFrame(toJson(message)));
            }
        }
    }

    @Override
    public void channelActive(ChannelHandlerContext ctx) throws Exception {
        log.debug("连接建立: {}", ctx.channel().id());
        super.channelActive(ctx);
    }

    @Override
    public void channelInactive(ChannelHandlerContext ctx) throws Exception {
        Long userId = channelManager.getUserId(ctx.channel());
        log.info("连接断开: channelId={}, userId={}", ctx.channel().id(), userId);
        channelManager.removeChannel(ctx.channel());

        // 广播用户下线通知
        if (userId != null && !channelManager.isOnline(userId)) {
            WSMessage<Long> offline = WSMessage.of(WSMessage.TYPE_OFFLINE, userId);
            String json = toJson(offline);
            log.info("广播用户下线通知: userId={}, message={}", userId, json);
            channelManager.broadcast(new TextWebSocketFrame(json));
        }

        super.channelInactive(ctx);
    }

    @Override
    public void userEventTriggered(ChannelHandlerContext ctx, Object evt) throws Exception {
        if (evt instanceof IdleStateEvent) {
            IdleStateEvent event = (IdleStateEvent) evt;
            if (event.state() == IdleState.READER_IDLE) {
                log.info("心跳超时，关闭连接: {}", ctx.channel().id());
                ctx.close();
            }
        } else if (evt instanceof io.netty.handler.codec.http.websocketx.WebSocketServerProtocolHandler.HandshakeComplete) {
            // WebSocket 握手完成，添加用户到连接管理器
            Long userId = ctx.channel().attr(ChannelManager.USER_ID_KEY).get();
            String username = ctx.channel().attr(ChannelManager.USERNAME_KEY).get();

            log.info("WebSocket 握手完成: userId={}, username={}", userId, username);

            if (userId != null && username != null) {
                channelManager.addChannel(ctx.channel(), userId, username);

                // 广播用户上线通知
                WSMessage<Long> online = WSMessage.of(WSMessage.TYPE_ONLINE, userId);
                channelManager.broadcastExcept(new TextWebSocketFrame(toJson(online)), userId);

                log.info("用户上线: userId={}, username={}, 当前在线: {}",
                    userId, username, channelManager.getOnlineCount());
            }
        }
        super.userEventTriggered(ctx, evt);
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {
        log.error("WebSocket异常: {}", ctx.channel().id(), cause);
        ctx.close();
    }

    private String toJson(Object obj) {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (Exception e) {
            log.error("JSON序列化失败", e);
            return "{}";
        }
    }
}
