package com.example.consumer;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.UUID;

import static com.ravcube.jcube.test.postgresql.PostgresqlTestProfiles.TEST_POSTGRESQL_PROFILE;
import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(classes = ConsumerApplication.class)
@ActiveProfiles({"postgresql", TEST_POSTGRESQL_PROFILE})
class DataAutoConfigurationTest {
    @Autowired
    private OrderRepository orders;

    @Test
    void discoversRepositoriesAndViewsInApplicationPackage() {
        UUID id = UUID.randomUUID();
        orders.saveAndFlush(new Order(id, "example"));

        OrderView view = orders.findOne(QOrder.order.id.eq(id), OrderView.class).orElseThrow();

        assertEquals("example", view.getName());
    }
}
