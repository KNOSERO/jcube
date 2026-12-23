# Event

Kieruje zdarzenia do obsługi po zatwierdzeniu lub wycofaniu transakcji. Obsługuje też publikację do Kafka.

## Jak działa komunikacja

Serwis wywołuje `EventPublisher.publish(...)` w transakcji. Zarejestrowany publisher wybiera sposób obsługi zdarzenia. W aplikacji listener może obsłużyć je po commit lub rollback. W komunikacji między usługami Outbox zapisuje wiadomość w PostgreSQL, a Debezium przekazuje ją do Kafka.

[Zobacz przepływ komunikacji, przykłady listenerów i obsługę błędów](event/communication.md).

## Instalacja

~~~kotlin
dependencies {
    implementation("com.ravcube.jcube.lib.event:api")
    implementation("com.ravcube.jcube.lib.event:core")
}
~~~

Wersję ustala [BOM JCube](../getting-started/index.md). W Maven użyj podanych współrzędnych jako `groupId` i `artifactId`.

<details>
<summary>Maven</summary>

~~~xml

<dependency>
  <groupId>com.ravcube.jcube.lib.event</groupId>
  <artifactId>api</artifactId>
</dependency>
<dependency>
  <groupId>com.ravcube.jcube.lib.event</groupId>
  <artifactId>core</artifactId>
</dependency>
~~~

</details>

### Kafka w aplikacji

Konfiguracje korzystające z Logger wymagają również modułów `logger:api`
i `logger:core` opisanych w [Logger](logger.md).

Zdarzenia lokalne Spring działają bez Spring Kafka. Dla Kafka dodaj w aplikacji
zależność zarządzaną przez BOM Spring Boot:

~~~kotlin
dependencies {
    implementation("org.springframework.kafka:spring-kafka")
    // Boot 4: autokonfiguracja Kafka
    runtimeOnly("org.springframework.boot:spring-boot-kafka")
}
~~~

Skonfiguruj również brokera i serializację zgodnie z [przewodnikiem Kafka](event/kafka.md).
W Boot 3 autokonfiguracja Kafka jest częścią autokonfiguracji Boot.

## Konfiguracja

~~~java
import com.ravcube.jcube.lib.event.publisher.ConfigRoutingEventPublisher;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@Import(ConfigRoutingEventPublisher.class)
class EventConfiguration {}
~~~

Konfiguracja rejestruje `EventPublisher` i routing listenerów. Dla Kafka zaimportuj dodatkowo `ConfigKafkaEventListeners` i aktywuj profil `kafka`.

## Pierwsze zdarzenie

~~~java
import com.ravcube.jcube.lib.event.DomainEvent;
import com.ravcube.jcube.lib.event.annotation.Topic;

@Topic("orders.created")
public record OrderCreated(String id) implements DomainEvent {
    @Override public String getKey() { return id; }
}
~~~

Zarejestruj publisher jako bean Spring.

~~~java
import com.ravcube.jcube.lib.event.publisher.DefaultCommitPublisher;
import org.springframework.stereotype.Component;

@Component
class OrderCreatedPublisher extends DefaultCommitPublisher<OrderCreated> {}
~~~

W serwisie wstrzyknij `EventPublisher` i wywołaj go w transakcji.

~~~java
@Transactional
public void create(String id) {
    // Zapis zamówienia
    eventPublisher.publish(new OrderCreated(id));
}
~~~

## Więcej

- [Obsługa commit i rollback](event/transactions.md)
- [Kafka i trwała publikacja](event/kafka.md)

## Testy integracyjne

- [Kafka w testach](../test-modules/kafka.md)
