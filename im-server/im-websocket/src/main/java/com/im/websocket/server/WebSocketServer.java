package com.im.websocket.server;

import com.im.websocket.handler.WebSocketHandler;
import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.*;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.handler.codec.http.HttpObjectAggregator;
import io.netty.handler.codec.http.HttpServerCodec;
import io.netty.handler.codec.http.websocketx.WebSocketServerProtocolConfig;
import io.netty.handler.codec.http.websocketx.WebSocketServerProtocolHandler;
import io.netty.handler.stream.ChunkedWriteHandler;
import io.netty.handler.timeout.IdleStateHandler;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * WebSocket 服务端
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class WebSocketServer {

    @Value("${websocket.port:8083}")
    private int port;

    @Value("${websocket.path:/ws}")
    private String path;

    @Value("${websocket.enabled:true}")
    private boolean enabled;

    private final WebSocketHandler webSocketHandler;
    private final WebSocketAuthHandler webSocketAuthHandler;
    private final CorsHandler corsHandler;

    private EventLoopGroup bossGroup;
    private EventLoopGroup workerGroup;
    private Channel serverChannel;

    @PostConstruct
    public void start() {
        if (!enabled) {
            log.info("WebSocket 服务已禁用");
            return;
        }
        new Thread(this::run, "websocket-server").start();
    }

    private void run() {
        bossGroup = new NioEventLoopGroup(1);
        workerGroup = new NioEventLoopGroup();

        try {
            ServerBootstrap bootstrap = new ServerBootstrap()
                    .group(bossGroup, workerGroup)
                    .channel(NioServerSocketChannel.class)
                    .option(ChannelOption.SO_BACKLOG, 1024)
                    .childOption(ChannelOption.SO_KEEPALIVE, true)
                    .childOption(ChannelOption.TCP_NODELAY, true)
                    .childHandler(new ChannelInitializer<SocketChannel>() {
                        @Override
                        protected void initChannel(SocketChannel ch) {
                            ChannelPipeline pipeline = ch.pipeline();

                            // HTTP 编解码器
                            pipeline.addLast(new HttpServerCodec());
                            // 聚合 HTTP 消息
                            pipeline.addLast(new HttpObjectAggregator(65536));
                            // 大文件传输
                            pipeline.addLast(new ChunkedWriteHandler());
                            // CORS 处理
                            pipeline.addLast(corsHandler);
                            // 心跳检测 (35秒无读取则触发，配合客户端30秒心跳)
                            pipeline.addLast(new IdleStateHandler(35, 0, 0, TimeUnit.SECONDS));
                            // WebSocket 认证处理器
                            pipeline.addLast(webSocketAuthHandler);
                            // WebSocket 协议处理器
                            WebSocketServerProtocolConfig wsConfig = WebSocketServerProtocolConfig.newBuilder()
                                    .websocketPath(path)
                                    .checkStartsWith(true)  // 允许 /ws?token=xxx 形式的 URL
                                    .allowExtensions(true)
                                    .maxFramePayloadLength(65536)
                                    .build();
                            pipeline.addLast(new WebSocketServerProtocolHandler(wsConfig));
                            // 业务处理器
                            pipeline.addLast(webSocketHandler);
                        }
                    });

            ChannelFuture future = bootstrap.bind(port).sync();
            serverChannel = future.channel();
            log.info("WebSocket 服务启动成功, 端口: {}, 路径: {}", port, path);

            serverChannel.closeFuture().sync();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("WebSocket 服务启动失败", e);
        } finally {
            shutdown();
        }
    }

    @PreDestroy
    public void shutdown() {
        log.info("关闭 WebSocket 服务...");
        if (serverChannel != null) {
            serverChannel.close();
        }
        if (bossGroup != null) {
            bossGroup.shutdownGracefully();
        }
        if (workerGroup != null) {
            workerGroup.shutdownGracefully();
        }
    }
}
