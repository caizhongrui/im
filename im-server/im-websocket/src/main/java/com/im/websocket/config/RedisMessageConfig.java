package com.im.websocket.config;

import com.im.websocket.listener.MessageEventListener;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.listener.ChannelTopic;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;
import org.springframework.data.redis.listener.adapter.MessageListenerAdapter;

/**
 * Redis 消息监听配置
 */
@Configuration
public class RedisMessageConfig {

    public static final String MESSAGE_CHANNEL = "im:message:channel";

    @Bean
    public RedisMessageListenerContainer messageListenerContainer(
            RedisConnectionFactory connectionFactory,
            MessageEventListener messageEventListener) {

        RedisMessageListenerContainer container = new RedisMessageListenerContainer();
        container.setConnectionFactory(connectionFactory);
        container.addMessageListener(messageEventListener, new ChannelTopic(MESSAGE_CHANNEL));
        return container;
    }
}
