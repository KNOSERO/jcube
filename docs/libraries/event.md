# Event

Publikacja zdarzeń w transakcji, lokalne listenery, Kafka i trwała publikacja przez Outbox.

## Jak zacząć

### Zależności

Dodaj zależności do aplikacji. Wersje JCube ustala [BOM](../index.md), a wersje Spring i pozostałych bibliotek odpowiedni BOM aplikacji. JCube nie eksportuje zależności infrastruktury.

```kotlin
dependencies {
    implementation("com.ravcube.jcube:event")
    implementation("com.ravcube.jcube:logger")
    implementation("org.springframework:spring-context")
    implementation("org.springframework:spring-tx")
    implementation("org.springframework.kafka:spring-kafka")
    implementation("org.springframework.boot:spring-boot-autoconfigure")
    implementation("com.fasterxml.jackson.core:jackson-databind")
    implementation("org.jetbrains.kotlin:kotlin-stdlib")
}
```

### Konfiguracja Spring

Zaimportuj konfigurację w klasie aplikacji lub osobnej klasie `@Configuration`.

```java
import com.ravcube.jcube.event.EventConfiguration;
import com.ravcube.jcube.logger.LoggerConfiguration;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@Import({EventConfiguration.class, LoggerConfiguration.class})
class EventsConfiguration {}
```

### application.yml

```yaml
spring:
  application:
    name: orders
  kafka:
    bootstrap-servers: ${KAFKA_SERVERS:localhost:9092}
ravcube:
  kafka:
    consumer:
      group-id: orders
      trusted-packages: com.example.orders.events
```

Dla Kafka w Boot 4 dodaj `runtimeOnly("org.springframework.boot:spring-boot-kafka")` i aktywuj profil `kafka` w odbiorcy. Dla Outbox dodaj stos Data i konfigurację z [przewodnika Outbox](outbox.md). Publikacja wymaga aktywnej transakcji.

## Przewodniki

- [Definiowanie i obsługa zdarzeń](event/communication.md)
- [Commit i rollback](event/transactions.md)
- [Kafka](event/kafka.md)
- [Outbox](outbox.md)
