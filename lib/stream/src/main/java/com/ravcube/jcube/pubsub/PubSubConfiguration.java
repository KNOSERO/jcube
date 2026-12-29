package com.ravcube.jcube.pubsub;

import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Profile;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.listener.ChannelTopic;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;

@Configuration(proxyBeanMethods = false)
@Profile("redis")
@ConditionalOnClass(name = "org.springframework.data.redis.core.StringRedisTemplate")
@Import(RedisPublisher.class)
public class PubSubConfiguration {

    @Bean
    @Profile("redis")
    RedisMessageListenerContainer redisListenerContainer(RedisConnectionFactory connectionFactory, List<MessageHandler> handlers) {
        RedisMessageListenerContainer container = new RedisMessageListenerContainer();
        container.setConnectionFactory(connectionFactory);
        for (MessageHandler handler : handlers) {
            String channel = handler.channel();
            if (channel == null || channel.isBlank()) {
                throw new IllegalArgumentException("Pub/Sub handler channel must not be blank");
            }
            container.addMessageListener(
                    (message, pattern) -> handler.onMessage(new String(message.getBody(), StandardCharsets.UTF_8)),
                    new ChannelTopic(channel));
        }
        return container;
    }
}
