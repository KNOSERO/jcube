# Definiowanie i obsługa zdarzeń


## Sposoby dostarczenia zdarzenia

```mermaid
flowchart TD
    A[EventPublisher] --> B{Typ zdarzenia}
    B -->|Lokalne| C[Listener po wybranej fazie]
    B -->|Kafka| D[KafkaTemplate po wybranej fazie]
    D --> E[Kafka]
    B -->|Outbox| F[Zapis w tabeli Outbox]
    F --> G[Debezium i Kafka Connect]
    G --> E
    E --> H[Listener odbiorcy]
```
Event publikuje zdarzenia w aktywnej transakcji Spring. Najpierw skonfiguruj [Event](../event.md). Wybierz sposób dostarczenia dla konkretnego typu zdarzenia.

## Zdarzenie lokalne

```java
import com.ravcube.jcube.event.DomainEvent;
import com.ravcube.jcube.event.Event;

@Event(topic = "orders.created")
public record OrderCreated(String id) implements DomainEvent {}
```

```java
import com.ravcube.jcube.event.EventListener;
import org.springframework.stereotype.Component;

@Component
class OrderCreatedListener implements EventListener<OrderCreated> {
    @Override
    public void on(OrderCreated event) {
        // Obsłuż identyfikator zamówienia
    }
}
```

Spring wykrywa listener jako bean. Możesz zarejestrować wiele listenerów dla jednego typu. Gdy typ nie jest możliwy do wywnioskowania z klasy, użyj `EventListener.of(OrderCreated.class, handler)` lub zaimplementuj `eventType()`.

## Publikacja

```java
import com.ravcube.jcube.event.EventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class OrderCommands {
    private final EventPublisher events;

    OrderCommands(EventPublisher events) { this.events = events; }

    @Transactional
    public void notifyCreated(String id) {
        // W tej samej transakcji zapisz zamówienie
        events.publish(new OrderCreated(id));
    }
}
```

`publish` przyjmuje również listę zdarzeń. Wywołanie poza aktywną transakcją zgłasza wyjątek. Domyślna faza uruchamia lokalny listener po commit. Zapis wykonywany przez listener po zakończeniu transakcji wymaga nowej transakcji.

## Kafka i Outbox

Dla komunikacji między usługami ustaw `type = EventType.KAFKA` lub `type = EventType.OUTBOX`. Dodaj `getKey()` zwracające klucz wiadomości.

```java
@Event(topic = "orders.created", type = EventType.OUTBOX)
public record OrderCreated(String id) implements DomainEvent {
    @Override public String getKey() { return id; }
}
```

Producent Outbox zapisuje wiadomość wraz z danymi biznesowymi. Odbiorca dodaje Event, włącza profil `kafka` i rejestruje listener dla tego samego typu. Udostępnij klasę zdarzenia obu aplikacjom i skonfiguruj zaufane pakiety. Szczegóły znajdują się w [Kafka](kafka.md) i [Outbox](../outbox.md).

Przy bezpośrednim Kafka publikacja następuje po zakończeniu transakcji. Awaria procesu może spowodować utratę wiadomości. Dla trwałego zapisu wybierz Outbox. Odbiorca powinien tolerować ponowne dostarczenie.
