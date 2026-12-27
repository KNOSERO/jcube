# Komunikacja zdarzeń

Zaimportuj [EventConfiguration](../event.md). W serwisie wstrzyknij
`EventPublisher` i publikuj zdarzenia w transakcji.

~~~java
import com.ravcube.jcube.lib.event.DomainEvent;
import com.ravcube.jcube.lib.event.Event;
import com.ravcube.jcube.lib.event.EventType;

@Event(topic = "orders.created", type = EventType.OUTBOX)
public record OrderCreated(String id) implements DomainEvent {
    @Override public String getKey() { return id; }
}
~~~

~~~java
import com.ravcube.jcube.lib.event.EventListener;
import org.springframework.stereotype.Component;

@Component
class OrderCreatedListener implements EventListener<OrderCreated> {
    @Override public void on(OrderCreated event) {
        // Obsługa wiadomości
    }
}
~~~

~~~java
@Transactional
public void create(Order order) {
    var saved = orders.save(order);
    events.publish(new OrderCreated(saved.getId()));
}
~~~

Przykład zakłada beany aplikacji `orders` i `events`. Outbox zapisuje wiadomość
w transakcji biznesowej. Debezium przekazuje zatwierdzony wpis do Kafka na temat
`orders.created.commit`. Odbiorca importuje EventConfiguration, aktywuje profil
`kafka` i rejestruje listener. Producent dodaje [Outbox](../outbox.md).

Dla lokalnej obsługi pomiń `type` lub ustaw `EventType.DEFAULT`. Dla rollbacku
ustaw `phase = EventPhase.ROLLBACK` na typie zdarzenia. Wiele beanów
`EventListener<OrderCreated>` otrzyma to samo zdarzenie. Listener Kafka powinien
uwzględniać ponowne dostarczenie wiadomości. Zapis danych z listenera po
zakończeniu transakcji wymaga własnej transakcji.
