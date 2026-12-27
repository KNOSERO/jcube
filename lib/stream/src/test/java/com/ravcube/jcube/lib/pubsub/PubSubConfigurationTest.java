package com.ravcube.jcube.lib.pubsub;

import java.lang.reflect.Modifier;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PubSubConfigurationTest {

    @Test
    void redisPublisherIsPackagePrivate() {
        assertFalse(Modifier.isPublic(RedisPublisher.class.getModifiers()));
    }

    @Test
    void redisPublisherRequiresRedisProfile() {
        try (AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext(PubSubConfiguration.class)) {
            assertTrue(context.getBeansOfType(Publisher.class).isEmpty());
        }
    }
}
