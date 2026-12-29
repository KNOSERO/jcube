# Outbox

Outbox korzysta z JPA i konfiguracji Data. Dodaj do aplikacji zależności
infrastruktury opisane w [Data](data.md).

Outbox działa w module `event`, w pakiecie `com.ravcube.jcube.outbox` równoległym do `com.ravcube.jcube.event`. Zapisuje zdarzenia w PostgreSQL. Debezium odczytuje zatwierdzone wpisy i wysyła je do Kafka.

## Instalacja

~~~kotlin
dependencies {
    implementation("com.ravcube.jcube:event")
    implementation("com.ravcube.jcube:logger")
    implementation("com.ravcube.jcube:data")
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

<dependency>
  <groupId>com.ravcube.jcube</groupId>
  <artifactId>data</artifactId>
</dependency>
~~~

</details>

## Zależności i konfiguracja

Dodaj zależności z przewodników [Event](event.md) i [Data](data.md). Skonfiguruj źródło danych Spring Boot, Kafka Connect z konektorem PostgreSQL Debezium oraz logiczną replikację PostgreSQL.

~~~java
import com.ravcube.jcube.event.EventConfiguration;
import com.ravcube.jcube.outbox.EventOutboxConfiguration;
import com.ravcube.jcube.logger.LoggerConfiguration;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@Import({EventOutboxConfiguration.class, EventConfiguration.class, LoggerConfiguration.class})
class OutboxConfiguration {}
~~~

## Zdarzenie

~~~java
import com.ravcube.jcube.event.DomainEvent;
import com.ravcube.jcube.event.Event;
import com.ravcube.jcube.event.EventType;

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
