# Outbox

Outbox jest częścią artefaktu Event. Zapisuje zdarzenia w PostgreSQL w ramach transakcji biznesowej. Kafka Connect z Debezium odczytuje zatwierdzone wpisy i publikuje je do Kafka.

## Jak zacząć

### Zależności

Dodaj stos z [Event](event.md) i [Data](data.md), w tym sterownik PostgreSQL, implementacje Blaze oraz Logger. W aplikacji publikującej wyłącznie przez Outbox Kafka jest obsługiwana przez Kafka Connect. Kafka Connect i Debezium uruchom jako osobne usługi.

```kotlin
dependencies {
    implementation("com.ravcube.jcube:event")
    implementation("com.ravcube.jcube:logger")
    implementation("com.ravcube.jcube:data")
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    implementation("org.hibernate.orm:hibernate-envers")
    implementation("org.springframework.data:spring-data-envers")
    implementation("com.querydsl:querydsl-core:5.1.0")
    implementation("com.querydsl:querydsl-jpa:5.1.0:jakarta")
    implementation("com.blazebit:blaze-persistence-entity-view-api-jakarta:1.6.20")
    implementation("org.springframework.kafka:spring-kafka")
    implementation("com.fasterxml.jackson.core:jackson-databind")
    implementation("org.jetbrains.kotlin:kotlin-stdlib")
    runtimeOnly("com.blazebit:blaze-persistence-integration-entity-view-spring-6.0:1.6.20")
    runtimeOnly("com.blazebit:blaze-persistence-core-impl-jakarta:1.6.20")
    runtimeOnly("com.blazebit:blaze-persistence-entity-view-impl-jakarta:1.6.20")
    runtimeOnly("com.blazebit:blaze-persistence-integration-hibernate-7.2:1.6.20")
    runtimeOnly("org.springframework:spring-aspects")
    runtimeOnly("org.postgresql:postgresql")

    annotationProcessor("com.querydsl:querydsl-apt:5.1.0:jakarta")
    annotationProcessor("jakarta.persistence:jakarta.persistence-api")
    annotationProcessor("jakarta.annotation:jakarta.annotation-api")
}
```

Wersję integracji Hibernate dobierz według [widoków Blaze](data/views.md). Dla aplikacji odbierającej Kafka dodaj autokonfigurację opisaną w [Kafka](event/kafka.md).

### Konfiguracja Spring

```java
import com.ravcube.jcube.event.EventConfiguration;
import com.ravcube.jcube.outbox.EventOutboxConfiguration;
import com.ravcube.jcube.logger.LoggerConfiguration;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@Import({EventConfiguration.class, EventOutboxConfiguration.class, LoggerConfiguration.class})
class OutboxConfiguration {}
```

### application.yml

```yaml
spring:
  datasource:
    url: ${DATABASE_URL:jdbc:postgresql://localhost:5432/orders}
    username: ${DATABASE_USER}
    password: ${DATABASE_PASSWORD}
ravcube:
  event:
    outbox:
      schema: public
      event-table: orders_outbox
      attempt-table: orders_outbox_attempt
      trusted-event-packages: com.example.orders.events
      connect:
        url: ${KAFKA_CONNECT_URL:http://localhost:8083}
        name: orders-outbox
        database-host: postgres
        database-port: 5432
        database-name: orders
        database-user: ${OUTBOX_DATABASE_USER}
        database-password: ${OUTBOX_DATABASE_PASSWORD}
```

## Przewodniki

- [Konfiguracja Debezium, tabel i odzyskiwanie](outbox/configuration.md)
- [Definiowanie i publikowanie zdarzeń](event/communication.md)
