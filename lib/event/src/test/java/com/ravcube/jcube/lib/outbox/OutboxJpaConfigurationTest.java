package com.ravcube.jcube.lib.outbox;

import java.util.Map;
import org.hibernate.boot.model.naming.Identifier;
import org.hibernate.boot.model.naming.PhysicalNamingStrategy;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.core.env.MapPropertySource;
import org.springframework.mock.env.MockEnvironment;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class OutboxJpaConfigurationTest {

    @Test
    void registersJpaIntegrationAndBindsConnectProperties() {
        try (AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext()) {
            context.getEnvironment().getPropertySources().addFirst(new MapPropertySource("outboxTest", Map.of(
                    "ravcube.event.outbox.connect.name", "orders",
                    "ravcube.event.outbox.connect.database-host", "postgres")));
            context.register(TestConfiguration.class);
            context.refresh();

            assertNotNull(context.getBean("outboxNamingStrategy", BeanPostProcessor.class));
            OutboxConnectProperties properties = context.getBean(OutboxConnectProperties.class);
            assertEquals("orders", properties.name());
            assertEquals("postgres", properties.databaseHost());
            assertEquals(5432, properties.databasePort());
        }
    }

    @Test
    void mapsConfiguredOutboxNames() {
        MockEnvironment environment = new MockEnvironment()
                .withProperty("ravcube.event.outbox.schema", "orders")
                .withProperty("ravcube.event.outbox.event-table", "events")
                .withProperty("ravcube.event.outbox.attempt-table", "attempts");
        LocalContainerEntityManagerFactoryBean factory = new LocalContainerEntityManagerFactoryBean();
        OutboxJpaConfiguration.outboxNamingStrategy(environment).postProcessBeforeInitialization(factory, "entityManagerFactory");

        PhysicalNamingStrategy strategy = (PhysicalNamingStrategy) factory.getJpaPropertyMap().get("hibernate.physical_naming_strategy");
        assertEquals("orders", strategy.toPhysicalSchemaName(Identifier.toIdentifier("ravcube_outbox_schema"), null).getText());
        assertEquals("events", strategy.toPhysicalTableName(Identifier.toIdentifier("ravcube_event_outbox"), null).getText());
        assertEquals("attempts", strategy.toPhysicalTableName(Identifier.toIdentifier("ravcube_event_outbox_attempt"), null).getText());
    }

    @Configuration(proxyBeanMethods = false)
    @Import(OutboxJpaConfiguration.class)
    @EnableConfigurationProperties(OutboxConnectProperties.class)
    static class TestConfiguration {
    }
}
