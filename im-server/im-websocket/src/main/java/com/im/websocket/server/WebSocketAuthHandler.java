package com.im.websocket.server;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.handler.codec.http.FullHttpRequest;
import io.netty.handler.codec.http.QueryStringDecoder;
import io.netty.handler.codec.http.websocketx.WebSocketServerProtocolHandler;
import io.netty.handler.codec.http.websocketx.TextWebSocketFrame;
import io.netty.util.AttributeKey;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

/**
 * WebSocket 认证处理器
 */
@Slf4j
@Component
@ChannelHandler.Sharable
@RequiredArgsConstructor
public class WebSocketAuthHandler extends ChannelInboundHandlerAdapter {

    private static final AttributeKey<Long> USER_ID_KEY = AttributeKey.valueOf("userId");
    private static final AttributeKey<String> USERNAME_KEY = AttributeKey.valueOf("username");

    @Value("${jwt.secret}")
    private String jwtSecret;

    private final ChannelManager channelManager;

    private SecretKey key;

    @PostConstruct
    public void init() {
        this.key = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
    }

    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
        if (msg instanceof FullHttpRequest) {
            FullHttpRequest request = (FullHttpRequest) msg;

            // 从 URL 参数获取 Token
            String uri = request.uri();
            QueryStringDecoder decoder = new QueryStringDecoder(uri);
            Map<String, List<String>> params = decoder.parameters();

            List<String> tokenList = params.get("token");
            if (tokenList == null || tokenList.isEmpty()) {
                log.warn("WebSocket 连接缺少 token");
                ctx.close();
                return;
            }

            String token = tokenList.get(0);

            try {
                // 验证 Token
                Claims claims = Jwts.parser()
                        .verifyWith(key)
                        .build()
                        .parseSignedClaims(token)
                        .getPayload();

                Long userId = Long.parseLong(claims.getSubject());
                String username = claims.get("username", String.class);

                // 保存用户信息到 Channel 属性，等握手完成后再添加到 channelManager
                ctx.channel().attr(USER_ID_KEY).set(userId);
                ctx.channel().attr(USERNAME_KEY).set(username);

                log.info("WebSocket 认证成功: userId={}, username={}", userId, username);

            } catch (Exception e) {
                log.warn("WebSocket 认证失败: {}", e.getMessage());
                ctx.close();
                return;
            }
        }

        // 传递给下一个处理器
        ctx.fireChannelRead(msg);
    }

    @Override
    public void userEventTriggered(ChannelHandlerContext ctx, Object evt) throws Exception {
        log.info("收到用户事件: {}", evt.getClass().getSimpleName());

        if (evt instanceof WebSocketServerProtocolHandler.HandshakeComplete) {
            // WebSocket 握手完成，现在添加用户到连接管理器
            Long userId = ctx.channel().attr(USER_ID_KEY).get();
            String username = ctx.channel().attr(USERNAME_KEY).get();

            log.info("HandshakeComplete 事件: userId={}, username={}", userId, username);

            if (userId != null && username != null) {
                channelManager.addChannel(ctx.channel(), userId, username);

                // 广播用户上线通知
                com.im.websocket.protocol.WSMessage<Long> online =
                    com.im.websocket.protocol.WSMessage.of(
                        com.im.websocket.protocol.WSMessage.TYPE_ONLINE, userId
                    );
                channelManager.broadcastExcept(
                    new TextWebSocketFrame(toJson(online)), userId
                );

                log.info("WebSocket 握手完成，用户上线: userId={}, username={}, 当前在线: {}",
                    userId, username, channelManager.getOnlineCount());
            }
        }
        super.userEventTriggered(ctx, evt);
    }

    private String toJson(Object obj) {
        try {
            return new com.fasterxml.jackson.databind.ObjectMapper().writeValueAsString(obj);
        } catch (Exception e) {
            return "{}";
        }
    }
}
