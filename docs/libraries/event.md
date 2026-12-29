# Event

Kieruje zdarzenia do obsługi po zatwierdzeniu lub wycofaniu transakcji. Obsługuje też publikację do Kafka.

## Jak działa komunikacja

Serwis wywołuje `EventPublisher.publish(...)` w transakcji. Zarejestrowany publisher wybiera sposób obsługi zdarzenia. W aplikacji listener może obsłużyć je po commit lub rollback. W komunikacji między usługami Outbox zapisuje wiadomość w PostgreSQL, a Debezium przekazuje ją do Kafka.

[Zobacz przepływ komunikacji, przykłady listenerów i obsługę błędów](event/communication.md).

## Instalacja

~~~kotlin
dependencies {
    implementation("com.ravcube.jcube:event")
}
~~~

Wersję ustala [BOM JCube](../index.md). W Maven użyj podanych współrzędnych jako `groupId` i `artifactId`.

<details>
<summary>Maven</summary>

~~~xml

<dependency>
  <groupId>com.ravcube.jcube</groupId>
  <artifactId>event</artifactId>
</dependency>
~~~

</details>

Dodaj zależności używane przez Event. Biblioteki JCube i frameworki są deklarowane przez aplikację.

~~~kotlin
dependencies {
    implementation("com.ravcube.jcube:logger")
    implementation("org.springframework:spring-context")
    implementation("org.springframework:spring-tx")
    implementation("org.springframework.kafka:spring-kafka")
    implementation("com.fasterxml.jackson.core:jackson-databind")
    implementation("org.jetbrains.kotlin:kotlin-stdlib")
    implementation("org.springframework.boot:spring-boot-autoconfigure")
}
~~~

### Kafka w aplikacji

Logger opisano w [Logger](logger.md). Dla integracji Kafka skonfiguruj autokonfigurację Boot:

~~~kotlin
dependencies {
    // Boot 4: autokonfiguracja Kafka
    runtimeOnly("org.springframework.boot:spring-boot-kafka")
}
~~~

Skonfiguruj również brokera i serializację zgodnie z [przewodnikiem Kafka](event/kafka.md).
W Boot 3 autokonfiguracja Kafka jest częścią autokonfiguracji Boot.

## Konfiguracja

~~~java
import com.ravcube.jcube.event.EventConfiguration;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@Import(EventConfiguration.class)
class JcubeEventConfiguration {}
~~~

## Pierwsze zdarzenie

~~~java
import com.ravcube.jcube.event.DomainEvent;
import com.ravcube.jcube.event.Event;

@Event(topic = "orders.created")
public record OrderCreated(String id) implements DomainEvent {
    @Override public String getKey() { return id; }
}
~~~

~~~java
import com.ravcube.jcube.event.EventListener;
import org.springframework.stereotype.Component;

@Component
class OrderCreatedListener implements EventListener<OrderCreated> {
    @Override public void on(OrderCreated event) {
        // Obsługa po zatwierdzeniu transakcji
    }
}
~~~

W serwisie wstrzyknij `com.ravcube.jcube.event.EventPublisher` i wywołaj
`eventPublisher.publish(new OrderCreated(id))` w aktywnej transakcji.
Domyślny transport to `DEFAULT`, a faza to `COMMIT`.

## Wybór transportu i fazy

| Typ | Zachowanie |
| --- | --- |
| `DEFAULT` | Lokalny listener po commit lub rollback. |
| `KAFKA` | Bezpośrednie wysłanie do Kafka po zakończeniu transakcji. Awaria procesu może spowodować utratę wiadomości. |
| `OUTBOX` | Trwały zapis przez Outbox w Event i dostarczenie przez Debezium. |

Fazę ustaw w adnotacji, np. `@Event(topic = "orders.failed", type = EventType.OUTBOX, phase = EventPhase.ROLLBACK)`.
Dla Kafka i Outbox nazwa tematu otrzymuje sufiks `.commit` lub `.rollback`.
Włącz profil `kafka` w aplikacji odbierającej wiadomości. Dla Outbox dodaj
[konfigurację Outbox](outbox.md).

Implementacja Outbox znajduje się w tym samym module w pakiecie
`com.ravcube.jcube.outbox`.

## Więcej

- [Komunikacja zdarzeń](event/communication.md)
- [Commit i rollback](event/transactions.md)
- [Kafka](event/kafka.md)
- [Kafka w testach](../test-modules/kafka.md)

## Migracja ze starszego API

Zastąp `@Topic` adnotacją `@Event`. Wybierz `EventType` i `EventPhase` na
klasie zdarzenia. Usuń klasy publisherów dla poszczególnych zdarzeń oraz
zastąp klasy bazowe listenerów interfejsem `EventListener<E>`. Importy
`ConfigRoutingEventPublisher` i `ConfigKafkaEventListeners` zastąp
`EventConfiguration`. Dla trwałej publikacji zachowaj import
`EventOutboxConfiguration`.
