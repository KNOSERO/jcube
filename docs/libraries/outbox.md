# Outbox

Outbox działa w module `event`, w pakiecie `com.ravcube.jcube.lib.outbox` równoległym do `com.ravcube.jcube.lib.event`. Zapisuje zdarzenia w PostgreSQL. Debezium odczytuje zatwierdzone wpisy i wysyła je do Kafka.

## Instalacja

~~~kotlin
dependencies {
    implementation("com.ravcube.jcube:event")
    implementation("com.ravcube.jcube:logger")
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


<dependency>
  <groupId>com.ravcube.jcube</groupId>
  <artifactId>logger</artifactId>
</dependency>
~~~

</details>

## Zależności i konfiguracja

Przykład importuje konfiguracje [Event](event.md) i [Logger](logger.md), dlatego deklaruje ich API. Data i pozostałe zależności wykonawcze są pobierane przechodnio. Skonfiguruj źródło danych Spring Boot, Kafka Connect z konektorem PostgreSQL Debezium oraz logiczną replikację PostgreSQL.

~~~java
import com.ravcube.jcube.lib.event.EventConfiguration;
import com.ravcube.jcube.lib.outbox.EventOutboxConfiguration;
import com.ravcube.jcube.lib.logger.LoggerConfiguration;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@Import({EventOutboxConfiguration.class, EventConfiguration.class, LoggerConfiguration.class})
class OutboxConfiguration {}
~~~

## Zdarzenie

~~~java
import com.ravcube.jcube.lib.event.DomainEvent;
import com.ravcube.jcube.lib.event.Event;
import com.ravcube.jcube.lib.event.EventType;

@Event(topic = "orders.created", type = EventType.OUTBOX)
public record OrderCreated(String id) implements DomainEvent {
    @Override public String getKey() { return id; }
}
~~~

Wywołaj `EventPublisher.publish` w transakcji biznesowej. Dla rollback ustaw
`phase = EventPhase.ROLLBACK`. Skonfiguruj [Debezium i tabele](outbox/configuration.md).

## Testy integracyjne

- [PostgreSQL w testach](../test-modules/postgresql.md)
- [Kafka w testach](../test-modules/kafka.md)
