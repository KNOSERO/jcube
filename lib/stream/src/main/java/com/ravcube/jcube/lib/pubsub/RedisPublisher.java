package com.ravcube.jcube.lib.pubsub;

import org.springframework.context.annotation.Profile;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.util.Objects;

@Profile("redis")
final class RedisPublisher implements Publisher {

    private final StringRedisTemplate redisTemplate;

    public RedisPublisher(StringRedisTemplate redisTemplate) {
        this.redisTemplate = Objects.requireNonNull(redisTemplate, "redisTemplate must not be null");
    }

    @Override
    public long publish(String channel, String message) {
        Long subscribers = redisTemplate.convertAndSend(
                requireText(channel, "channel"),
                Objects.requireNonNull(message, "message must not be null")
        );
        return subscribers == null ? 0 : subscribers;
    }

    private static String requireText(String value, String name) {
        Objects.requireNonNull(value, name + " must not be null");
        if (value.isBlank()) {
            throw new IllegalArgumentException(name + " must not be blank");
        }
        return value;
    }
}
